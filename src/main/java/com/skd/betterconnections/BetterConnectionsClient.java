package com.skd.betterconnections;

import java.util.Map;

import com.skd.betterconnections.client.MixedSlabBakedModel;
import com.skd.betterconnections.client.MixedSlabClientExtensions;

import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

@Mod(value = BetterConnections.MODID, dist = Dist.CLIENT)
public class BetterConnectionsClient {
    public BetterConnectionsClient(IEventBus modEventBus) {
        modEventBus.addListener(this::registerClientExtensions);
        modEventBus.addListener(this::registerBlockColors);
        modEventBus.addListener(this::modifyBakingResult);
    }

    private void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerBlock(new MixedSlabClientExtensions(), MixedSlabBlock.BLOCK.get());
    }

    private void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register(MixedSlabClientExtensions.BLOCK_COLOR, MixedSlabBlock.BLOCK.get());
    }

    private void modifyBakingResult(ModelEvent.ModifyBakingResult event) {
        Map<ModelResourceLocation, BakedModel> models = event.getModels();
        MixedSlabBakedModel mixedModel = new MixedSlabBakedModel();
        for (BlockState state : MixedSlabBlock.BLOCK.get().getStateDefinition().getPossibleStates()) {
            models.put(BlockModelShaper.stateToModelLocation(state), mixedModel);
        }
    }
}
