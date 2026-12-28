package com.skd.betterconnections;

import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * Shared placement rules for combining two different slab blocks.
 */
public final class MixedSlabPlacement {
    private MixedSlabPlacement() {
    }

    public static boolean isMixable(BlockState existingState, BlockState otherState) {
        if (!(existingState.getBlock() instanceof SlabBlock) || !(otherState.getBlock() instanceof SlabBlock)) {
            return false;
        }
        if (existingState.getBlock() == otherState.getBlock()) {
            return false;
        }
        if (existingState.hasBlockEntity() || otherState.hasBlockEntity()) {
            return false;
        }
        if (!existingState.hasProperty(SlabBlock.TYPE) || !otherState.hasProperty(SlabBlock.TYPE)) {
            return false;
        }
        if (!existingState.hasProperty(SlabBlock.WATERLOGGED) || !otherState.hasProperty(SlabBlock.WATERLOGGED)) {
            return false;
        }
        return existingState.getValue(SlabBlock.TYPE) != SlabType.DOUBLE;
    }

    public static SlabType emptyHalf(SlabType existingType) {
        return existingType == SlabType.BOTTOM ? SlabType.TOP : SlabType.BOTTOM;
    }
}
