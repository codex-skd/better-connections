package com.skd.betterconnections;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(BetterConnections.MODID)
public class BetterConnections {
    public static final String MODID = "better_connections";
    public static final Logger LOGGER = LogUtils.getLogger();

    public BetterConnections(FMLJavaModLoadingContext context) {
        LOGGER.info("Initializing Better Connections");
        BusGroup modBusGroup = context.getModBusGroup();
        MixedSlabBlock.BLOCKS.register(modBusGroup);
        MixedSlabBlock.BLOCK_ENTITIES.register(modBusGroup);
    }
}
