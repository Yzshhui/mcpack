package com.mcpack.dungeonmanager.dimension;

import com.mcpack.dungeonmanager.DungeonManager;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.attachment.AttachmentType;

/**
 * 霓虹界 mod 怪的本地改造（2026-12-20）。
 *
 * <p>{@code createcybernetics:cyberskeleton} 的 {@code CyberskeletonEntity} 写死了
 * {@code populateDefaultEquipmentSlots -> forceBow()}（主手必拿弓，还挂
 * {@code CyberentityDynamicBowAttackGoal}）。残骸义体拿着原版木弓出戏，副本里改成：
 * 清掉主手弓（不掉落）、移除所有含 {@code BowAttack} 的 goal、补一个近战 goal，
 * 再加一个「臂炮」远程 goal——用 mod 自己的 {@code createcybernetics:nugget_projectile}
 * （ArmCannon 打的就是它，有伤害）。保留它自带的 Sandevistan / 跳跃 goal。</p>
 */
public final class RaidCyberMobs {

    private static final ResourceLocation NUGGET_PROJECTILE =
            ResourceLocation.parse("createcybernetics:nugget_projectile");
    private static final double RANGE = 16.0D;

    private RaidCyberMobs() {
    }

    public static void onEntityJoin(Mob mob, boolean loadedFromDisk) {
        if (mob == null || mob.level().isClientSide) {
            return;
        }
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType());
        if (id == null || !"createcybernetics".equals(id.getNamespace())) {
            return;
        }
        if ("cyberzombie".equals(id.getPath())) {
            // 2026-12-20：结构 NBT 里部分 cyberzombie 装了 armupgrades_armcannon 义体，渲染层会在它手臂上
            // 画出空气炮/锥形，但 mod 没给僵尸臂炮 AI——把臂炮挪给残骸义体，僵尸只留近战。
            boolean clearedHand = clearCannonItems(mob);
            boolean removed = removeCyberware(mob, ARM_CANNON_ID) | removeCyberware(mob, SCAVENGED_ARM_CANNON_ID);
            if (clearedHand || removed) {
                DungeonManager.LOGGER.info("[dungeonmanager] cyberzombie: removed arm cannon (cyberware={}, hand={})",
                        removed, clearedHand);
            }
            return;
        }
        if (!"cyberskeleton".equals(id.getPath())) {
            return;
        }
        boolean changed = false;
        // 主手 / 副手的弓都清掉（mod 的目标 isHoldingBow 主副手都看）
        for (EquipmentSlot slot : new EquipmentSlot[] {EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND}) {
            if (mob.getItemBySlot(slot).getItem() instanceof net.minecraft.world.item.BowItem) {
                mob.setItemSlot(slot, ItemStack.EMPTY);
                mob.setDropChance(slot, 0.0F);
                changed = true;
            }
        }
        List<Goal> bowGoals = new ArrayList<>();
        for (WrappedGoal wg : mob.goalSelector.getAvailableGoals()) {
            if (wg.getGoal().getClass().getName().contains("BowAttack")) {
                bowGoals.add(wg.getGoal());
            }
        }
        for (Goal g : bowGoals) {
            mob.goalSelector.removeGoal(g);
            changed = true;
        }
        boolean hasMelee = false;
        boolean hasCannon = false;
        for (WrappedGoal wg : mob.goalSelector.getAvailableGoals()) {
            if (wg.getGoal() instanceof MeleeAttackGoal) {
                hasMelee = true;
            }
            if (wg.getGoal() instanceof ArmCannonGoal) {
                hasCannon = true;
            }
        }
        if (!hasMelee && mob instanceof PathfinderMob pm) {
            mob.goalSelector.addGoal(4, new MeleeAttackGoal(pm, 1.1D, true));
            changed = true;
        }
        if (!hasCannon) {
            mob.goalSelector.addGoal(2, new ArmCannonGoal(mob));
            changed = true;
        }
        // 2026-12-20：把臂炮装到残骸义体手臂上（Cybernetics 的 CyberentityAttachmentLayer 按已装义体渲染
        // 3D 臂炮）；装不上就退回主手拿 scavenged_armcannon 物品，保证外观和远程能力都跟着它走。
        boolean cannonInstalled = hasCyberware(mob, ARM_CANNON_ID);
        if (!cannonInstalled) {
            cannonInstalled = installCyberware(mob, ARM_CANNON_ID);
            if (!cannonInstalled && mob.getMainHandItem().isEmpty()) {
                Item fallback = BuiltInRegistries.ITEM.getOptional(SCAVENGED_ARM_CANNON_ID).orElse(null);
                if (fallback != null) {
                    mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(fallback));
                    mob.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
                    changed = true;
                }
            }
            changed = true;
        }
        if (changed) {
            DungeonManager.LOGGER.info("[dungeonmanager] cyberskeleton: stripped bow ({} bow goal(s) removed, melee={}, cannon={}, armcannonCyberware={})",
                    bowGoals.size(), hasMelee ? "kept" : "added", hasCannon ? "kept" : "added", cannonInstalled);
        }
    }

    private static final ResourceLocation ARM_CANNON_ID =
            ResourceLocation.parse("createcybernetics:armupgrades_armcannon");
    private static final ResourceLocation SCAVENGED_ARM_CANNON_ID =
            ResourceLocation.parse("createcybernetics:scavenged_armcannon");

    private static boolean clearCannonItems(Mob mob) {
        boolean cleared = false;
        for (EquipmentSlot slot : new EquipmentSlot[] {EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND}) {
            ItemStack st = mob.getItemBySlot(slot);
            if (st.isEmpty()) {
                continue;
            }
            ResourceLocation iid = BuiltInRegistries.ITEM.getKey(st.getItem());
            if (iid != null && "createcybernetics".equals(iid.getNamespace())
                    && iid.getPath().contains("armcannon")) {
                mob.setItemSlot(slot, ItemStack.EMPTY);
                mob.setDropChance(slot, 0.0F);
                cleared = true;
            }
        }
        return cleared;
    }

    /** 取 Cybernetics 挂在生物身上的 EntityCyberwareData（不编译期依赖 mod 类，反射拿附件类型）。 */
    private static Object cyberwareData(Mob mob) {
        try {
            Class<?> cls = Class.forName("com.perigrine3.createcybernetics.common.capabilities.ModMobAttachments");
            Object type = cls.getField("CYBERENTITY_CYBERWARE").get(null);
            if (type instanceof AttachmentType<?> attachmentType) {
                return mob.getData((AttachmentType) attachmentType);
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static boolean hasCyberware(Mob mob, ResourceLocation itemId) {
        Item item = BuiltInRegistries.ITEM.getOptional(itemId).orElse(null);
        Object data = cyberwareData(mob);
        if (item == null || data == null) {
            return false;
        }
        try {
            Class<?> slotClass = Class.forName("com.perigrine3.createcybernetics.api.CyberwareSlot");
            java.lang.reflect.Method m = data.getClass().getMethod("hasSpecificItem", Item.class, slotClass.arrayType());
            Object emptySlots = java.lang.reflect.Array.newInstance(slotClass, 0);
            return Boolean.TRUE.equals(m.invoke(data, item, emptySlots));
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean installCyberware(Mob mob, ResourceLocation itemId) {
        Item item = BuiltInRegistries.ITEM.getOptional(itemId).orElse(null);
        Object data = cyberwareData(mob);
        if (item == null || data == null) {
            return false;
        }
        try {
            java.lang.reflect.Method m = data.getClass().getMethod("commandInstall",
                    net.minecraft.world.entity.Entity.class, ItemStack.class);
            boolean ok = Boolean.TRUE.equals(m.invoke(data, mob, new ItemStack(item)));
            if (ok) {
                markDirty(data);
            }
            return ok;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean removeCyberware(Mob mob, ResourceLocation itemId) {
        Item item = BuiltInRegistries.ITEM.getOptional(itemId).orElse(null);
        Object data = cyberwareData(mob);
        if (item == null || data == null) {
            return false;
        }
        try {
            java.lang.reflect.Method m = data.getClass().getMethod("commandRemove",
                    net.minecraft.world.entity.Entity.class, Item.class);
            boolean ok = Boolean.TRUE.equals(m.invoke(data, mob, item));
            if (ok) {
                markDirty(data);
            }
            return ok;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void markDirty(Object data) {
        try {
            data.getClass().getMethod("setDirty").invoke(data);
        } catch (Throwable ignored) {
        }
    }

    /**
     * 臂炮：目标在 16 格内且有视线时，每 2.5 秒左右朝目标打一发
     * {@code createcybernetics:nugget_projectile}（ArmCannon 的弹丸，带伤害）。
     */
    private static final class ArmCannonGoal extends Goal {
        private final Mob mob;
        private int cooldown;

        ArmCannonGoal(Mob mob) {
            this.mob = mob;
            this.setFlags(EnumSet.of(Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity t = mob.getTarget();
            return t != null && t.isAlive() && mob.distanceToSqr(t) < RANGE * RANGE && mob.hasLineOfSight(t);
        }

        @Override
        public boolean canContinueToUse() {
            return canUse();
        }

        @Override
        public void tick() {
            LivingEntity t = mob.getTarget();
            if (t == null) {
                return;
            }
            mob.getLookControl().setLookAt(t, 30.0F, 30.0F);
            if (cooldown > 0) {
                cooldown--;
                return;
            }
            cooldown = 45 + mob.getRandom().nextInt(20);
            fire(t);
        }

        private void fire(LivingEntity target) {
            EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(NUGGET_PROJECTILE).orElse(null);
            if (type == null) {
                return;
            }
            Entity e = type.create(mob.level());
            if (!(e instanceof ThrowableItemProjectile proj)) {
                return;
            }
            proj.setOwner(mob);
            proj.setItem(new ItemStack(Items.IRON_NUGGET));
            proj.setPos(mob.getX(), mob.getEyeY() - 0.15D, mob.getZ());
            double dx = target.getX() - mob.getX();
            double dy = target.getY(0.6D) - proj.getY();
            double dz = target.getZ() - mob.getZ();
            proj.shoot(dx, dy, dz, 1.25F, 4.0F);
            mob.level().addFreshEntity(proj);
        }
    }
}
