package com.skd.betterconnections;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(BetterConnections.MODID)
public class BetterConnections {
    public static final String MODID = "better_connections";
    public static final Logger LOGGER = LogUtils.getLogger();

    public BetterConnections(IEventBus modEventBus) {
        LOGGER.info("Initializing Better Connections");
        MixedSlabBlock.BLOCKS.register(modEventBus);
        MixedSlabBlock.BLOCK_ENTITIES.register(modEventBus);
    }
}
