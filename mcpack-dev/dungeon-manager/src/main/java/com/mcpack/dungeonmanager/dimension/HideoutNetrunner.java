package com.mcpack.dungeonmanager.dimension;

import com.mcpack.dungeonmanager.DungeonManager;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/**
 * 第二章「潜客藏身处」（{@code dungeonmanager:cyber_hideout}）的剧情化引导 NPC「潜客的留言」。
 *
 * <p>藏身处是潜客弃掉的网潜窝，被中枢的看守占了；潜客本人已经跑路，只留了网潜入门箱、
 * 一套通着电的自助手术位（NBT 里已摆好 surgery_chamber + top + robosurgeon + 邻接红石块）
 * 和一段预录的全息留言（adm 的 {@code adm:dialogue_npc}，名字「潜客的留言」）。
 * 右键弹对话窗（id {@link #DIALOGUE_ID}），用留言的口吻交代 Cyberdeck / 微程序 /
 * 破解程序、服务器塔和旁边那台手术舱的用法。</p>
 *
 * <p>坑和骑士 / 军械商一样：准备期在副本维度里 {@code addFreshEntity} 到没玩家 ticket 的区块，
 * 下一 tick 就被 {@code UNLOADED_TO_CHUNK} 收走，所以刷之前先 {@code getChunk} +
 * {@code setChunkForced}，进本时 {@link #release} 放开。</p>
 *
 * <p>没装 adm（或注册对话失败）只打日志跳过，不拦副本流程。</p>
 */
public final class HideoutNetrunner {

    /** 头顶名字（lang：entity.dungeonmanager.netrunner = 潜客的留言）。 */
    public static final String NAME_KEY = "entity.dungeonmanager.netrunner";
    /** 对话 id（带命名空间，registerDialogue 要求形如 `mod:name`）。 */
    public static final String DIALOGUE_ID = "dungeonmanager:netrunner";

    /** 自助手术位在藏身处 NBT 里的局部坐标（jigsaw 会把结构旋转，实际用扫描 bbox 找到的世界坐标）。 */
    private static final int CHAMBER_LOCAL_X = 11;
    private static final int CHAMBER_LOCAL_Y = 3;
    private static final int CHAMBER_LOCAL_Z = 13;
    private static final ResourceLocation CHAMBER_ID =
            ResourceLocation.fromNamespaceAndPath("createcybernetics", "surgery_chamber");

    /** 潜客留下的全息留言台词（adm 对话 JSON；他本人已经跑路，这里只是预录的留言）。 */
    private static final String DIALOGUE_JSON = """
            {
              "title": "潜客的留言",
              "speaker": "潜客的留言",
              "start": "intro",
              "nodes": {
                "intro": {
                  "speaker": "潜客的留言",
                  "text": ["你看到这段留言，说明我已经跑了。我是干网潜的，替黑户改终端、拼破解程序，顺路从服务器塔上偷中枢的微程序。这窝现在被中枢的看守占了，别跟他们硬拼。"],
                  "choices": [
                    {"text": "工作间里有什么？", "next": "kit"},
                    {"text": "手术舱还能用？", "next": "bay"},
                    {"text": "服务器塔怎么用？", "next": "tower"},
                    {"text": "明白了", "close": true}
                  ]
                },
                "kit": {
                  "speaker": "潜客的留言",
                  "text": ["柜子里的报废 Cyberdeck、程序库和说明碎片都留给你。终端装进脑子后按它的键打开，把微程序拼成破解程序，装进程序碎片再对赛博怪用。"],
                  "choices": [
                    {"text": "再问点别的", "next": "intro"},
                    {"text": "明白了", "close": true}
                  ]
                },
                "bay": {
                  "speaker": "潜客的留言",
                  "text": ["旁边那台手术舱还通着电，自己钻进去把东西装上。"],
                  "choices": [
                    {"text": "再问点别的", "next": "intro"},
                    {"text": "明白了", "close": true}
                  ]
                },
                "tower": {
                  "speaker": "潜客的留言",
                  "text": ["想拿新微程序就找服务器塔接进去，长按右键下载。"],
                  "choices": [
                    {"text": "再问点别的", "next": "intro"},
                    {"text": "明白了", "close": true}
                  ]
                }
              }
            }
            """;

    private static final String ADM_API = "net.aviel.dialogue.api.AdmDialogueApi";
    private static final ResourceLocation ADM_NPC_ID = ResourceLocation.fromNamespaceAndPath("adm", "dialogue_npc");

    /** spawn 时强制加载的区块（藏身处工作间没玩家 ticket），进本时放开。 */
    private static final Map<ResourceKey<Level>, ChunkPos> FORCED = new ConcurrentHashMap<>();

    /** adm 的 registerDialogue 试过一次没成（没装 / 版本对不上）就不再反复试。 */
    private static boolean admUnavailable;

    private HideoutNetrunner() {
    }

    /**
     * 在 {@link RaidCyberDecor#apply} 里、藏身处结构生成并装饰完之后调用：
     * 在工作间空地刷「潜客」并钉住所在区块到进本。
     */
    public static void spawn(ServerLevel level, BoundingBox box) {
        if (level == null || box == null) {
            return;
        }
        if (FORCED.containsKey(level.dimension())) {
            return;
        }
        if (!admRegister()) {
            DungeonManager.LOGGER.info("[dungeonmanager] hideout netrunner skipped: dialogue mod adm unavailable");
            return;
        }
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.containsKey(ADM_NPC_ID)
                ? BuiltInRegistries.ENTITY_TYPE.get(ADM_NPC_ID) : null;
        if (type == null) {
            DungeonManager.LOGGER.warn("[dungeonmanager] hideout netrunner skipped: entity {} missing", ADM_NPC_ID);
            return;
        }
        BlockPos chamber = findChamber(level, box);
        if (chamber != null) {
            BlockState chamberState = level.getBlockState(chamber);
            DungeonManager.LOGGER.info("[dungeonmanager] hideout surgery bay at {}: {}",
                    chamber.toShortString(), BuiltInRegistries.BLOCK.getKey(chamberState.getBlock()));
        } else {
            DungeonManager.LOGGER.warn("[dungeonmanager] hideout surgery bay not found in {}", box);
        }

        BlockPos spot = chamber != null ? findSpotNear(level, chamber) : null;
        if (spot == null) {
            DungeonManager.LOGGER.warn("[dungeonmanager] hideout netrunner: no free spot near workroom in {}", box);
            return;
        }
        int cx = spot.getX() >> 4;
        int cz = spot.getZ() >> 4;
        // 先把区块弄出来：addFreshEntity 进一个还没加载的区块，下一 tick 就被 UNLOADED_TO_CHUNK 收走
        level.getChunk(cx, cz);
        level.setChunkForced(cx, cz, true);
        FORCED.put(level.dimension(), new ChunkPos(cx, cz));

        Entity npc = type.create(level);
        if (npc == null) {
            DungeonManager.LOGGER.warn("[dungeonmanager] hideout netrunner: entity create returned null");
            return;
        }
        double x = spot.getX() + 0.5D;
        double z = spot.getZ() + 0.5D;
        npc.moveTo(x, spot.getY(), z, -90.0F, 0.0F);
        npc.setCustomName(Component.translatable(NAME_KEY));
        npc.setCustomNameVisible(true);
        if (npc instanceof LivingEntity living) {
            living.setInvulnerable(true);
            if (living instanceof Mob mob) {
                mob.setNoAi(true);
                mob.setPersistenceRequired();
            }
        }
        invokeVoid(npc, "setDialogueFile", String.class, DIALOGUE_ID);
        invokeVoid(npc, "setDialogueInvulnerable", boolean.class, true);
        invokeVoid(npc, "setLookDistance", float.class, 16.0F);
        if (!level.addFreshEntity(npc)) {
            DungeonManager.LOGGER.warn("[dungeonmanager] hideout netrunner: addFreshEntity failed at {}", spot);
            return;
        }
        DungeonManager.LOGGER.info("[dungeonmanager] hideout netrunner spawned at {} in {} (admNpc=true, dialogue={}, chunk {} {} forced)",
                spot.toShortString(), level.dimension().location(), DIALOGUE_ID, cx, cz);
    }

    /** 进本传送后调（和 RaidCyberDecor.release 同一时机）：放开准备期钉住的区块。 */
    public static void release(ServerLevel level) {
        if (level == null) {
            return;
        }
        ChunkPos pos = FORCED.remove(level.dimension());
        if (pos == null) {
            return;
        }
        level.setChunkForced(pos.x, pos.z, false);
        DungeonManager.LOGGER.info("[dungeonmanager] hideout netrunner: released forced chunk {} {} in {}",
                pos.x, pos.z, level.dimension().location());
    }

    /** 维度被拆时清记录。 */
    public static void forget(ResourceKey<Level> key) {
        FORCED.remove(key);
    }

    public static void reset() {
        FORCED.clear();
        admUnavailable = false;
    }

    /** 在 bbox 里找我们写进 NBT 的自助手术舱（jigsaw 会旋转结构，不能按局部坐标硬算世界坐标）。 */
    private static BlockPos findChamber(ServerLevel level, BoundingBox box) {
        Block chamberBlock = BuiltInRegistries.BLOCK.getOptional(CHAMBER_ID).orElse(null);
        if (chamberBlock != null) {
            for (int x = box.minX(); x <= box.maxX(); x++) {
                for (int z = box.minZ(); z <= box.maxZ(); z++) {
                    for (int y = box.minY(); y <= box.maxY(); y++) {
                        BlockPos pos = new BlockPos(x, y, z);
                        if (level.getBlockState(pos).is(chamberBlock)) {
                            return pos;
                        }
                    }
                }
            }
        }
        // 兜底：按 NBT 局部坐标（未旋转时）
        return new BlockPos(box.minX() + CHAMBER_LOCAL_X, box.minY() + CHAMBER_LOCAL_Y,
                box.minZ() + CHAMBER_LOCAL_Z);
    }

    /** 绕手术舱找能站人的格子：脚下一格实、上面两格空；优先舱西侧（工作间里、离入门箱近）。 */
    private static BlockPos findSpotNear(ServerLevel level, BlockPos chamber) {
        int[][] offs = {{-1, 0}, {-2, 0}, {1, 0}, {0, 1}, {0, -1}, {-1, 1}, {1, 1}, {-1, -1}, {1, -1},
                {-3, 0}, {0, 2}, {0, -2}, {-2, 1}, {2, 0}};
        for (int[] o : offs) {
            BlockPos pos = new BlockPos(chamber.getX() + o[0], chamber.getY(), chamber.getZ() + o[1]);
            if (standable(level, pos)) {
                return pos;
            }
        }
        return null;
    }

    private static boolean standable(ServerLevel level, BlockPos feet) {
        return level.getBlockState(feet).isAir()
                && level.getBlockState(feet.above()).isAir()
                && !level.getBlockState(feet.below()).isAir();
    }

    // ---- adm 对话注册（反射接；没装就只打日志跳过） ----

    private static boolean admRegister() {
        if (admUnavailable) {
            return false;
        }
        try {
            Class<?> api = Class.forName(ADM_API);
            Method register = api.getMethod("registerDialogue", String.class, String.class);
            register.invoke(null, DIALOGUE_ID, DIALOGUE_JSON);
            return true;
        } catch (Throwable t) {
            admUnavailable = true;
            DungeonManager.LOGGER.warn(
                    "[dungeonmanager] dialogue mod adm unavailable for netrunner ({}): {}",
                    t.getClass().getSimpleName(), t.getMessage());
            return false;
        }
    }

    private static void invokeVoid(Object target, String name, Class<?> paramType, Object value) {
        try {
            Method m = target.getClass().getMethod(name, paramType);
            m.invoke(target, value);
        } catch (Throwable t) {
            DungeonManager.LOGGER.warn("[dungeonmanager] netrunner {} failed on {}: {}", name,
                    target.getClass().getSimpleName(), t.toString());
        }
    }
}
