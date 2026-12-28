package com.skd.betterconnections;

import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.data.ModelProperty;
import org.jspecify.annotations.Nullable;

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
    protected void saveAdditional(ValueOutput output) {
        output.store("bottom", BlockState.CODEC, this.bottom);
        output.store("top", BlockState.CODEC, this.top);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        BlockState loadedBottom = readHalf(input, "bottom", SlabType.BOTTOM);
        BlockState loadedTop = readHalf(input, "top", SlabType.TOP);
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

    private static BlockState readHalf(ValueInput input, String key, SlabType type) {
        try {
            Optional<BlockState> parsed = input.read(key, BlockState.CODEC);
            if (parsed.isPresent()) {
                return MixedSlabBlock.normalizeHalf(parsed.get(), type);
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
