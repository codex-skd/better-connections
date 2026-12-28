package com.skd.betterconnections.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.skd.betterconnections.MixedSlabBlock;
import com.skd.betterconnections.MixedSlabModelData;

import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.neoforged.neoforge.client.model.DynamicBlockStateModel;
import org.jspecify.annotations.Nullable;

/**
 * Client-only dynamic model rendering two arbitrary slab models in one block space.
 */
public class MixedSlabBlockStateModel implements DynamicBlockStateModel {
    private final Map<BlockState, BlockStateModel> fallbackModels;

    public MixedSlabBlockStateModel(Map<BlockState, BlockStateModel> fallbackModels) {
        this.fallbackModels = fallbackModels;
    }

    private static MixedSlabModelData getHalfStates(@Nullable BlockAndTintGetter level, @Nullable BlockPos pos) {
        if (level == null || pos == null) {
            return new MixedSlabModelData(MixedSlabBlock.fallbackHalf(SlabType.BOTTOM), MixedSlabBlock.fallbackHalf(SlabType.TOP));
        }
        MixedSlabModelData data = MixedSlabBlock.getHalfStates(level, pos);
        return new MixedSlabModelData(
                MixedSlabBlock.normalizeHalf(data.bottom(), SlabType.BOTTOM),
                MixedSlabBlock.normalizeHalf(data.top(), SlabType.TOP));
    }

    private BlockStateModel resolveModel(BlockState halfState) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft != null) {
            try {
                BlockStateModel model = minecraft.getModelManager().getBlockStateModelSet().get(halfState);
                if (model != null) {
                    return model;
                }
            } catch (RuntimeException ignored) {
                // Model set not ready yet: use the map captured while baking.
            }
        }
        BlockStateModel model = this.fallbackModels.get(halfState);
        if (model != null) {
            return model;
        }
        BlockState fallback = MixedSlabBlock.fallbackHalf(SlabType.BOTTOM);
        model = this.fallbackModels.get(fallback);
        if (model != null) {
            return model;
        }
        if (minecraft != null) {
            try {
                return minecraft.getModelManager().getBlockStateModelSet().missingModel();
            } catch (RuntimeException ignored) {
                // Fall through to the empty fallback below.
            }
        }
        return EMPTY_MODEL;
    }

    private static int bottomTintCount(BlockState bottomState) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null) {
            return 0;
        }
        try {
            BlockColors blockColors = minecraft.getBlockColors();
            return blockColors == null ? 0 : blockColors.getTintSources(bottomState).size();
        } catch (RuntimeException ignored) {
            return 0;
        }
    }

    @SuppressWarnings("deprecation")
    @Override
    public void collectParts(RandomSource random, List<BlockStateModelPart> output) {
        MixedSlabModelData halves = getHalfStates(null, null);
        this.collectParts(random, output, halves);
    }

    private void collectParts(RandomSource random, List<BlockStateModelPart> output, MixedSlabModelData halves) {
        BlockStateModel bottomModel = this.resolveModel(halves.bottom());
        BlockStateModel topModel = this.resolveModel(halves.top());
        bottomModel.collectParts(random, output);
        List<BlockStateModelPart> topParts = new ArrayList<>();
        topModel.collectParts(random, topParts);
        int offset = bottomTintCount(halves.bottom());
        if (offset == 0) {
            output.addAll(topParts);
        } else {
            for (BlockStateModelPart part : topParts) {
                output.add(new TintOffsetPart(part, offset));
            }
        }
    }

    @Override
    public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random,
            List<BlockStateModelPart> output) {
        MixedSlabModelData halves = getHalfStates(level, pos);
        BlockStateModel bottomModel = this.resolveModel(halves.bottom());
        BlockStateModel topModel = this.resolveModel(halves.top());
        bottomModel.collectParts(level, pos, halves.bottom(), random, output);
        List<BlockStateModelPart> topParts = new ArrayList<>();
        topModel.collectParts(level, pos, halves.top(), random, topParts);
        int offset = bottomTintCount(halves.bottom());
        if (offset == 0) {
            output.addAll(topParts);
        } else {
            for (BlockStateModelPart part : topParts) {
                output.add(new TintOffsetPart(part, offset));
            }
        }
    }

    @SuppressWarnings("deprecation")
    @Override
    public Material.Baked particleMaterial() {
        MixedSlabModelData halves = getHalfStates(null, null);
        return this.resolveModel(halves.top()).particleMaterial();
    }

    @Override
    public Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        MixedSlabModelData halves = getHalfStates(level, pos);
        return this.resolveModel(halves.top()).particleMaterial(level, pos, halves.top());
    }

    @SuppressWarnings("deprecation")
    @Override
    public int materialFlags() {
        MixedSlabModelData halves = getHalfStates(null, null);
        return this.resolveModel(halves.bottom()).materialFlags() | this.resolveModel(halves.top()).materialFlags();
    }

    @Override
    public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        MixedSlabModelData halves = getHalfStates(level, pos);
        return this.resolveModel(halves.bottom()).materialFlags(level, pos, halves.bottom())
                | this.resolveModel(halves.top()).materialFlags(level, pos, halves.top());
    }

    @Override
    public @Nullable Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
        MixedSlabModelData halves = getHalfStates(level, pos);
        BlockStateModel bottomModel = this.resolveModel(halves.bottom());
        BlockStateModel topModel = this.resolveModel(halves.top());
        Object bottomKey = bottomModel.createGeometryKey(level, pos, halves.bottom(), random);
        if (bottomKey == null) {
            return null;
        }
        Object topKey = topModel.createGeometryKey(level, pos, halves.top(), random);
        if (topKey == null) {
            return null;
        }
        return new GeometryKey(halves.bottom(), halves.top(), bottomKey, topKey);
    }

    private record GeometryKey(BlockState bottom, BlockState top, Object bottomKey, Object topKey) {
    }

    private static final class TintOffsetPart implements BlockStateModelPart {
        private final BlockStateModelPart delegate;
        private final int offset;

        private TintOffsetPart(BlockStateModelPart delegate, int offset) {
            this.delegate = delegate;
            this.offset = offset;
        }

        @Override
        public List<BakedQuad> getQuads(@Nullable Direction direction) {
            List<BakedQuad> quads = this.delegate.getQuads(direction);
            if (quads.isEmpty() || this.offset == 0) {
                return quads;
            }
            boolean hasTinted = false;
            for (BakedQuad quad : quads) {
                if (quad.materialInfo().tintIndex() != -1) {
                    hasTinted = true;
                    break;
                }
            }
            if (!hasTinted) {
                return quads;
            }
            List<BakedQuad> shifted = new ArrayList<>(quads.size());
            for (BakedQuad quad : quads) {
                shifted.add(shiftTint(quad, this.offset));
            }
            return shifted;
        }

        private static BakedQuad shiftTint(BakedQuad quad, int offset) {
            BakedQuad.MaterialInfo info = quad.materialInfo();
            if (info.tintIndex() == -1) {
                return quad;
            }
            BakedQuad.MaterialInfo shiftedInfo = new BakedQuad.MaterialInfo(
                    info.sprite(),
                    info.layer(),
                    info.itemRenderType(),
                    info.itemGlintRenderType(),
                    info.itemGlintSpecialRenderType(),
                    info.tintIndex() + offset,
                    info.shadeDirectionOverride(),
                    info.lightEmission(),
                    info.ambientOcclusion());
            return new BakedQuad(
                    quad.position0(),
                    quad.position1(),
                    quad.position2(),
                    quad.position3(),
                    quad.packedUV0(),
                    quad.packedUV1(),
                    quad.packedUV2(),
                    quad.packedUV3(),
                    quad.direction(),
                    shiftedInfo,
                    quad.bakedNormals(),
                    quad.bakedColors());
        }

        @SuppressWarnings("deprecation")
        @Override
        public boolean useAmbientOcclusion() {
            return this.delegate.useAmbientOcclusion();
        }

        @Override
        public Material.Baked particleMaterial() {
            return this.delegate.particleMaterial();
        }

        @Override
        public int materialFlags() {
            return this.delegate.materialFlags();
        }
    }

    private static final BlockStateModel EMPTY_MODEL = new BlockStateModel() {
        @Override
        public void collectParts(RandomSource random, List<BlockStateModelPart> output) {
        }

        @Override
        public Material.Baked particleMaterial() {
            throw new IllegalStateException("No baked model available for mixed slab half");
        }

        @Override
        public int materialFlags() {
            return 0;
        }
    };
}
