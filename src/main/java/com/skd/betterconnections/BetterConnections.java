package com.skd.betterconnections;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(BetterConnections.MODID)
public class BetterConnections {
    public static final String MODID = "better_connections";
    public static final Logger LOGGER = LogUtils.getLogger();

    public BetterConnections(FMLJavaModLoadingContext context) {
        LOGGER.info("Initializing Better Connections");
        IEventBus modEventBus = context.getModEventBus();
        MixedSlabBlock.BLOCKS.register(modEventBus);
        MixedSlabBlock.BLOCK_ENTITIES.register(modEventBus);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            BetterConnectionsClient.register(modEventBus);
        }
    }
}
