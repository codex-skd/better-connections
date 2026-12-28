package com.skd.betterconnections;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.fabricmc.api.ModInitializer;

public class BetterConnections implements ModInitializer {
    public static final String MODID = "better_connections";
    public static final Logger LOGGER = LogUtils.getLogger();

    @Override
    public void onInitialize() {
        LOGGER.info("Initializing Better Connections");
    }
}
