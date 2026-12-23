package com.mcpack.dungeonmanager.isolation;

import com.mcpack.dungeonmanager.DungeonManager;
import com.mcpack.dungeonmanager.dimension.RaidDimensions;
import com.mcpack.dungeonmanager.dimension.RaidObjectives;
import com.mcpack.dungeonmanager.dimension.RaidSpec;
import com.mcpack.dungeonmanager.dimension.RaidSupplement;
import com.mcpack.dungeonmanager.mixin.MobSpawnTypeAccessor;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

/**
 * 世界观隔离（2026-12-20）。
 *
 * <p>Cybernetics 的 {@code VanillaMobReplacementHandler} / {@code SpawnHijackHandler} 在所有维度把
 * 自然刷出的僵尸 / 骷髅换成 {@code createcybernetics:cyberzombie} / {@code cyberskeleton}，
 * 于是 WDA 等非霓虹副本里也出现了改造骷髅。这里只在「霓虹界副本维度」放行替换，
 * 其它任何维度（包含主世界和所有非霓虹副本）都在 {@code EntityJoinLevelEvent} 最高优先级处把
 * 替换的两条路都堵死：</p>
 * <ul>
 *   <li>{@code SpawnHijackHandler} 看实体持久化数据 {@code cc_no_hijack} → 我们置 true；</li>
 *   <li>{@code VanillaMobReplacementHandler} 只看 {@code Mob#getSpawnType()} 是否属于
 *       NATURAL / CHUNK_GENERATION / REINFORCEMENT → 把 spawnType 改成 COMMAND（原版
 *       不拿它做别的事，只用来存档 / 给 mod 判断），两个 handler 都会拒绝替换。</li>
 * </ul>
 *
 * <p>兜底：如果仍有 {@code createcybernetics:cyberskeleton/cyberzombie} 在非霓虹维度加入世界
 * （例如替换已经发生），最低优先级处取消该实体并原地补回原版骷髅 / 僵尸。</p>
 *
 * <p>掉落：非霓虹副本维度（{@code dungeonmanager:raid_N} 且不是霓虹界）里击杀生物，
 * 从 {@code LivingDropsEvent} 移除 {@code createcybernetics:*} 物品（全局 loot_modifiers
 * 的 bodypart_* 会往原版生物掉落里加义体部件）；箱子战利品在第一次开箱填充后做同样的清理。</p>
 */
@EventBusSubscriber(modid = DungeonManager.MODID, bus = EventBusSubscriber.Bus.GAME)
public final class WorldIsolationEvents {

    private static final String CYBER_NS = "createcybernetics";
    private static final String CC_NO_HIJACK = "cc_no_hijack";
    /** 霓虹界副本的 RaidSpec id（pool.json）。 */
    private static final Set<String> NEON_SPEC_IDS = Set.of("cyber_lab", "cyber_hideout", "cyber_data_center");
    /** 霓虹界结构的完整 id（除 createcybernetics 命名空间外的自研结构）。 */
    private static final Set<String> NEON_STRUCTURES = Set.of("dungeonmanager:cyber_hideout",
            "dungeonmanager:cyber_data_center");
    private static final Set<ResourceLocation> CYBER_MOB_IDS = Set.of(
            ResourceLocation.parse(CYBER_NS + ":cyberskeleton"),
            ResourceLocation.parse(CYBER_NS + ":cyberzombie"));
    /** 缓存这两个 EntityType，join 事件里先做 O(1) 身份比较，避免每个生物 join 都查注册表。 */
    private static final EntityType<?> CC_SKELETON_TYPE =
            BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(CYBER_NS + ":cyberskeleton")).orElse(null);
    private static final EntityType<?> CC_ZOMBIE_TYPE =
            BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(CYBER_NS + ":cyberzombie")).orElse(null);

    private static final Set<ResourceKey<Level>> LOGGED_DIMENSIONS = ConcurrentHashMap.newKeySet();
    /** noVanillaMobs 的 EntityJoinLevel 兜底拦截：已经记过日志的维度（每维度只记一条）。 */
    private static final Set<ResourceKey<Level>> NO_VANILLA_JOIN_LOGGED = ConcurrentHashMap.newKeySet();

    private static final String MY_NS = DungeonManager.MODID;

    private WorldIsolationEvents() {
    }

    /**
     * noVanillaMobs 兜底（霓虹界）：只允许结构 NBT 里的怪、RaidSupplement 补刷的怪、以及手动生成
     * （刷怪蛋 / 命令 / 桶 / 转换 / 发射器）。CityWorld 的 SpawnProvider 直接
     * {@code addFreshEntityWithPassengers}、{@code Spawns.placeEntity} 直接往 ProtoChunk 塞实体、
     * 以及其它 mod 自己刷的生物，都不经过 {@code PositionCheck}，在这里取消。
     *
     * <p>判定顺序（保守，避免误杀）：</p>
     * <ul>
     *   <li>跳过客户端与 {@code loadedFromDisk}（已存在的实体 / 读档不碰）；</li>
     *   <li>命名空间是 {@code createcybernetics}（结构 NBT 的 cyberskeleton / cyberzombie、补刷的怪）或
     *       {@code dungeonmanager}（我们自己的生物）→ 放行；</li>
     *   <li>玩家造的铁傀儡（{@code IronGolem#isPlayerCreated}：守护协议绑定 / 放出 / 跨维度跟随）→ 放行；</li>
     *   <li>持久化数据带 {@link RaidSupplement#SUPPLEMENT_TAG} → 放行（补刷怪无论以后换什么命名空间都不误杀）；</li>
     *   <li>spawnType 是 COMMAND / SPAWN_EGG / BUCKET / CONVERSION / DISPENSER → 放行（玩家手动生成）；</li>
     *   <li>其余（原版及任何其它 mod、CityWorld 的居民 / 坏蛋 / 动物 / 地铁生物）→ 取消。</li>
     * </ul>
     *
     * <p>不按 STRUCTURE 放行：CityWorld 的 {@code SpawnProvider.RESIDENT} 就是 {@code MobSpawnType.STRUCTURE}，
     * 按它放行会把 CityWorld 自己刷的居民放进来；结构 NBT / 补刷的怪靠命名空间 / 标记已经能精确放行。</p>
     */
    @SubscribeEvent
    public static void onEntityJoinNoVanillaMobs(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || event.loadedFromDisk()) {
            return;
        }
        if (!(event.getEntity() instanceof Mob mob)) {
            return;
        }
        ResourceKey<Level> key = event.getLevel().dimension();
        if (!RaidDimensions.isRaidDimension(key)) {
            return;
        }
        RaidSpec spec = RaidObjectives.specOf(key);
        if (spec == null || !spec.noVanillaMobs()) {
            return;
        }
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType());
        if (id == null) {
            return;
        }
        String ns = id.getNamespace();
        if (CYBER_NS.equals(ns) || MY_NS.equals(ns)) {
            return;
        }
        // 对话 mod 的 NPC（骑士 / 军械商 / 潜客）不是怪物，noVanillaMobs 副本里也要放行
        if ("adm".equals(ns)) {
            return;
        }
        // 玩家自己造的铁傀儡：守护协议绑定 / 收起后再放出 / 跨维度跟过来，都是玩家的召唤物，
        // 不是这个世界刷出来的怪。不放行的话协议在霓虹界永远提示「这里放不下铁傀儡」（2026-12-22 修）
        if (mob instanceof IronGolem golem && golem.isPlayerCreated()) {
            return;
        }
        if (mob.getPersistentData().getBoolean(RaidSupplement.SUPPLEMENT_TAG)) {
            return;
        }
        MobSpawnType spawnType = mob.getSpawnType();
        if (spawnType == MobSpawnType.COMMAND || spawnType == MobSpawnType.SPAWN_EGG
                || spawnType == MobSpawnType.BUCKET || spawnType == MobSpawnType.CONVERSION
                || spawnType == MobSpawnType.DISPENSER) {
            return;
        }
        event.setCanceled(true);
        if (NO_VANILLA_JOIN_LOGGED.add(key)) {
            DungeonManager.LOGGER.info("[dungeonmanager] blocking automatic mob join in noVanillaMobs raid {} "
                    + "(first: {} via {})", key.location(), id, spawnType);
        }
    }

    /** 这个副本维度是不是霓虹界（cyber_lab / cyber_hideout，或结构在 createcybernetics 命名空间）。 */
    public static boolean isNeonRaidDimension(ResourceKey<Level> key) {
        if (key == null || !RaidDimensions.isRaidDimension(key)) {
            return false;
        }
        RaidSpec spec = RaidObjectives.specOf(key);
        if (spec == null) {
            return false;
        }
        if (spec.id() != null && NEON_SPEC_IDS.contains(spec.id())) {
            return true;
        }
        if (spec.structure() != null) {
            ResourceLocation loc = spec.structure().location();
            if (CYBER_NS.equals(loc.getNamespace()) || NEON_STRUCTURES.contains(loc.toString())) {
                return true;
            }
        }
        return false;
    }

    /** 副本维度但不是霓虹界（WDA、灾变副本、村庄等）。 */
    public static boolean isNonNeonRaidDimension(ResourceKey<Level> key) {
        return key != null && RaidDimensions.isRaidDimension(key) && !isNeonRaidDimension(key);
    }

    public static boolean isCyberItem(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return id != null && CYBER_NS.equals(id.getNamespace());
    }

    // ---- D-258：别的「界」的东西不许漏进普通副本的箱子 / 掉落 --------------------------------

    /** 别的界（泰拉 / 天境）的命名空间：非本界副本里这些物品、附魔都不该出现。 */
    private static final Set<String> FOREIGN_WORLD_NS = Set.of("confluence", "terra_curio", "aether");

    /**
     * 这一维的箱子 / 生物掉落要不要剔掉「别的界」的东西。
     *
     * <p>副本维度里，泰拉长线维度（CONFLUENCE）和天境副本（AETHER）是那两个界自己的地方，照旧；
     * WDA / 灾变 / 赛博 / 村庄这些别的副本，一律不许出现汇流（泰拉）或天境的东西。</p>
     */
    public static boolean stripsForeignWorldLoot(ResourceKey<Level> key) {
        if (key == null || !RaidDimensions.isRaidDimension(key)) {
            return false;
        }
        if (RaidContentGuard.isTerrariaDimension(key)) {
            return false;
        }
        RaidSpec spec = RaidObjectives.specOf(key);
        if (spec == null) {
            return false;
        }
        return spec.kind() != RaidSpec.DimensionKind.AETHER && spec.kind() != RaidSpec.DimensionKind.CONFLUENCE;
    }

    /** 物品本身、或它带的附魔（例如汇流的「召唤师契约」confluence:summoner_pact）属不属于别的界。 */
    public static boolean isForeignWorldItem(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (id != null && FOREIGN_WORLD_NS.contains(id.getNamespace())) {
            return true;
        }
        for (var comp : stack.getComponents()) {
            if (comp.value() instanceof net.minecraft.world.item.enchantment.ItemEnchantments ench
                    && !ench.isEmpty()) {
                for (var holder : ench.keySet()) {
                    var key = holder.unwrapKey().orElse(null);
                    if (key != null && FOREIGN_WORLD_NS.contains(key.location().getNamespace())) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /** 是否是 cybernetics 会替换的原版生物（僵尸 / 骷髅）。 */
    private static boolean isReplaceableVanillaMob(Mob mob) {
        EntityType<?> type = mob.getType();
        return type == EntityType.ZOMBIE || type == EntityType.SKELETON;
    }

    private static boolean isReplaceableSpawnType(MobSpawnType type) {
        return type == null || type == MobSpawnType.NATURAL || type == MobSpawnType.CHUNK_GENERATION
                || type == MobSpawnType.REINFORCEMENT;
    }

    /**
     * 最高优先级：在 Cybernetics 的两个 EntityJoinLevelEvent 监听器（NORMAL）之前，
     * 堵死非霓虹维度的原版僵尸 / 骷髅替换。取消事件会连原版生物一起丢掉，所以不取消，
     * 只做两件 handler 都会尊重的标记。
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onEntityJoinHighest(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) {
            return;
        }
        Entity entity = event.getEntity();
        if (!(entity instanceof Mob mob) || !isReplaceableVanillaMob(mob)) {
            return;
        }
        // 霓虹界副本里不干预，让 Cybernetics 正常替换
        if (isNeonRaidDimension(event.getLevel().dimension())) {
            return;
        }
        mob.getPersistentData().putBoolean(CC_NO_HIJACK, true);
        if (mob instanceof MobSpawnTypeAccessor accessor && isReplaceableSpawnType(mob.getSpawnType())) {
            accessor.dungeonmanager$setSpawnType(MobSpawnType.COMMAND);
        }
    }

    /**
     * 最低优先级兜底：若替换已经发生（或存档 / 命令刷出了赛博生物）且不在霓虹界，
     * 取消它加入世界，并在原地补回对应的原版生物。
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onEntityJoinLowest(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || event.loadedFromDisk()) {
            return;
        }
        Entity entity = event.getEntity();
        if (!(entity instanceof Mob mob)) {
            return;
        }
        if (mob.getType() != CC_SKELETON_TYPE && mob.getType() != CC_ZOMBIE_TYPE) {
            return;
        }
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType());
        if (id == null || !CYBER_MOB_IDS.contains(id)) {
            return;
        }
        ResourceKey<Level> key = event.getLevel().dimension();
        if (isNeonRaidDimension(key)) {
            return;
        }
        MobSpawnType spawnType = mob.getSpawnType();
        boolean nonNeonRaid = isNonNeonRaidDimension(key);
        // 主世界/非副本维度里玩家手动刷（蛋/命令）的赛博生物不拦；只拦自然替换出来的
        if (!nonNeonRaid && !isReplaceableSpawnType(spawnType)) {
            return;
        }
        event.setCanceled(true);
        if (LOGGED_DIMENSIONS.add(key)) {
            DungeonManager.LOGGER.info("[dungeonmanager] blocked createcybernetics mob {} in non-neon dimension {}",
                    id, key.location());
        }
        // 只还原「自然刷出被替换」的情况；刷怪蛋 / 命令召唤直接拦掉不补原版
        if (!isReplaceableSpawnType(spawnType)) {
            return;
        }
        if (event.getLevel() instanceof ServerLevel level) {
            Mob vanilla = "cyberskeleton".equals(id.getPath())
                    ? EntityType.SKELETON.create(level)
                    : EntityType.ZOMBIE.create(level);
            if (vanilla == null) {
                return;
            }
            vanilla.moveTo(mob.getX(), mob.getY(), mob.getZ(), mob.getYRot(), mob.getXRot());
            vanilla.setYHeadRot(mob.getYHeadRot());
            vanilla.setYBodyRot(mob.yBodyRot);
            vanilla.getPersistentData().putBoolean(CC_NO_HIJACK, true);
            if (vanilla instanceof MobSpawnTypeAccessor accessor) {
                accessor.dungeonmanager$setSpawnType(MobSpawnType.COMMAND);
            }
            if (vanilla instanceof Skeleton || vanilla instanceof Zombie) {
                // 防止被其它 mod 的 finalize 钩子再次改写
                vanilla.finalizeSpawn(level, level.getCurrentDifficultyAt(BlockPos.containing(vanilla.position())),
                        MobSpawnType.COMMAND, null);
                vanilla.getPersistentData().putBoolean(CC_NO_HIJACK, true);
            }
            level.addFreshEntity(vanilla);
        }
    }

    /**
     * 非霓虹副本维度里，击杀生物去掉 {@code createcybernetics:*} 掉落
     * （bodypart_* 全局 loot modifier 的注入）。
     */
    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        Entity entity = event.getEntity();
        if (entity == null || entity.level().isClientSide()) {
            return;
        }
        // D-258：霓虹副本剔别的界（泰拉 / 天境）的物品与附魔，非霓虹副本两样都剔（义体 + 别的界）
        boolean stripCyber = isNonNeonRaidDimension(entity.level().dimension());
        boolean stripForeign = stripsForeignWorldLoot(entity.level().dimension());
        if (!stripCyber && !stripForeign) {
            return;
        }
        List<ItemEntity> toRemove = new ArrayList<>();
        for (ItemEntity drop : event.getDrops()) {
            if ((stripCyber && isCyberItem(drop.getItem()))
                    || (stripForeign && isForeignWorldItem(drop.getItem()))) {
                toRemove.add(drop);
            }
        }
        if (!toRemove.isEmpty()) {
            event.getDrops().removeAll(toRemove);
        }
    }

    /**
     * 箱子战利品清理：非霓虹副本维度里第一次填充箱子后，移除 {@code createcybernetics:*} 物品。
     * 由 {@code MixinRandomizableContainer} 在 {@code LootTable.fill} 之后调用。
     */
    public static void cleanContainerLoot(RandomizableContainer container, Level level) {
        if (container == null || level == null || level.isClientSide()) {
            return;
        }
        if (!(container instanceof Container c)) {
            return;
        }
        // D-258 修：两个过滤各自判维度 —— 霓虹副本要剔别的界的东西，但不用剔义体；
        // 非霓虹副本两样都剔。以前整段被 isNonNeonRaidDimension 挡在门外，霓虹副本就漏了。
        boolean stripCyber = isNonNeonRaidDimension(level.dimension());
        boolean stripForeign = stripsForeignWorldLoot(level.dimension());
        if (!stripCyber && !stripForeign) {
            return;
        }
        for (int i = 0; i < c.getContainerSize(); i++) {
            ItemStack stack = c.getItem(i);
            if ((stripCyber && isCyberItem(stack)) || (stripForeign && isForeignWorldItem(stack))) {
                c.setItem(i, ItemStack.EMPTY);
            }
        }
    }
}
