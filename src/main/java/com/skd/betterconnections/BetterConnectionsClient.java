package com.skd.betterconnections;

import java.util.Map;

import com.skd.betterconnections.client.MixedSlabBakedModel;
import com.skd.betterconnections.client.MixedSlabClientExtensions;

import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.IEventBus;

public final class BetterConnectionsClient {
    private BetterConnectionsClient() {
    }

    public static void register(IEventBus modEventBus) {
        BetterConnectionsClient client = new BetterConnectionsClient();
        modEventBus.addListener(client::registerBlockColors);
        modEventBus.addListener(client::modifyBakingResult);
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
