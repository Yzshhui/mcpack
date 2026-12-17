package com.mcpack.dungeonmanager.worldrule;

import com.mcpack.dungeonmanager.DungeonManager;
import com.mcpack.dungeonmanager.dimension.RaidDimensions;
import com.mcpack.dungeonmanager.dimension.RaidObjectives;
import com.mcpack.dungeonmanager.dimension.RaidSpec;
import com.mcpack.dungeonmanager.net.AbilityCorePayload;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

/**
 * 能力核心（D-129）：所有「世界规则之钥」只住一个 Curios 槽 {@code ability_core}（1 位，dungeon-manager 授）。
 *
 * <p>槽里那把钥匙决定当前激活哪一界的能力；本类只做三件事：读槽归一成能力 id（{@link #activeAbility}）、
 * 给附属做一次 O(1) 判断（{@link #isActive}）、把「当前激活的能力」同步给本人客户端
 * （每 10 tick 比一次，变了才发包）。每个 cast 只多一次「Curios 槽 0 读栈 + HashMap 查表」。</p>
 */
public final class AbilityCore {
    /** 能力核心 Curios 槽 id（槽定义在 data/dungeonmanager/curios/slots/ability_core.json）。 */
    public static final String SLOT = "ability_core";

    /** 上次同步给每个玩家的状态：记 entityId，重登后 entityId 变了会强制重发。 */
    private record Synced(int entityId, String ability) {
    }

    private static final Map<UUID, Synced> SYNCED = new HashMap<>();
    private static int sweepTicks;

    private AbilityCore() {
    }

    /** 玩家能力核心槽里那件物品对应的能力 id；槽空 / 不是钥匙 / 没装 Curios → {@code null}。 */
    public static String activeAbility(ServerPlayer player) {
        if (player == null) {
            return null;
        }
        Optional<ICuriosItemHandler> inv = CuriosApi.getCuriosInventory(player);
        if (inv.isPresent()) {
            Optional<ICurioStacksHandler> handler = inv.get().getStacksHandler(SLOT);
            if (handler.isPresent()) {
                ItemStack stack = handler.get().getStacks().getStackInSlot(0);
                if (!stack.isEmpty()) {
                    // 戴了钥匙：按钥匙算，在哪个界都一样；戴了但表里没它 → 没能力，不兜底。
                    return WorldRuleKeys.abilityOf(stack);
                }
            }
        }
        // D-135：槽是空的 → 兜底成「你所在副本那一界的钥匙」；主世界 / 不挂界的副本 → null（没能力）。
        return dimensionWorldRule(player);
    }

    /** 玩家当前所在副本维度那一局的 {@code worldRule}（能力 id）；不在副本里或这一局没挂界 → null。 */
    public static String dimensionWorldRule(ServerPlayer player) {
        ResourceKey<Level> dim = player.level().dimension();
        if (!RaidDimensions.isRaidDimension(dim)) {
            return null;
        }
        RaidSpec spec = RaidObjectives.specOf(dim);
        if (spec == null) {
            return null;
        }
        String rule = spec.worldRule();
        return rule == null || rule.isEmpty() ? null : rule;
    }

    /** 该能力此刻是否解锁（钥匙正戴在能力核心槽里）。附属的服务端 hook 只问这一句。 */
    public static boolean isActive(ServerPlayer player, String abilityId) {
        if (player == null || abilityId == null) {
            return false;
        }
        return abilityId.equals(activeAbility(player));
    }

    /**
     * 每 10 tick 扫一遍在线玩家（很便宜：每个玩家一次槽读 + 一次字符串比较），
     * 激活能力变了 / 首次见到这个玩家（含重登换了 entityId）就下发 {@link AbilityCorePayload}。
     */
    public static void tick(MinecraftServer server) {
        if (server == null) {
            return;
        }
        if (++sweepTicks < 10) {
            return;
        }
        sweepTicks = 0;

        List<ServerPlayer> players = server.getPlayerList().getPlayers();
        if (players.isEmpty()) {
            if (!SYNCED.isEmpty()) {
                SYNCED.clear();
            }
            return;
        }
        if (!SYNCED.isEmpty()) {
            Set<UUID> online = new HashSet<>(players.size() * 2);
            for (ServerPlayer p : players) {
                online.add(p.getUUID());
            }
            SYNCED.keySet().removeIf(id -> !online.contains(id));
        }
        for (ServerPlayer p : players) {
            String active = activeAbility(p);
            String key = active == null ? "" : active;
            Synced prev = SYNCED.put(p.getUUID(), new Synced(p.getId(), key));
            if (prev == null || prev.entityId() != p.getId() || !prev.ability().equals(key)) {
                PacketDistributor.sendToPlayer(p, new AbilityCorePayload(key));
                DungeonManager.LOGGER.info("[dungeonmanager] ability core synced for {} -> '{}'",
                        p.getName().getString(), key);
            }
        }
    }

    /** 登出 / 换维度之类清状态（下次 tick 会当第一次见到重发）。 */
    public static void forget(UUID id) {
        SYNCED.remove(id);
    }
}
