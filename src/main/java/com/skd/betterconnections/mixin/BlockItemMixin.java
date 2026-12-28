package com.skd.betterconnections.mixin;

import com.skd.betterconnections.MixedSlabBlock;
import com.skd.betterconnections.MixedSlabPlacement;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockItem.class)
public class BlockItemMixin {

    @Inject(method = "placeBlock", at = @At("HEAD"), cancellable = true, remap = false)
    private void betterConnections$placeBlock(BlockPlaceContext context, BlockState placementState, CallbackInfoReturnable<Boolean> cir) {
        BlockPos pos = context.getClickedPos();
        Level level = context.getLevel();
        BlockState existing = level.getBlockState(pos);
        if (!MixedSlabPlacement.isMixable(existing, placementState)) {
            return;
        }
        // Always combine here: slabs that override getStateForPlacement may ask for the occupied half, and letting
        // vanilla continue would overwrite the existing slab. MixedSlabBlock.place normalises both halves.
        SlabType existingType = existing.getValue(SlabBlock.TYPE);
        BlockState bottom = existingType == SlabType.BOTTOM ? existing : placementState;
        BlockState top = existingType == SlabType.TOP ? existing : placementState;
        cir.setReturnValue(MixedSlabBlock.place(level, pos, bottom, top));
    }
}
