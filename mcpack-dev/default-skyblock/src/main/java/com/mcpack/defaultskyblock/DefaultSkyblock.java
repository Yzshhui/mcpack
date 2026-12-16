package com.mcpack.defaultskyblock;

import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 客户端小 mod：新建世界界面默认选中 Skyblock 世界类型（D-012）。
 *
 * 逻辑全部在 mixin 里，这个类只负责提供 mod 入口和日志。
 */
@Mod(DefaultSkyblock.MODID)
public final class DefaultSkyblock {
    public static final String MODID = "defaultskyblock";
    public static final Logger LOGGER = LoggerFactory.getLogger(MODID);

    public DefaultSkyblock() {
        LOGGER.info("[defaultskyblock] init: new worlds default to skyblockbuilder:skyblock");
    }
}
