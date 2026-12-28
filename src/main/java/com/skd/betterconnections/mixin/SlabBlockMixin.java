package com.skd.betterconnections.mixin;

import com.skd.betterconnections.MixedSlabPlacement;

import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SlabBlock.class)
public class SlabBlockMixin {

    @Inject(method = "canBeReplaced", at = @At("HEAD"), cancellable = true, remap = false)
    private void betterConnections$canBeReplaced(BlockState state, BlockPlaceContext context, CallbackInfoReturnable<Boolean> cir) {
        ItemStack itemStack = context.getItemInHand();
        if (!(itemStack.getItem() instanceof BlockItem blockItem)) {
            return;
        }
        if (!MixedSlabPlacement.isMixable(state, blockItem.getBlock().defaultBlockState())) {
            return;
        }
        SlabType type = state.getValue(SlabBlock.TYPE);
        if (context.replacingClickedOnBlock()) {
            boolean above = context.getClickLocation().y - context.getClickedPos().getY() > 0.5;
            Direction clickedFace = context.getClickedFace();
            boolean canReplace = type == SlabType.BOTTOM
                    ? clickedFace == Direction.UP || above && clickedFace.getAxis().isHorizontal()
                    : clickedFace == Direction.DOWN || !above && clickedFace.getAxis().isHorizontal();
            cir.setReturnValue(canReplace);
        } else {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "getStateForPlacement", at = @At("HEAD"), cancellable = true, remap = false)
    private void betterConnections$getStateForPlacement(BlockPlaceContext context, CallbackInfoReturnable<BlockState> cir) {
        SlabBlock self = (SlabBlock) (Object) this;
        BlockState existing = context.getLevel().getBlockState(context.getClickedPos());
        if (!MixedSlabPlacement.isMixable(existing, self.defaultBlockState())) {
            return;
        }
        SlabType existingType = existing.getValue(SlabBlock.TYPE);
        SlabType emptyType = MixedSlabPlacement.emptyHalf(existingType);
        cir.setReturnValue(self.defaultBlockState()
                .setValue(SlabBlock.TYPE, emptyType)
                .setValue(SlabBlock.WATERLOGGED, false));
    }
}
