package com.mcpack.dungeonmanager.dimension;

import net.minecraft.resources.ResourceKey;

/**
 * 由 mixin 注入到 {@link net.minecraft.core.MappedRegistry} 的运行时注册表接口。
 */
public interface IRaidRegistryAccessor<T> {

    void dungeonmanager$registerRuntime(ResourceKey<T> key, T value);

    void dungeonmanager$removeRuntimeEntry(ResourceKey<T> key);
}
