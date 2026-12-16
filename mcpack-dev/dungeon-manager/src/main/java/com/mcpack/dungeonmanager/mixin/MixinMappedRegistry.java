package com.mcpack.dungeonmanager.mixin;

import com.mcpack.dungeonmanager.DungeonManager;
import com.mcpack.dungeonmanager.dimension.IRaidRegistryAccessor;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.Holder;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.RegistrationInfo;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/**
 * 往「已冻结」的注册表（LEVEL_STEM）里插/拔运行时条目。
 *
 * 做法比 Brecher's 的版本简单：直接临时把 frozen 置 false、调原版 register、
 * 再恢复 frozen。byValue / byLocation 两个内部 map 用反射清。
 */
@Mixin(MappedRegistry.class)
public abstract class MixinMappedRegistry<T> implements IRaidRegistryAccessor<T> {

    @Shadow
    @Final
    private Map<ResourceKey<T>, Holder.Reference<T>> byKey;

    @Shadow
    private boolean frozen;

    @Unique
    private final Set<ResourceKey<T>> dungeonmanager$runtimeKeys = ConcurrentHashMap.newKeySet();

    @Unique
    private static Field dungeonmanager$byValue;

    @Unique
    private static Field dungeonmanager$byLocation;

    @Unique
    private static boolean dungeonmanager$fieldsResolved;

    @Unique
    private static void dungeonmanager$resolveFields() {
        if (dungeonmanager$fieldsResolved) {
            return;
        }
        try {
            dungeonmanager$byValue = MappedRegistry.class.getDeclaredField("byValue");
            dungeonmanager$byValue.setAccessible(true);
            dungeonmanager$byLocation = MappedRegistry.class.getDeclaredField("byLocation");
            dungeonmanager$byLocation.setAccessible(true);
        } catch (Exception e) {
            DungeonManager.LOGGER.warn("[dungeonmanager] could not resolve registry internal maps", e);
        }
        dungeonmanager$fieldsResolved = true;
    }

    @Override
    public void dungeonmanager$registerRuntime(ResourceKey<T> key, T value) {
        if (this.byKey.containsKey(key)) {
            return;
        }
        MappedRegistry<T> self = (MappedRegistry<T>) (Object) this;
        boolean wasFrozen = this.frozen;
        this.frozen = false;
        try {
            self.register(key, value, RegistrationInfo.BUILT_IN);
            this.dungeonmanager$runtimeKeys.add(key);
            DungeonManager.LOGGER.info("[dungeonmanager] registered runtime registry entry {}", key.location());
        } finally {
            this.frozen = wasFrozen;
        }
    }

    @Override
    public void dungeonmanager$removeRuntimeEntry(ResourceKey<T> key) {
        // 兜底：level.dat 里残留的维度条目没经过 registerRuntime，也要能删
        if (!this.byKey.containsKey(key)) {
            return;
        }
        this.dungeonmanager$runtimeKeys.remove(key);
        Holder.Reference<T> holder = this.byKey.remove(key);
        dungeonmanager$resolveFields();
        try {
            if (holder != null && holder.isBound()) {
                Object value = holder.value();
                if (dungeonmanager$byValue != null) {
                    Map<Object, Object> byValue = (Map<Object, Object>) dungeonmanager$byValue.get(this);
                    byValue.remove(value);
                }
                if (dungeonmanager$byLocation != null) {
                    Map<Object, Object> byLocation = (Map<Object, Object>) dungeonmanager$byLocation.get(this);
                    byLocation.remove(key.location());
                }
            }
        } catch (Exception e) {
            DungeonManager.LOGGER.warn("[dungeonmanager] failed to remove registry entry {}", key.location(), e);
        }
        DungeonManager.LOGGER.info("[dungeonmanager] removed runtime registry entry {}", key.location());
    }
}
