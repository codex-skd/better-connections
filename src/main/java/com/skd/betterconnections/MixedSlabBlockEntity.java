package com.skd.betterconnections;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import org.jetbrains.annotations.Nullable;

public class MixedSlabBlockEntity extends BlockEntity {
    public static final ModelProperty<MixedSlabModelData> MODEL_DATA = new ModelProperty<>();

    private BlockState bottom = MixedSlabBlock.fallbackHalf(SlabType.BOTTOM);
    private BlockState top = MixedSlabBlock.fallbackHalf(SlabType.TOP);

    public MixedSlabBlockEntity(BlockPos pos, BlockState state) {
        super(MixedSlabBlock.BLOCK_ENTITY.get(), pos, state);
    }

    public BlockState getBottom() {
        return this.bottom;
    }

    public BlockState getTop() {
        return this.top;
    }

    public void setStates(@Nullable BlockState bottom, @Nullable BlockState top) {
        BlockState normalisedBottom = MixedSlabBlock.normalizeHalf(bottom, SlabType.BOTTOM);
        BlockState normalisedTop = MixedSlabBlock.normalizeHalf(top, SlabType.TOP);
        if (normalisedBottom.equals(this.bottom) && normalisedTop.equals(this.top)) {
            return;
        }
        this.bottom = normalisedBottom;
        this.top = normalisedTop;
        this.setChanged();
        this.refreshAfterChange();
    }

    public boolean hasStates(BlockState bottom, BlockState top) {
        return this.bottom.equals(bottom) && this.top.equals(top);
    }

    private void refreshAfterChange() {
        if (this.level != null) {
            if (this.level.isClientSide()) {
                this.requestModelDataUpdate();
            }
            BlockState state = this.getBlockState();
            this.level.sendBlockUpdated(this.worldPosition, state, state, 3);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        tag.put("bottom", NbtUtils.writeBlockState(this.bottom));
        tag.put("top", NbtUtils.writeBlockState(this.top));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        BlockState loadedBottom = readHalf(tag, "bottom", SlabType.BOTTOM, registries);
        BlockState loadedTop = readHalf(tag, "top", SlabType.TOP, registries);
        if (loadedBottom.equals(this.bottom) && loadedTop.equals(this.top)) {
            return;
        }
        this.bottom = loadedBottom;
        this.top = loadedTop;
        if (this.level != null && this.level.isClientSide()) {
            this.requestModelDataUpdate();
            BlockState state = this.getBlockState();
            this.level.sendBlockUpdated(this.worldPosition, state, state, 3);
        }
    }

    private static BlockState readHalf(CompoundTag tag, String key, SlabType type, HolderLookup.Provider registries) {
        try {
            if (tag.contains(key, Tag.TAG_COMPOUND)) {
                BlockState parsed = NbtUtils.readBlockState(registries.lookupOrThrow(Registries.BLOCK), tag.getCompound(key));
                return MixedSlabBlock.normalizeHalf(parsed, type);
            }
        } catch (RuntimeException ignored) {
            // Malformed or unknown block state data: fall back to a vanilla slab below.
        }
        return MixedSlabBlock.fallbackHalf(type);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveCustomOnly(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public ModelData getModelData() {
        return ModelData.builder()
                .with(MODEL_DATA, new MixedSlabModelData(this.bottom, this.top))
                .build();
    }
}
