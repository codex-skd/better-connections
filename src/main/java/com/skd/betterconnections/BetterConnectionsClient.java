package com.skd.betterconnections;

import java.util.Map;

import com.skd.betterconnections.client.MixedSlabBlockStateModel;
import com.skd.betterconnections.client.MixedSlabClientExtensions;

import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BetterConnections.MODID, value = Dist.CLIENT)
public class BetterConnectionsClient {
    @SubscribeEvent
    public static void modifyBakingResult(ModelEvent.ModifyBakingResult event) {
        Map<BlockState, BlockStateModel> models = event.getResults().blockStateModels();
        MixedSlabBlockStateModel mixedModel = new MixedSlabBlockStateModel(models);
        for (BlockState state : MixedSlabBlock.BLOCK.get().getStateDefinition().getPossibleStates()) {
            models.put(state, mixedModel);
        }
    }

    @SubscribeEvent
    public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register(MixedSlabClientExtensions.createTintSources(event.getBlockColors()), MixedSlabBlock.BLOCK.get());
    }
}
