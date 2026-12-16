package com.mcpack.dungeonmanager.dimension;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

/**
 * 副本的软边界（D-033）：只是一个逻辑上的方框，**不挡人、不扣血、不画墙**。
 *
 * 之前用的是原版 {@code WorldBorder}，三个问题一起冒出来：墙是原版那张会动的条纹贴图、
 * 贴到脸上很晃眼；原版墙没法定制「只在近处显示」；而且它会真的把玩家挡住 / 推回来。
 * 现在改成自己记一个矩形，唯一的作用就是判断「出界 / 回界」用来发提示。
 *
 * 想要「靠近才看得到的墙」得写客户端渲染（自己画一层半透明面），不是原版边界能做的。
 */
public final class RaidBoundary {

    /** 方形区域的中心与半边长（格）。 */
    public record Rect(int centerX, int centerZ, int halfSize) {

        /** 到边界还剩多少格（正数在里面，负数已经出界）。 */
        public double distance(double x, double z) {
            double dx = Math.abs(x - this.centerX);
            double dz = Math.abs(z - this.centerZ);
            return this.halfSize - Math.max(dx, dz);
        }
    }

    private static final Map<ResourceKey<Level>, Rect> RECTS = new ConcurrentHashMap<>();

    private RaidBoundary() {
    }

    public static void set(ResourceKey<Level> key, int centerX, int centerZ, int size) {
        RECTS.put(key, new Rect(centerX, centerZ, size / 2));
    }

    public static Rect get(ResourceKey<Level> key) {
        return RECTS.get(key);
    }

    public static void forget(ResourceKey<Level> key) {
        RECTS.remove(key);
    }

    public static void reset() {
        RECTS.clear();
    }

    /** 这个实体离副本边界还有多少格；没有边界信息就当在正中间（返回 Double.MAX_VALUE）。 */
    public static double distance(Entity entity) {
        Rect rect = RECTS.get(entity.level().dimension());
        return rect == null ? Double.MAX_VALUE : rect.distance(entity.getX(), entity.getZ());
    }
}
