package com.mcpack.dungeonmanager.dimension;

import com.mcpack.dungeonmanager.DungeonManager;
import java.lang.reflect.Method;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * 村庄袭击副本的骑士 NPC（D-127，2026-12-17 用户定；D-131 改出场与收场）。
 *
 * <p>两次出场，同一个实体（成品对话 mod <b>Aviel's Dialogue Mischiefs</b> 的 {@code adm:dialogue_npc}，
 * modid {@code adm}，1.21.1 NeoForge，Apache-2.0，人形 Player 模型会渲染护甲）：
 * <ol>
 *   <li><b>开场</b>（进本时，{@link #spawn}）：站在撤离舱里说「你终于来了，快点，袭击快要到了，我们腾不出人手，
 *       这个村庄交给你了」（对话窗 id {@link #DIALOGUE_ID}，选项「交给我吧」）；对话关掉（或 600 tick 超时）
 *       直接冒烟消失。之后 {@link RaidAssault} 数满 10 分钟才开袭击。</li>
 *   <li><b>收场</b>（袭击结束，{@link #onAssaultEnded}）：再出现在玩家身边，说「袭击暂时退了，但情况不乐观——
 *       他们还会再来。这颗钻石你拿着」（对话窗 id {@link #REWARD_DIALOGUE_ID}，选项「收下」），
 *       每人给 1 颗钻石（占位奖励）；对话关掉（或超时）同样直接消失。</li>
 * </ol>
 *
 * <p>实体配置：名字「骑士」（{@code entity.dungeonmanager.knight}）悬头顶，穿 Epic Knights 骑士一套
 * （蛙嘴盔 / 骑士板甲 / 骑士护腿 / 骑士护靴 + 钢制手半剑，缺件跳过），不可破坏、不自然消失。</p>
 *
 * <p>台词走 adm 的对话窗：反射 {@code AdmDialogueApi.registerDialogue(id, json)} +
 * {@code openDialogue(player, npc, id)}，每 tick 轮询 {@code DialogueSessionManager.isTalkingTo}
 * 等对话关掉。没装 adm（类不在）退回普通村民 + 聊天栏 lang 一句，流程不断。</p>
 *
 * <p><b>坑（实测踩到）</b>：运行时副本维度里 {@code addFreshEntity} 进一个还没加载 / 没 entity-ticking 的区块，
 * 下一 tick 就被 {@code UNLOADED_TO_CHUNK} 收走（副本维度不落盘 → 不会回来）。所以骑士必须刷在
 * 玩家自己那块已加载区块里，并且先 {@code getChunk} + {@code setChunkForced} 顶 100 tick 再放开。</p>
 */
public final class RaidKnight {

    /** 头顶名字（lang：entity.dungeonmanager.knight）。 */
    public static final String NAME_KEY = "entity.dungeonmanager.knight";
    /** 没装对话 mod 时开场的聊天栏那句（lang：message.dungeonmanager.knight）。 */
    public static final String LINE_KEY = "message.dungeonmanager.knight";
    /** 没装对话 mod 时收场的聊天栏那句（lang：message.dungeonmanager.knight_reward）。 */
    public static final String REWARD_LINE_KEY = "message.dungeonmanager.knight_reward";

    /** 开场对话 id（带命名空间，registerRuntimeDialogue 要求形如 `mod:name`）。 */
    public static final String DIALOGUE_ID = "dungeonmanager:knight";
    /** 袭击结束后的收场对话 id。 */
    public static final String REWARD_DIALOGUE_ID = "dungeonmanager:knight_reward";

    /** 开场台词（adm 对话 JSON；根字段 title/speaker/start/nodes，节点里 text/choices）。 */
    private static final String DIALOGUE_JSON = """
            {
              "title": "骑士",
              "speaker": "骑士",
              "start": "intro",
              "nodes": {
                "intro": {
                  "speaker": "骑士",
                  "text": ["你终于来了，快点，袭击快要到了，我们腾不出人手，这个村庄交给你了"],
                  "choices": [
                    {"text": "交给我吧", "close": true}
                  ]
                }
              }
            }
            """;

    /** 收场台词（袭击结束后的褒奖 + 情况不乐观）。 */
    private static final String REWARD_DIALOGUE_JSON = """
            {
              "title": "骑士",
              "speaker": "骑士",
              "start": "aftermath",
              "nodes": {
                "aftermath": {
                  "speaker": "骑士",
                  "text": ["袭击暂时退了，可情况不乐观——他们还会再来。这颗钻石你拿着，别客气。"],
                  "choices": [
                    {"text": "收下", "close": true}
                  ]
                }
              }
            }
            """;

    private static final String ADM_API = "net.aviel.dialogue.api.AdmDialogueApi";
    private static final String ADM_SESSIONS = "net.aviel.dialogue.npc.dialogue.DialogueSessionManager";
    private static final ResourceLocation ADM_NPC_ID = ResourceLocation.fromNamespaceAndPath("adm", "dialogue_npc");

    /** 进本到开口 / 袭击结束到开口：0.75 秒（等人落地看清人再说话）。 */
    private static final int SPEAK_DELAY_TICKS = 15;
    /** 说完到动身（没开对话窗时）：约 2 秒。 */
    private static final int LEAVE_DELAY_TICKS = 40;
    /** 对话窗开着最多等多久（玩家一直不点选项，骑士也会走）。 */
    private static final int DIALOGUE_TIMEOUT_TICKS = 600;
    /**
     * 骑士所在区块强制加载多久（tick）。实测（2026-12-17）：刚进本时玩家区块的票据还没传到
     * 隔壁区块，实体加进「未加载/未 entity-ticking」的区块里下 1 tick 就被
     * {@code UNLOADED_TO_CHUNK} 收走（副本维度不落盘 → 再也不会回来）。
     */
    private static final int FORCE_TICKS = 100;
    /** 收场奖励（占位）：1 颗钻石。 */
    private static final int REWARD_DIAMONDS = 1;

    /** 骑士一身（按 id 查，mod 缺了就不穿那件）。 */
    private record Piece(EquipmentSlot slot, String item) {
    }

    private static final List<Piece> OUTFIT = List.of(
            new Piece(EquipmentSlot.HEAD, "magistuarmory:greathelm"),
            new Piece(EquipmentSlot.CHEST, "magistuarmory:knight_chestplate"),
            new Piece(EquipmentSlot.LEGS, "magistuarmory:knight_leggings"),
            new Piece(EquipmentSlot.FEET, "magistuarmory:knight_boots"),
            new Piece(EquipmentSlot.MAINHAND, "magistuarmory:steel_bastardsword"));

    private static final class Knight {
        final UUID id;
        final ResourceKey<Level> dim;
        final int spawnTick;
        /** 直接攥着实体引用（按 UUID 去 level 里查在未加载区块时查不到，会静默丢人）。 */
        final Entity entity;
        /** true = 袭击结束后的收场骑士（褒奖 + 给钻石）。 */
        final boolean reward;
        boolean spoke;
        boolean dialogue;
        boolean leaving;
        int leaveAt;
        final int chunkX;
        final int chunkZ;
        boolean chunkForced;
        final int unforceAt;

        Knight(UUID id, ResourceKey<Level> dim, int spawnTick, Entity entity, boolean reward,
                int chunkX, int chunkZ) {
            this.id = id;
            this.dim = dim;
            this.spawnTick = spawnTick;
            this.entity = entity;
            this.reward = reward;
            this.chunkX = chunkX;
            this.chunkZ = chunkZ;
            this.chunkForced = true;
            this.unforceAt = spawnTick + FORCE_TICKS;
        }
    }

    private static final List<Knight> ACTIVE = new CopyOnWriteArrayList<>();
    /** 袭击已结束、还没等到能递奖励的玩家（重生/观战中）的维度，等玩家回来再出场。 */
    private static final List<ResourceKey<Level>> REWARD_PENDING = new CopyOnWriteArrayList<>();
    /** adm 的 registerDialogue 试过一次没成（没装 / 版本对不上）就不再反复试。 */
    private static boolean admUnavailable;

    private RaidKnight() {
    }

    /** 进本时调（{@code RaidPreparation.enter}，每个袭击副本只放一个）：在玩家旁边放开场骑士。 */
    public static void spawn(ServerLevel level, ServerPlayer player) {
        spawnInternal(level, player, false);
    }

    /** 袭击结束时由 {@link RaidAssault#end} 调：记下来，等有活着的玩家在就出场褒奖。 */
    public static void onAssaultEnded(ServerLevel level) {
        ResourceKey<Level> key = level.dimension();
        if (!REWARD_PENDING.contains(key)) {
            REWARD_PENDING.add(key);
        }
        trySpawnReward(level);
    }

    /** 有活人玩家就刷收场骑士（每人 1 颗钻石）；没人就留着 REWARD_PENDING 等下一 tick。 */
    private static void trySpawnReward(ServerLevel level) {
        ResourceKey<Level> key = level.dimension();
        if (!REWARD_PENDING.contains(key)) {
            return;
        }
        for (ServerPlayer p : level.players()) {
            if (p.isAlive() && !p.isSpectator() && !p.isDeadOrDying()) {
                REWARD_PENDING.remove(key);
                spawnInternal(level, p, true);
                return;
            }
        }
    }

    private static void spawnInternal(ServerLevel level, ServerPlayer player, boolean reward) {
        Entity npc = null;
        boolean admNpc = false;
        EntityType<?> admType = admNpcType();
        if (admType != null) {
            npc = admType.create(level);
            admNpc = npc != null;
        }
        if (npc == null) {
            // adm 不在：退回一只普通村民，台词走聊天栏
            npc = EntityType.VILLAGER.create(level);
        }
        if (npc == null) {
            DungeonManager.LOGGER.warn("[dungeonmanager] knight not spawned: no entity type available");
            return;
        }
        BlockPos spot = findSpotNear(level, player);
        int chunkX = spot.getX() >> 4;
        int chunkZ = spot.getZ() >> 4;
        // 先把区块弄出来：addFreshEntity 进一个还没加载的区块，下一 tick 就被 UNLOADED_TO_CHUNK 收走
        level.getChunk(chunkX, chunkZ);
        level.setChunkForced(chunkX, chunkZ, true);
        double x = spot.getX() + 0.5D;
        double z = spot.getZ() + 0.5D;
        npc.moveTo(x, spot.getY(), z, yawTo(x, z, player.getX(), player.getZ()), 0.0F);
        npc.setCustomName(Component.translatable(NAME_KEY));
        npc.setCustomNameVisible(true);
        if (npc instanceof LivingEntity living) {
            living.setInvulnerable(true);
            if (living instanceof Mob mob) {
                mob.setPersistenceRequired();
            }
            for (Piece piece : OUTFIT) {
                Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(piece.item()));
                if (item != Items.AIR) {
                    living.setItemSlot(piece.slot(), new ItemStack(item));
                }
            }
        }
        if (admNpc) {
            invokeVoid(npc, "setDialogueFile", String.class, reward ? REWARD_DIALOGUE_ID : DIALOGUE_ID);
            invokeVoid(npc, "setDialogueInvulnerable", boolean.class, true);
            invokeVoid(npc, "setLookDistance", float.class, 16.0F);
        }
        level.addFreshEntity(npc);
        ACTIVE.add(new Knight(npc.getUUID(), level.dimension(), level.getServer().getTickCount(), npc,
                reward, chunkX, chunkZ));
        DungeonManager.LOGGER.info("[dungeonmanager] knight spawned ({}) at {} for {} in {} (admNpc={})",
                reward ? "reward" : "intro", spot, player.getName().getString(),
                level.dimension().location(), admNpc);
    }

    /** 每 tick 从 {@code RaidTimeoutHandler.onServerTick} 调：到点开口、对话关掉后消失。 */
    public static void tick(MinecraftServer server) {
        if (!REWARD_PENDING.isEmpty()) {
            for (ResourceKey<Level> key : REWARD_PENDING) {
                ServerLevel level = server.getLevel(key);
                if (level == null) {
                    REWARD_PENDING.remove(key);
                    continue;
                }
                trySpawnReward(level);
            }
        }
        if (ACTIVE.isEmpty()) {
            return;
        }
        int now = server.getTickCount();
        for (Knight k : ACTIVE) {
            if (k.entity.isRemoved()) {
                DungeonManager.LOGGER.info("[dungeonmanager] knight entity removed in {} (reason={}, age={})",
                        k.dim.location(), k.entity.getRemovalReason(), now - k.spawnTick);
                ACTIVE.remove(k);
                continue;
            }
            ServerLevel level = server.getLevel(k.dim);
            if (level == null) {
                ACTIVE.remove(k);
                continue;
            }
            if (k.chunkForced && now >= k.unforceAt) {
                level.setChunkForced(k.chunkX, k.chunkZ, false);
                k.chunkForced = false;
            }
            if (!k.spoke) {
                if (now - k.spawnTick < SPEAK_DELAY_TICKS) {
                    continue;
                }
                k.spoke = true;
                List<ServerPlayer> players = List.copyOf(level.players());
                if (k.reward) {
                    // 褒奖：每人 1 颗钻石（占位奖励），背包满就掉脚边
                    for (ServerPlayer p : players) {
                        giveDiamonds(p, REWARD_DIAMONDS);
                    }
                }
                boolean opened = false;
                if (admRegister()) {
                    for (ServerPlayer p : players) {
                        opened |= admOpen(p, k.entity, k.reward ? REWARD_DIALOGUE_ID : DIALOGUE_ID);
                    }
                }
                k.dialogue = opened;
                if (opened) {
                    k.leaveAt = now + DIALOGUE_TIMEOUT_TICKS;
                    DungeonManager.LOGGER.info("[dungeonmanager] knight ({}) opened dialogue for {} player(s) in {}",
                            k.reward ? "reward" : "intro", players.size(), level.dimension().location());
                } else {
                    k.leaveAt = now + LEAVE_DELAY_TICKS;
                    String lineKey = k.reward ? REWARD_LINE_KEY : LINE_KEY;
                    for (ServerPlayer p : players) {
                        p.sendSystemMessage(Component.translatable(lineKey));
                    }
                    DungeonManager.LOGGER.info("[dungeonmanager] knight ({}) spoke to {} player(s) in {} (chat fallback)",
                            k.reward ? "reward" : "intro", players.size(), level.dimension().location());
                }
                continue;
            }
            if (!k.leaving) {
                if (k.dialogue) {
                    // 对话窗开着就等玩家点完选项；DIALOGUE_TIMEOUT_TICKS 兜底
                    if (now < k.leaveAt && admAnyoneTalking(level, k.entity)) {
                        continue;
                    }
                } else if (now < k.leaveAt) {
                    continue;
                }
            }
            // 开场和收场都一样：对话完成后直接离开消失（冒一股烟收掉）
            finish(level, k);
        }
    }

    private static void giveDiamonds(ServerPlayer player, int count) {
        ItemStack stack = new ItemStack(Items.DIAMOND, count);
        player.getInventory().placeItemBackInInventory(stack);
        player.containerMenu.broadcastChanges();
        DungeonManager.LOGGER.info("[dungeonmanager] knight reward: gave {} diamond(s) to {}",
                count, player.getName().getString());
    }

    // ---- 成品对话 mod：Aviel's Dialogue Mischiefs（反射接，没装就退回普通村民 + 聊天栏） ----

    private static EntityType<?> admNpcType() {
        if (!BuiltInRegistries.ENTITY_TYPE.containsKey(ADM_NPC_ID)) {
            return null;
        }
        return BuiltInRegistries.ENTITY_TYPE.get(ADM_NPC_ID);
    }

    private static void invokeVoid(Object target, String name, Class<?> paramType, Object value) {
        try {
            Method m = target.getClass().getMethod(name, paramType);
            m.invoke(target, value);
        } catch (Throwable t) {
            DungeonManager.LOGGER.warn("[dungeonmanager] knight {} failed on {}: {}", name,
                    target.getClass().getSimpleName(), t.toString());
        }
    }

    /** 把开场/收场两段对话 JSON 注册进 adm（每次开口前注册一次，覆盖旧的；失败记一次就放弃）。 */
    private static boolean admRegister() {
        if (admUnavailable) {
            return false;
        }
        try {
            Class<?> api = Class.forName(ADM_API);
            Method register = api.getMethod("registerDialogue", String.class, String.class);
            register.invoke(null, DIALOGUE_ID, DIALOGUE_JSON);
            register.invoke(null, REWARD_DIALOGUE_ID, REWARD_DIALOGUE_JSON);
            return true;
        } catch (Throwable t) {
            admUnavailable = true;
            DungeonManager.LOGGER.warn(
                    "[dungeonmanager] dialogue mod adm unavailable ({}), knight will use the chat line: {}",
                    t.getClass().getSimpleName(), t.getMessage());
            return false;
        }
    }

    /** 让 adm 给这个玩家打开骑士的对话窗（dialogueId = 开场 / 收场）。 */
    private static boolean admOpen(ServerPlayer player, Entity speaker, String dialogueId) {
        try {
            Class<?> api = Class.forName(ADM_API);
            Method open = api.getMethod("openDialogue", ServerPlayer.class, Entity.class, String.class);
            open.invoke(null, player, speaker, dialogueId);
            return true;
        } catch (Throwable t) {
            DungeonManager.LOGGER.warn("[dungeonmanager] knight dialogue failed to open: {}", t.toString());
            return false;
        }
    }

    /** 还有玩家正开着和这个骑士的对话窗吗（adm 的会话表）。 */
    private static boolean admAnyoneTalking(ServerLevel level, Entity speaker) {
        try {
            Class<?> sessions = Class.forName(ADM_SESSIONS);
            Method talking = sessions.getMethod("isTalkingTo", ServerPlayer.class, UUID.class);
            for (ServerPlayer p : level.players()) {
                if (Boolean.TRUE.equals(talking.invoke(null, p, speaker.getUUID()))) {
                    return true;
                }
            }
            return false;
        } catch (Throwable t) {
            // 查不到会话就当已经关了（不卡流程）
            return false;
        }
    }

    private static void unforceChunk(ServerLevel level, Knight k) {
        if (k.chunkForced) {
            level.setChunkForced(k.chunkX, k.chunkZ, false);
            k.chunkForced = false;
        }
    }

    private static void finish(ServerLevel level, Knight k) {
        level.sendParticles(ParticleTypes.POOF, k.entity.getX(), k.entity.getY() + 0.9D, k.entity.getZ(),
                16, 0.3D, 0.5D, 0.3D, 0.02D);
        k.entity.discard();
        unforceChunk(level, k);
        ACTIVE.remove(k);
        DungeonManager.LOGGER.info("[dungeonmanager] knight ({}) left in {}",
                k.reward ? "reward" : "intro", k.dim.location());
    }

    /** 绕玩家找能站人的格子：优先玩家自己那块区块里的（票据肯定在），再退别的区块。 */
    private static BlockPos findSpotNear(ServerLevel level, ServerPlayer player) {
        int baseY = player.blockPosition().getY();
        Vec3 look = player.getLookAngle();
        double fx = look.x;
        double fz = look.z;
        double len = Math.sqrt(fx * fx + fz * fz);
        if (len > 1.0E-4D) {
            fx /= len;
            fz /= len;
        } else {
            fx = 0.0D;
            fz = 1.0D;
        }
        // 先找玩家自己那块区块里的空位（玩家票据肯定在，实体不会被 UNLOADED_TO_CHUNK 收走）
        int pcx = player.chunkPosition().x;
        int pcz = player.chunkPosition().z;
        BlockPos best = null;
        double[] radii = {2.0D, 2.6D, 3.2D};
        for (double r : radii) {
            BlockPos spot = spotAt(level, player, player.getX() + fx * r, player.getZ() + fz * r, baseY);
            if (spot != null && inChunk(spot, pcx, pcz)) {
                return spot;
            }
        }
        for (int ring = 0; ring < 2; ring++) {
            double r = ring == 0 ? 2.0D : 2.8D;
            for (int i = 0; i < 8; i++) {
                double angle = Math.PI * 2.0D * i / 8.0D;
                BlockPos spot = spotAt(level, player,
                        player.getX() + Math.cos(angle) * r, player.getZ() + Math.sin(angle) * r, baseY);
                if (spot != null) {
                    if (inChunk(spot, pcx, pcz)) {
                        return spot;
                    }
                    if (best == null) {
                        best = spot;
                    }
                }
            }
        }
        return best != null ? best : player.blockPosition();
    }

    private static boolean inChunk(BlockPos pos, int chunkX, int chunkZ) {
        return (pos.getX() >> 4) == chunkX && (pos.getZ() >> 4) == chunkZ;
    }

    private static BlockPos spotAt(ServerLevel level, ServerPlayer player, double x, double z, int baseY) {
        int bx = Mth.floor(x);
        int bz = Mth.floor(z);
        if (bx == player.blockPosition().getX() && bz == player.blockPosition().getZ()) {
            return null;
        }
        // 撤离舱有顶棚，不能信 heightmap（会拿到舱顶）：用玩家脚底高度当参照上下找一格能站的
        for (int dy = 0; dy <= 1; dy++) {
            BlockPos feet = new BlockPos(bx, baseY + dy, bz);
            if (level.isEmptyBlock(feet) && level.isEmptyBlock(feet.above())
                    && !level.isEmptyBlock(feet.below())) {
                return feet;
            }
        }
        return null;
    }

    /** 从 (x, z) 看向 (tx, tz) 的实体朝向 yaw。 */
    private static float yawTo(double x, double z, double tx, double tz) {
        return (float) (Math.toDegrees(Math.atan2(tz - z, tx - x)) - 90.0D);
    }

    public static void reset() {
        ACTIVE.clear();
        REWARD_PENDING.clear();
        admUnavailable = false;
    }
}
