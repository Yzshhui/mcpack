package com.mcpack.dungeonmanager.dimension;

/**
 * D-252：给 confluence 混入用的线程上下文 —— 「当前这段服务端调用链是不是在泰拉瑞亚维度里」。
 * 单独放普通类（混入类里不能有非 private 的 static 字段，实测启动会 InvalidMixinException）。
 */
public final class TerrariaMixinContext {

    private static final ThreadLocal<Boolean> TERRARIA_NOW = ThreadLocal.withInitial(() -> Boolean.FALSE);

    private TerrariaMixinContext() {
    }

    public static boolean isTerrariaNow() {
        return Boolean.TRUE.equals(TERRARIA_NOW.get());
    }

    public static void setTerraria(boolean value) {
        TERRARIA_NOW.set(value);
    }

    public static void clear() {
        TERRARIA_NOW.remove();
    }
}
