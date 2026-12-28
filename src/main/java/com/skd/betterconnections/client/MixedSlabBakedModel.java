package com.skd.betterconnections.client;

import java.util.ArrayList;
import java.util.List;

import com.skd.betterconnections.MixedSlabBlock;
import com.skd.betterconnections.MixedSlabBlockEntity;
import com.skd.betterconnections.MixedSlabModelData;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.EmptyModel;
import net.neoforged.neoforge.client.model.IDynamicBakedModel;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import net.neoforged.neoforge.common.util.TriState;
import org.jetbrains.annotations.Nullable;

/**
 * Client-only dynamic model rendering two arbitrary slab models in one block space.
 */
public class MixedSlabBakedModel implements IDynamicBakedModel {
    private static final ModelProperty<ModelData> BOTTOM_MODEL_DATA = new ModelProperty<>();
    private static final ModelProperty<ModelData> TOP_MODEL_DATA = new ModelProperty<>();

    private static MixedSlabModelData getHalfStates(@Nullable ModelData data) {
        MixedSlabModelData halves = data != null ? data.get(MixedSlabBlockEntity.MODEL_DATA) : null;
        if (halves == null) {
            return new MixedSlabModelData(MixedSlabBlock.fallbackHalf(SlabType.BOTTOM), MixedSlabBlock.fallbackHalf(SlabType.TOP));
        }
        return new MixedSlabModelData(
                MixedSlabBlock.normalizeHalf(halves.bottom(), SlabType.BOTTOM),
                MixedSlabBlock.normalizeHalf(halves.top(), SlabType.TOP));
    }

    private static ModelData getHalfData(@Nullable ModelData data, ModelProperty<ModelData> property) {
        ModelData halfData = data != null ? data.get(property) : null;
        return halfData != null ? halfData : ModelData.EMPTY;
    }

    private static BakedModel resolveModel(BlockState halfState) {
        try {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft != null) {
                BakedModel model = minecraft.getBlockRenderer().getBlockModelShaper().getBlockModel(halfState);
                if (model != null) {
                    return model;
                }
            }
        } catch (RuntimeException ignored) {
            // Model set not ready yet: try the fallback slab below.
        }
        try {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft != null) {
                BakedModel model = minecraft.getBlockRenderer().getBlockModelShaper()
                        .getBlockModel(MixedSlabBlock.fallbackHalf(SlabType.BOTTOM));
                if (model != null) {
                    return model;
                }
            }
        } catch (RuntimeException ignored) {
            // Fall through to the empty fallback below.
        }
        return EmptyModel.BAKED;
    }

    private static BakedQuad shiftTint(BakedQuad quad, int factor, int offset) {
        int tintIndex = quad.getTintIndex();
        if (tintIndex == -1) {
            return quad;
        }
        return new BakedQuad(
                quad.getVertices(),
                tintIndex * factor + offset,
                quad.getDirection(),
                quad.getSprite(),
                quad.isShade(),
                quad.hasAmbientOcclusion());
    }

    private static void appendHalf(List<BakedQuad> output, BlockState halfState, @Nullable Direction side, RandomSource rand,
            ModelData data, @Nullable RenderType renderType, int tintFactor, int tintOffset) {
        BakedModel model = resolveModel(halfState);
        if (renderType != null && !model.getRenderTypes(halfState, rand, data).contains(renderType)) {
            return;
        }
        List<BakedQuad> quads = model.getQuads(halfState, side, rand, data, renderType);
        for (BakedQuad quad : quads) {
            output.add(shiftTint(quad, tintFactor, tintOffset));
        }
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand, ModelData extraData,
            @Nullable RenderType renderType) {
        MixedSlabModelData halves = getHalfStates(extraData);
        List<BakedQuad> quads = new ArrayList<>();
        RandomSource bottomRand = RandomSource.create(rand.nextLong());
        RandomSource topRand = RandomSource.create(rand.nextLong());
        appendHalf(quads, halves.bottom(), side, bottomRand, getHalfData(extraData, BOTTOM_MODEL_DATA), renderType, 2, 0);
        appendHalf(quads, halves.top(), side, topRand, getHalfData(extraData, TOP_MODEL_DATA), renderType, 2, 1);
        return quads;
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource rand, ModelData data) {
        MixedSlabModelData halves = getHalfStates(data);
        BakedModel bottomModel = resolveModel(halves.bottom());
        BakedModel topModel = resolveModel(halves.top());
        ChunkRenderTypeSet bottomTypes = bottomModel.getRenderTypes(halves.bottom(), RandomSource.create(rand.nextLong()), getHalfData(data, BOTTOM_MODEL_DATA));
        ChunkRenderTypeSet topTypes = topModel.getRenderTypes(halves.top(), RandomSource.create(rand.nextLong()), getHalfData(data, TOP_MODEL_DATA));
        return ChunkRenderTypeSet.union(bottomTypes, topTypes);
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data) {
        ModelData base = data != null ? data : ModelData.EMPTY;
        MixedSlabModelData halves = getHalfStates(base);
        BakedModel bottomModel = resolveModel(halves.bottom());
        BakedModel topModel = resolveModel(halves.top());
        ModelData bottomData = bottomModel.getModelData(level, pos, halves.bottom(), ModelData.EMPTY);
        ModelData topData = topModel.getModelData(level, pos, halves.top(), ModelData.EMPTY);
        return base.derive()
                .with(MixedSlabBlockEntity.MODEL_DATA, halves)
                .with(BOTTOM_MODEL_DATA, bottomData != null ? bottomData : ModelData.EMPTY)
                .with(TOP_MODEL_DATA, topData != null ? topData : ModelData.EMPTY)
                .build();
    }

    @Override
    public TriState useAmbientOcclusion(BlockState state, ModelData data, RenderType renderType) {
        MixedSlabModelData halves = getHalfStates(data);
        TriState bottomAo = resolveModel(halves.bottom())
                .useAmbientOcclusion(halves.bottom(), getHalfData(data, BOTTOM_MODEL_DATA), renderType);
        TriState topAo = resolveModel(halves.top())
                .useAmbientOcclusion(halves.top(), getHalfData(data, TOP_MODEL_DATA), renderType);
        if (bottomAo == TriState.FALSE && topAo == TriState.FALSE) {
            return TriState.FALSE;
        }
        if (bottomAo == TriState.FALSE || topAo == TriState.FALSE) {
            return TriState.DEFAULT;
        }
        if (bottomAo == TriState.TRUE || topAo == TriState.TRUE) {
            return TriState.TRUE;
        }
        return TriState.DEFAULT;
    }

    @Override
    public boolean useAmbientOcclusion() {
        return true;
    }

    @Override
    public boolean isGui3d() {
        return false;
    }

    @Override
    public boolean usesBlockLight() {
        return true;
    }

    @Override
    public boolean isCustomRenderer() {
        return false;
    }

    @Override
    public TextureAtlasSprite getParticleIcon() {
        MixedSlabModelData halves = getHalfStates(ModelData.EMPTY);
        return resolveModel(halves.top()).getParticleIcon(ModelData.EMPTY);
    }

    @Override
    public TextureAtlasSprite getParticleIcon(ModelData data) {
        MixedSlabModelData halves = getHalfStates(data);
        return resolveModel(halves.top()).getParticleIcon(getHalfData(data, TOP_MODEL_DATA));
    }

    @Override
    public ItemTransforms getTransforms() {
        return ItemTransforms.NO_TRANSFORMS;
    }

    @Override
    public ItemOverrides getOverrides() {
        return ItemOverrides.EMPTY;
    }
}
