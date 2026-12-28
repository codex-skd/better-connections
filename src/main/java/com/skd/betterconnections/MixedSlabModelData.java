package com.skd.betterconnections;

import net.minecraft.world.level.block.state.BlockState;

/**
 * Immutable model data for a mixed slab. Both states are normalised slab states.
 */
public record MixedSlabModelData(BlockState bottom, BlockState top) {
}
