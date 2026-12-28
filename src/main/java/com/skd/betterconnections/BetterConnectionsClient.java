package com.skd.betterconnections;

import java.util.Map;

import com.skd.betterconnections.client.MixedSlabBlockStateModel;
import com.skd.betterconnections.client.MixedSlabClientExtensions;

import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

@Mod(value = BetterConnections.MODID, dist = Dist.CLIENT)
public class BetterConnectionsClient {
    public BetterConnectionsClient(IEventBus modEventBus) {
        modEventBus.addListener(this::registerClientExtensions);
        modEventBus.addListener(this::modifyBakingResult);
    }

    private void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerBlock(new MixedSlabClientExtensions(), MixedSlabBlock.BLOCK.get());
    }

    private void modifyBakingResult(ModelEvent.ModifyBakingResult event) {
        Map<BlockState, BlockStateModel> models = event.getBakingResult().blockStateModels();
        MixedSlabBlockStateModel mixedModel = new MixedSlabBlockStateModel(models);
        for (BlockState state : MixedSlabBlock.BLOCK.get().getStateDefinition().getPossibleStates()) {
            models.put(state, mixedModel);
        }
    }
}
