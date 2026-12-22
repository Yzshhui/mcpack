package com.mcpack.dungeonmanager.mixin;

import com.mcpack.dungeonmanager.isolation.RaidContentGuard;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 汇流的「额外物品栏」（{@code ExtraInventory}）里除了饰品，还有 4 个弹药格和 5 个装备格
 * （宠物 / 光源宠物 / 矿车 / 钩爪 / 坐骑）。这两组格子是**世界规则**，不是「物品自带效果」：
 * 泰拉瑞亚的弓能从弹药格抽箭、泰拉瑞亚的坐骑/钩爪/宠物靠装备格生效，带出这一界就不该再管用。
 *
 * <p>实现在读取侧（D-234 口径：走维度闸，不走钥匙）：不在泰拉瑞亚维度时，
 * {@code getAmmo} / {@code getEquipment} 一律返回空 ——</p>
 * <ul>
 *   <li>弹药格：{@code ExtraInventory.getProjectile} 遍历 {@code getAmmo(i)} 时全部落空，
 *       于是「原版背包没箭时从弹药格补」这条后备路径直接不存在；</li>
 *   <li>装备格：{@code MountManager}（坐骑）、{@code BaseHookItem}（钩爪）、宠物 / 矿车 / 渔具
 *       全部走 {@code getEquipment} 读槽位，读空即不生效。</li>
 * </ul>
 *
 * <p>存档安全：{@code serializeNBT} 直接读内部 {@code equipment} / {@code ammo} 字段，
 * 不经过这两个 getter，所以东西不会被写丢；跨维度只是「对你不可见、也不生效」。</p>
 *
 * <p>物品本身（箭、饰品、武器）不受这条限制 —— 它们跟物品走，在哪儿用都正常
 * （用户口径：只有世界规则按维度闸）。</p>
 *
 * <p>目标类来自汇流 jar，写成 {@code targets} 字符串 + {@code remap = false}：编译期不依赖它的 jar。
 * 以后卸掉汇流时要把本条从 {@code dungeonmanager.mixins.json} 删掉，否则 {@code required: true} 会因找不到目标失败。</p>
 */
@Mixin(targets = "org.confluence.mod.common.attachment.ExtraInventory", remap = false)
public abstract class MixinConfluenceExtraInventory {

    @Shadow
    private LivingEntity living;

    @Inject(method = "getAmmo(I)Lnet/minecraft/world/item/ItemStack;",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void dungeonmanager$gateAmmo(int index, CallbackInfoReturnable<ItemStack> cir) {
        if (dungeonmanager$outsideTerraria()) {
            cir.setReturnValue(ItemStack.EMPTY);
        }
    }

    @Inject(method = "getEquipment(IZ)Lnet/minecraft/world/item/ItemStack;",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void dungeonmanager$gateEquipment(int index, boolean dye, CallbackInfoReturnable<ItemStack> cir) {
        if (dungeonmanager$outsideTerraria()) {
            cir.setReturnValue(ItemStack.EMPTY);
        }
    }

    /**
     * 这个额外栏归谁、他此刻在不在泰拉瑞亚维度。{@code living} 只在
     * {@code ExtraInventory.of(player)} 里赋值，没绑人时（序列化 / 注册阶段）保持原行为，不乱拦。
     */
    private boolean dungeonmanager$outsideTerraria() {
        LivingEntity holder = this.living;
        if (holder == null) {
            return false;
        }
        Level level = holder.level();
        return level != null && !RaidContentGuard.isTerrariaDimension(level.dimension());
    }
}
