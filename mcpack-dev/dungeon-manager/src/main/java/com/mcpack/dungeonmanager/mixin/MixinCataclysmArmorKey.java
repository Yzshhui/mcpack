package com.mcpack.dungeonmanager.mixin;

import com.mcpack.dungeonmanager.client.ClientAbilityCore;
import com.mcpack.dungeonmanager.worldrule.AbilityCore;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 灾变盔甲的键位技能也走世界规则之钥（D-138）：没激活 {@code cataclysm} 这一界的能力时，
 * 这三件盔甲的 {@code onKeyPacket} 直接 cancel —— 按 V / C / Y 不再甩技能，键位留给别人。
 *
 * <p>两处都挡：客户端 {@code inventoryTick} 里 {@code consumeClick()} 之后会当场调一次
 * {@code onKeyPacket}（像是本地预演），服务端收到 {@code MessageArmorKey} 包后也会调一次；
 * 只挡服务端的话客户端那句 {@code setDeltaMovement}（咒魂靴子后跳）照走，玩家照样被弹出去。
 * 跨端判断各用各的状态：客户端读同步下来的 {@link ClientAbilityCore#isActive}，
 * 服务端读 {@link AbilityCore#isActive}。</p>
 *
 * <p>目标类用字符串写（不把灾变 jar 挂进编译 classpath），方法签名只有原版类型，
 * {@code remap = false} 因为灾变是第三方 mod 的方法、没有混淆映射。</p>
 */
@Mixin(remap = false, targets = {
        "com.github.L_Ender.cataclysm.items.Ignitium_Armor",
        "com.github.L_Ender.cataclysm.items.Cursium_Armor",
        "com.github.L_Ender.cataclysm.items.Bloom_Stone_Pauldrons"
})
public abstract class MixinCataclysmArmorKey {

    /** 能力 id，对应 world_rule_keys.json 里的 key。 */
    private static final String DUNGEONMANAGER$ABILITY = "cataclysm";

    @Inject(method = "onKeyPacket(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;I)V",
            at = @At("HEAD"), cancellable = true)
    private void dungeonmanager$gateKeyAbility(Player player, ItemStack stack, int typ, CallbackInfo ci) {
        if (player == null) {
            return;
        }
        boolean unlocked;
        if (player.level().isClientSide()) {
            unlocked = ClientAbilityCore.isActive(DUNGEONMANAGER$ABILITY);
        } else {
            unlocked = player instanceof ServerPlayer serverPlayer
                    && AbilityCore.isActive(serverPlayer, DUNGEONMANAGER$ABILITY);
        }
        if (!unlocked) {
            ci.cancel();
        }
    }
}
