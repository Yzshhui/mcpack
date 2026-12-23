package com.mcpack.dungeonmanager.dimension;

import com.mcpack.dungeonmanager.DungeonManager;
import java.lang.reflect.Field;

/**
 * D-248：汇流的进度（boss 击杀表 + 阶段 GamePhase）是整存档一份（{@code KillBoard} 枚举单例），
 * 不是按维度分的。因为汇流的玩法内容全部被隔离到泰拉瑞亚维度里（D-231/247），这一份全局进度
 * 事实上就等于泰拉瑞亚这一局的进度 —— 所以「死了进度重置 / 重开新局从头来」靠在这里把它清回
 * BEFORE_SKELETRON。不走 mixin（纯反射，汇流没装就跳过）。
 */
public final class TerrariaProgress {

    private TerrariaProgress() {
    }

    /** 把汇流的阶段清回最开头（BEFORE_SKELETRON）并清空已击败 boss / 事件表。 */
    public static void resetConfluenceProgress() {
        try {
            Class<?> killBoard = Class.forName("org.confluence.mod.common.data.saved.KillBoard");
            Object instance = killBoard.getField("INSTANCE").get(null);
            for (String name : new String[] {"defeatedBosses", "defeatedEvents"}) {
                Field f = killBoard.getDeclaredField(name);
                f.setAccessible(true);
                Object map = f.get(instance);
                if (map != null) {
                    map.getClass().getMethod("clear").invoke(map);
                }
            }
            Field phase = killBoard.getDeclaredField("gamePhase");
            phase.setAccessible(true);
            @SuppressWarnings({"unchecked", "rawtypes"})
            Object before = Enum.valueOf((Class<? extends Enum>) phase.getType(), "BEFORE_SKELETRON");
            phase.set(instance, before);
            DungeonManager.LOGGER.info("[dungeonmanager] terraria run progress reset (confluence KillBoard -> BEFORE_SKELETRON)");
        } catch (ClassNotFoundException ignored) {
            // 没装汇流
        } catch (Throwable t) {
            DungeonManager.LOGGER.warn("[dungeonmanager] failed to reset confluence KillBoard", t);
        }
    }
}
