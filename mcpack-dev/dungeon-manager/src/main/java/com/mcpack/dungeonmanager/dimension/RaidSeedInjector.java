package com.mcpack.dungeonmanager.dimension;

import com.mcpack.dungeonmanager.DungeonManager;
import java.lang.reflect.Method;
import net.minecraft.world.level.levelgen.RandomState;

/**
 * 通过反射设置 {@code MixinRandomState} 里的线程局部种子。
 *
 * 为什么不直接调：RandomState 的 mixin 在 mod 类之前加载，mixin 方法体里引用 mod 类会
 * ClassNotFoundException；反过来 mod 代码反射访问 mixin 合并后的 @Unique 方法没问题。
 */
public final class RaidSeedInjector {

    private static final String SET_METHOD = "dungeonmanager$setPendingSeed";
    private static final String CLEAR_METHOD = "dungeonmanager$clearPendingSeed";
    private static Method setMethod;
    private static Method clearMethod;

    private RaidSeedInjector() {
    }

    private static void resolve() {
        if (setMethod != null) {
            return;
        }
        try {
            setMethod = RandomState.class.getDeclaredMethod(SET_METHOD, long.class);
            setMethod.setAccessible(true);
            clearMethod = RandomState.class.getDeclaredMethod(CLEAR_METHOD);
            clearMethod.setAccessible(true);
        } catch (Exception e) {
            DungeonManager.LOGGER.error("[dungeonmanager] could not resolve seed injector methods", e);
        }
    }

    public static void setPendingSeed(long seed) {
        resolve();
        if (setMethod == null) {
            return;
        }
        try {
            setMethod.invoke(null, seed);
        } catch (Exception e) {
            DungeonManager.LOGGER.error("[dungeonmanager] failed to set pending seed", e);
        }
    }

    public static void clearPendingSeed() {
        resolve();
        if (clearMethod == null) {
            return;
        }
        try {
            clearMethod.invoke(null);
        } catch (Exception e) {
            DungeonManager.LOGGER.error("[dungeonmanager] failed to clear pending seed", e);
        }
    }
}
