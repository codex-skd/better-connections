package com.skd.betterconnections.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.skd.betterconnections.MixedSlabBlock;
import com.skd.betterconnections.MixedSlabBlockEntity;
import com.skd.betterconnections.MixedSlabModelData;

import net.minecraft.client.Minecraft;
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
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.data.ModelProperty;
import org.jspecify.annotations.Nullable;

/**
 * Client-only dynamic model rendering two arbitrary slab models in one block space.
 */
public class MixedSlabBlockStateModel implements BlockStateModel {
    private static final int MAX_HALF_TINT_SOURCES = 4;
    private static final int TOP_TINT_OFFSET = 4;
    private static final ModelProperty<HalfModelData> HALF_MODEL_DATA = new ModelProperty<>();

    private final Map<BlockState, BlockStateModel> fallbackModels;

    public MixedSlabBlockStateModel(Map<BlockState, BlockStateModel> fallbackModels) {
        this.fallbackModels = fallbackModels;
    }

    private static MixedSlabModelData getHalfStates(@Nullable ModelData modelData) {
        MixedSlabModelData data = modelData == null ? null : modelData.get(MixedSlabBlockEntity.MODEL_DATA);
        if (data == null) {
            return new MixedSlabModelData(MixedSlabBlock.fallbackHalf(SlabType.BOTTOM), MixedSlabBlock.fallbackHalf(SlabType.TOP));
        }
        return new MixedSlabModelData(
                MixedSlabBlock.normalizeHalf(data.bottom(), SlabType.BOTTOM),
                MixedSlabBlock.normalizeHalf(data.top(), SlabType.TOP));
    }

    private static ModelData safeData(@Nullable ModelData data) {
        return data == null ? ModelData.EMPTY : data;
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

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData modelData) {
        ModelData sourceData = safeData(modelData);
        MixedSlabModelData halves = getHalfStates(sourceData);
        BlockStateModel bottomModel = this.resolveModel(halves.bottom());
        BlockStateModel topModel = this.resolveModel(halves.top());
        ModelData bottomData = bottomModel.getModelData(level, pos, halves.bottom(), sourceData);
        ModelData topData = topModel.getModelData(level, pos, halves.top(), sourceData);
        return sourceData.derive()
                .with(HALF_MODEL_DATA, new HalfModelData(halves, bottomData, topData))
                .build();
    }

    @SuppressWarnings("deprecation")
    @Override
    public void collectParts(RandomSource random, List<BlockStateModelPart> output) {
        this.collectParts(random, output, ModelData.EMPTY);
    }

    @Override
    public void collectParts(RandomSource random, List<BlockStateModelPart> output, ModelData data) {
        ModelData sourceData = safeData(data);
        HalfModelData halfData = sourceData.get(HALF_MODEL_DATA);
        if (halfData == null) {
            halfData = new HalfModelData(getHalfStates(sourceData), sourceData, sourceData);
        }
        MixedSlabModelData halves = halfData.halves();
        BlockStateModel bottomModel = this.resolveModel(halves.bottom());
        BlockStateModel topModel = this.resolveModel(halves.top());
        List<BlockStateModelPart> bottomParts = new ArrayList<>();
        bottomModel.collectParts(random, bottomParts, halfData.bottomData());
        for (BlockStateModelPart part : bottomParts) {
            output.add(new TintRemapPart(part, false));
        }
        List<BlockStateModelPart> topParts = new ArrayList<>();
        topModel.collectParts(random, topParts, halfData.topData());
        for (BlockStateModelPart part : topParts) {
            output.add(new TintRemapPart(part, true));
        }
    }

    @SuppressWarnings("deprecation")
    @Override
    public Material.Baked particleMaterial() {
        MixedSlabModelData halves = getHalfStates(null);
        return this.resolveModel(halves.top()).particleMaterial();
    }

    @Override
    public Material.Baked particleMaterial(@Nullable ModelData data) {
        ModelData sourceData = safeData(data);
        HalfModelData halfData = sourceData.get(HALF_MODEL_DATA);
        if (halfData == null) {
            halfData = new HalfModelData(getHalfStates(sourceData), sourceData, sourceData);
        }
        return this.resolveModel(halfData.halves().top()).particleMaterial(halfData.topData());
    }

    @BakedQuad.MaterialFlags
    @Override
    public int materialFlags() {
        // Forge's materialFlags() has no position or ModelData argument, so report both flags that
        // can hide a half when missing: translucent (1) and animated (2).
        return BakedQuad.FLAG_TRANSLUCENT | BakedQuad.FLAG_ANIMATED;
    }

    private record HalfModelData(MixedSlabModelData halves, ModelData bottomData, ModelData topData) {
    }

    private static final class TintRemapPart implements BlockStateModelPart {
        private final BlockStateModelPart delegate;
        private final boolean top;

        private TintRemapPart(BlockStateModelPart delegate, boolean top) {
            this.delegate = delegate;
            this.top = top;
        }

        @Override
        public List<BakedQuad> getQuads(@Nullable Direction direction) {
            List<BakedQuad> quads = this.delegate.getQuads(direction);
            if (quads.isEmpty()) {
                return quads;
            }
            List<BakedQuad> remapped = null;
            for (int i = 0; i < quads.size(); i++) {
                BakedQuad quad = quads.get(i);
                int tintIndex = quad.materialInfo().tintIndex();
                if (tintIndex == -1) {
                    continue;
                }
                int newTintIndex;
                if (tintIndex >= 0 && tintIndex < MAX_HALF_TINT_SOURCES) {
                    newTintIndex = this.top ? tintIndex + TOP_TINT_OFFSET : tintIndex;
                } else {
                    newTintIndex = -1;
                }
                if (newTintIndex == tintIndex) {
                    continue;
                }
                if (remapped == null) {
                    remapped = new ArrayList<>(quads);
                }
                remapped.set(i, withTintIndex(quad, newTintIndex));
            }
            return remapped == null ? quads : remapped;
        }

        private static BakedQuad withTintIndex(BakedQuad quad, int tintIndex) {
            BakedQuad.MaterialInfo info = quad.materialInfo();
            BakedQuad.MaterialInfo shiftedInfo = new BakedQuad.MaterialInfo(
                    info.sprite(),
                    info.layer(),
                    info.itemRenderType(),
                    info.itemGlintRenderType(),
                    info.itemGlintSpecialRenderType(),
                    tintIndex,
                    info.shadeDirectionOverride(),
                    info.lightEmission());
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
                    shiftedInfo);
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
