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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * 第三章「数据中心」（{@code dungeonmanager:cyber_data_center}）的剧情化引导 NPC「线人」。
 *
 * <p>第三章改成地表 CityWorld 霓虹街区搜刮 + 通缉追捕：玩家落地就在撤离舱里，舱外是街区。
 * 「线人」站在撤离舱旁的地面上（adm 的 {@code adm:dialogue_npc}，右键自动弹对话窗，id
 * {@link #DIALOGUE_ID}），用街头人的口吻交代这条街的规矩：开箱、撬机柜、砸东西都会涨通缉，
 * 等级越高巡逻队和追猎者越狠；搜够了从撤离舱走。</p>
 *
 * <p>坑和潜客 / 义体医生一样：准备期在副本维度里 {@code addFreshEntity} 到没玩家 ticket 的区块，
 * 下一 tick 就被 {@code UNLOADED_TO_CHUNK} 收走，所以刷之前先 {@code getChunk} +
 * {@code setChunkForced}，进本时 {@link #release} 放开。</p>
 *
 * <p>没装 adm（或注册对话失败）只打日志跳过，不拦副本流程。</p>
 */
public final class CityInformant {

    /** 头顶名字（lang：entity.dungeonmanager.city_informant = 线人）。 */
    public static final String NAME_KEY = "entity.dungeonmanager.city_informant";
    /** 对话 id（带命名空间，registerDialogue 要求形如 `mod:name`）。 */
    public static final String DIALOGUE_ID = "dungeonmanager:city_informant";

    /** 线人的台词（adm 对话 JSON；根字段 title/speaker/start/nodes，节点里 text/choices）。每句短，用方块正式名。 */
    private static final String DIALOGUE_JSON = """
            {
              "title": "线人",
              "speaker": "线人",
              "start": "intro",
              "nodes": {
                "intro": {
                  "speaker": "线人",
                  "text": ["这街区不养闲人。开箱、撬机柜、砸东西都会涨通缉。", "等级越高，巡逻队和追猎者越狠。搜够了就从撤离舱走。"],
                  "choices": [
                    {"text": "怎么搜？", "next": "how"},
                    {"text": "通缉会怎么样？", "next": "heat"},
                    {"text": "明白了", "close": true}
                  ]
                },
                "how": {
                  "speaker": "线人",
                  "text": ["巷口的垃圾箱、路边的加密储物柜、楼里的机柜，里面都有货。", "开一个涨一截通缉，砸了涨得更多。"],
                  "choices": [
                    {"text": "再问别的", "next": "intro"},
                    {"text": "明白了", "close": true}
                  ]
                },
                "heat": {
                  "speaker": "线人",
                  "text": ["通缉到 Lv.1 巡逻队上街，Lv.4 起追猎者带头。", "等级越高人越多、越硬。甩不掉就回撤离舱。"],
                  "choices": [
                    {"text": "再问别的", "next": "intro"},
                    {"text": "明白了", "close": true}
                  ]
                }
              }
            }
            """;

    private static final String ADM_API = "net.aviel.dialogue.api.AdmDialogueApi";
    private static final ResourceLocation ADM_NPC_ID = ResourceLocation.fromNamespaceAndPath("adm", "dialogue_npc");

    /** 撤离舱周围找落点的偏移（舱体半径 3、门朝南 z+3，避开门口和舱体本身）。 */
    private static final int[][] POD_OFFSETS = {
            {4, 4}, {4, -4}, {-4, 4}, {-4, -4}, {6, 0}, {-6, 0},
            {6, -3}, {-6, -3}, {0, -6}, {6, 3}, {-6, 3}, {5, 6}, {-5, 6}
    };

    /** spawn 时强制加载的区块（撤离舱旁没玩家 ticket），进本时放开。 */
    private static final Map<ResourceKey<Level>, ChunkPos> FORCED = new ConcurrentHashMap<>();

    /** adm 的 registerDialogue 试过一次没成（没装 / 版本对不上）就不再反复试。 */
    private static boolean admUnavailable;

    private CityInformant() {
    }

    /**
     * 在 {@link RaidCyberDecor#applyCity} 里、城市容器替换完之后调用：在撤离舱旁的地面刷「线人」
     * 并钉住所在区块到进本。
     */
    public static void spawn(ServerLevel level, RaidPlacement.Result placement) {
        if (level == null || placement == null) {
            return;
        }
        if (FORCED.containsKey(level.dimension())) {
            return;
        }
        if (!admRegister()) {
            DungeonManager.LOGGER.info("[dungeonmanager] city informant skipped: dialogue mod adm unavailable");
            return;
        }
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.containsKey(ADM_NPC_ID)
                ? BuiltInRegistries.ENTITY_TYPE.get(ADM_NPC_ID) : null;
        if (type == null) {
            DungeonManager.LOGGER.warn("[dungeonmanager] city informant skipped: entity {} missing", ADM_NPC_ID);
            return;
        }
        BlockPos spot = findSpotNearPod(level, placement.podX(), placement.podZ());
        if (spot == null) {
            DungeonManager.LOGGER.warn("[dungeonmanager] city informant: no free spot near pod ({}, {})",
                    placement.podX(), placement.podZ());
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
            DungeonManager.LOGGER.warn("[dungeonmanager] city informant: entity create returned null");
            return;
        }
        double x = spot.getX() + 0.5D;
        double z = spot.getZ() + 0.5D;
        npc.moveTo(x, spot.getY(), z, 180.0F, 0.0F);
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
            DungeonManager.LOGGER.warn("[dungeonmanager] city informant: addFreshEntity failed at {}", spot);
            return;
        }
        DungeonManager.LOGGER.info("[dungeonmanager] city informant spawned at {} in {} (admNpc=true, dialogue={}, chunk {} {} forced)",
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
        DungeonManager.LOGGER.info("[dungeonmanager] city informant: released forced chunk {} {} in {}",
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

    /** 撤离舱旁找一块露天能站人的地面：脚/头两格空气、脚下实心、不泡水、不在舱体保护范围里。 */
    private static BlockPos findSpotNearPod(ServerLevel level, int podX, int podZ) {
        for (int[] off : POD_OFFSETS) {
            int x = podX + off[0];
            int z = podZ + off[1];
            level.getChunk(x >> 4, z >> 4);
            int y = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
            BlockPos feet = new BlockPos(x, y, z);
            if (feet.getY() <= level.getMinBuildHeight() + 1) {
                continue;
            }
            if (standableSurface(level, feet) && !RaidPod.isProtected(level.dimension(), feet)) {
                return feet;
            }
        }
        return null;
    }

    private static boolean standableSurface(ServerLevel level, BlockPos feet) {
        BlockState f = level.getBlockState(feet);
        BlockState up = level.getBlockState(feet.above());
        BlockState below = level.getBlockState(feet.below());
        return f.isAir() && up.isAir() && below.blocksMotion()
                && f.getFluidState().isEmpty() && below.getFluidState().isEmpty();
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
                    "[dungeonmanager] dialogue mod adm unavailable for city informant ({}): {}",
                    t.getClass().getSimpleName(), t.getMessage());
            return false;
        }
    }

    private static void invokeVoid(Object target, String name, Class<?> paramType, Object value) {
        try {
            Method m = target.getClass().getMethod(name, paramType);
            m.invoke(target, value);
        } catch (Throwable t) {
            DungeonManager.LOGGER.warn("[dungeonmanager] city informant {} failed on {}: {}", name,
                    target.getClass().getSimpleName(), t.toString());
        }
    }
}
