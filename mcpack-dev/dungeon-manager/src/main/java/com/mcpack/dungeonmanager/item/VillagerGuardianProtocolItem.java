package com.mcpack.dungeonmanager.item;

import com.mcpack.dungeonmanager.DungeonManager;
import com.mcpack.dungeonmanager.guardian.GuardianProtocol;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * 村民的守护协议：对着玩家造的铁傀儡右键 → 和它立约。立约之后铁傀儡会跟着主人走；
 * 血量掉到上限-25 时自动吃主人背包一块铁锭回 25 点血，上限 -1。
 *
 * <p>D-162（2026-12-19）：立约成功就把手里这张协议换成「已立约」那张
 * （{@code villager_guardian_protocol_bound}），已立约的那张不能再和别的铁傀儡立约。</p>
 *
 * <p>D-166（2026-12-19）：立约时给铁傀儡编一个 6 位号（写进铁傀儡持久 NBT，同一个号写进协议物品的
 * CUSTOM_DATA）→ 一张协议和一只铁傀儡一对一配对；协议不消耗，原样留在手里。</p>
 *
 * <p>D-168（2026-12-19）：手持协议右键地面 / 空气 —— 有协议存着铁傀儡就全部放出来，没有存着的就把世界里
 * 配对的傀儡收进各自的协议（按编码自动配对，背包里多张协议也各对各的）。对着自己的铁傀儡右键 = 收它。</p>
 */
public class VillagerGuardianProtocolItem extends Item {

    /** true = 已立约的那一张（带契约编码，不能再立约；可以收 / 放自己配对的铁傀儡）。 */
    private final boolean bound;

    public VillagerGuardianProtocolItem(Properties properties) {
        this(properties, false);
    }

    public VillagerGuardianProtocolItem(Properties properties, boolean bound) {
        super(properties);
        this.bound = bound;
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target,
            InteractionHand hand) {
        if (!(target instanceof IronGolem golem) || !(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.PASS;
        }
        UUID ownerId = GuardianProtocol.ownerOf(golem);
        if (ownerId != null) {
            if (!ownerId.equals(serverPlayer.getUUID())) {
                serverPlayer.displayClientMessage(
                        Component.translatable("gui.dungeonmanager.guardian_not_yours"), true);
                return InteractionResult.sidedSuccess(player.level().isClientSide());
            }
            // 自己的铁傀儡：收进背包里跟它同编码的那张协议
            recallGolem(serverPlayer, golem);
            return InteractionResult.sidedSuccess(player.level().isClientSide());
        }
        if (this.bound) {
            // 已立约的协议只配那一只铁傀儡，不能再和别的铁傀儡立约
            serverPlayer.displayClientMessage(
                    Component.translatable("gui.dungeonmanager.guardian_contract_spent"), true);
            return InteractionResult.sidedSuccess(player.level().isClientSide());
        }
        // 未立约的协议 + 没立过约的玩家造铁傀儡：立约 → 给傀儡编号，同号写进协议，协议不消耗
        int code = GuardianProtocol.newCode(serverPlayer);
        if (GuardianProtocol.tryBind(serverPlayer, golem, code)) {
            stack.shrink(1);
            ItemStack boundStack = new ItemStack(DungeonManager.VILLAGER_GUARDIAN_PROTOCOL_BOUND.get());
            GuardianProtocol.writeCode(boundStack, code);
            if (!serverPlayer.getInventory().add(boundStack)) {
                serverPlayer.drop(boundStack, false);
            }
        }
        return InteractionResult.sidedSuccess(player.level().isClientSide());
    }

    /**
     * D-168：手持协议右键地面 / 空气 ——
     * 有协议存着铁傀儡 → 全部放出来（放不下就提示，协议保持存储态）；
     * 没有存着的 → 把世界里配对的傀儡收进各自的协议（按编码配对）。
     */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        List<ItemStack> protocols = boundProtocols(player);
        if (!this.bound && protocols.isEmpty()) {
            return InteractionResultHolder.pass(held);
        }
        if (player instanceof ServerPlayer serverPlayer && serverPlayer.server != null) {
            MinecraftServer server = serverPlayer.server;
            boolean stored = false;
            for (ItemStack protocol : protocols) {
                if (GuardianProtocol.isStored(protocol)) {
                    stored = true;
                    break;
                }
            }
            if (stored) {
                int released = 0;
                for (ItemStack protocol : protocols) {
                    if (GuardianProtocol.isStored(protocol)
                            && GuardianProtocol.releaseProtocol(server, serverPlayer, protocol)) {
                        released++;
                    }
                }
                serverPlayer.displayClientMessage(Component.translatable(released > 0
                        ? "gui.dungeonmanager.guardian_released"
                        : "gui.dungeonmanager.guardian_release_blocked"), true);
            } else {
                int recalled = 0;
                for (ItemStack protocol : protocols) {
                    if (GuardianProtocol.recallToProtocol(server, serverPlayer, protocol)) {
                        recalled++;
                    }
                }
                if (recalled > 0) {
                    serverPlayer.displayClientMessage(
                            Component.translatable("gui.dungeonmanager.guardian_recalled"), true);
                } else if (this.bound) {
                    serverPlayer.displayClientMessage(
                            Component.translatable("gui.dungeonmanager.guardian_recall_none"), true);
                }
            }
        }
        return InteractionResultHolder.sidedSuccess(held, level.isClientSide());
    }

    /** 对着自己的铁傀儡右键：把它收进背包里跟它同编码的那张协议。 */
    private static void recallGolem(ServerPlayer player, IronGolem golem) {
        MinecraftServer server = player.server;
        int code = GuardianProtocol.codeOf(golem);
        ItemStack protocol = null;
        if (server != null && code > 0) {
            for (ItemStack candidate : boundProtocols(player)) {
                if (GuardianProtocol.codeOf(candidate) == code) {
                    protocol = candidate;
                    break;
                }
            }
        }
        if (protocol == null || !GuardianProtocol.recallToProtocol(server, player, protocol)) {
            player.displayClientMessage(
                    Component.translatable("gui.dungeonmanager.guardian_recall_none"), true);
            return;
        }
        player.displayClientMessage(
                Component.translatable("gui.dungeonmanager.guardian_recalled"), true);
    }

    /** 背包里所有带编码的「已立约」协议（主背包 + 副手都算，客户端也拿得到：物品是同步的）。 */
    private static List<ItemStack> boundProtocols(Player player) {
        Inventory inv = player.getInventory();
        List<ItemStack> out = new ArrayList<>();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (!stack.isEmpty() && stack.is(DungeonManager.VILLAGER_GUARDIAN_PROTOCOL_BOUND.get())
                    && GuardianProtocol.codeOf(stack) > 0) {
                out.add(stack);
            }
        }
        return out;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip,
            TooltipFlag flag) {
        if (!this.bound) {
            tooltip.add(Component.translatable("item.dungeonmanager.villager_guardian_protocol.tooltip")
                    .withStyle(ChatFormatting.GRAY));
            return;
        }
        tooltip.add(Component.translatable(GuardianProtocol.isStored(stack)
                ? "item.dungeonmanager.villager_guardian_protocol_bound.stored"
                : "item.dungeonmanager.villager_guardian_protocol_bound.tooltip").withStyle(ChatFormatting.GRAY));
        int code = GuardianProtocol.codeOf(stack);
        if (code > 0) {
            tooltip.add(Component.translatable(
                    "item.dungeonmanager.villager_guardian_protocol_bound.code", code)
                    .withStyle(ChatFormatting.GOLD));
        }
    }
}
