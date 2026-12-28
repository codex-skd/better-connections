package com.skd.betterconnections.client;

import java.util.ArrayList;
import java.util.List;

import com.skd.betterconnections.MixedSlabBlock;
import com.skd.betterconnections.MixedSlabBlockEntity;
import com.skd.betterconnections.MixedSlabModelData;

import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.client.extensions.common.IClientBlockExtensions;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.data.ModelDataManager;
import org.jspecify.annotations.Nullable;

public class MixedSlabClientExtensions implements IClientBlockExtensions {
    private static final int MAX_HALF_TINT_SOURCES = 4;
    private static final int TOTAL_TINT_SOURCES = 8;

    public static List<BlockTintSource> createTintSources(BlockColors blockColors) {
        List<BlockTintSource> sources = new ArrayList<>(TOTAL_TINT_SOURCES);
        for (int slot = 0; slot < TOTAL_TINT_SOURCES; slot++) {
            boolean top = slot >= MAX_HALF_TINT_SOURCES;
            int index = top ? slot - MAX_HALF_TINT_SOURCES : slot;
            sources.add(new MixedSlabTintSource(blockColors, top, index));
        }
        return sources;
    }

    @Override
    public boolean addHitEffects(BlockState state, Level level, @Nullable HitResult target, ParticleEngine manager) {
        if (!(state.getBlock() instanceof MixedSlabBlock)) {
            return false;
        }
        BlockPos pos;
        boolean top;
        Direction direction = Direction.UP;
        if (target instanceof BlockHitResult hit) {
            pos = hit.getBlockPos();
            direction = hit.getDirection();
            top = hit.getLocation().y > pos.getY() + 0.5 || direction == Direction.UP;
            if (direction == Direction.DOWN) {
                top = false;
            }
        } else if (target != null) {
            pos = BlockPos.containing(target.getLocation());
            top = MixedSlabBlock.targetsTop(pos, Minecraft.getInstance().player);
        } else {
            return false;
        }
        if (!(level instanceof ClientLevel clientLevel)) {
            return false;
        }
        BlockState halfState = MixedSlabBlock.getHalfState(level, pos, top);
        spawnHitParticle(clientLevel, pos, halfState, direction, manager);
        return true;
    }

    private static void spawnHitParticle(ClientLevel level, BlockPos pos, BlockState halfState, Direction direction, ParticleEngine manager) {
        VoxelShape shape = halfState.getShape(level, pos);
        if (shape.isEmpty()) {
            return;
        }
        AABB bounds = shape.bounds();
        double xp = pos.getX() + level.getRandom().nextDouble() * (bounds.maxX - bounds.minX - 0.2F) + 0.1F + bounds.minX;
        double yp = pos.getY() + level.getRandom().nextDouble() * (bounds.maxY - bounds.minY - 0.2F) + 0.1F + bounds.minY;
        double zp = pos.getZ() + level.getRandom().nextDouble() * (bounds.maxZ - bounds.minZ - 0.2F) + 0.1F + bounds.minZ;
        if (direction == Direction.DOWN) {
            yp = pos.getY() + bounds.minY - 0.1F;
        } else if (direction == Direction.UP) {
            yp = pos.getY() + bounds.maxY + 0.1F;
        } else if (direction == Direction.NORTH) {
            zp = pos.getZ() + bounds.minZ - 0.1F;
        } else if (direction == Direction.SOUTH) {
            zp = pos.getZ() + bounds.maxZ + 0.1F;
        } else if (direction == Direction.WEST) {
            xp = pos.getX() + bounds.minX - 0.1F;
        } else if (direction == Direction.EAST) {
            xp = pos.getX() + bounds.maxX + 0.1F;
        }
        manager.add(new TerrainParticle(level, xp, yp, zp, 0.0, 0.0, 0.0, halfState, pos)
                .updateSprite(halfState, pos)
                .setPower(0.2F)
                .scale(0.6F));
    }

    @Override
    public boolean addDestroyEffects(BlockState state, Level level, BlockPos pos, ParticleEngine manager) {
        if (!(state.getBlock() instanceof MixedSlabBlock) || !(level instanceof ClientLevel clientLevel)) {
            return false;
        }
        boolean top = MixedSlabBlock.targetsTop(pos, Minecraft.getInstance().player);
        BlockState halfState = MixedSlabBlock.getHalfState(level, pos, top);
        VoxelShape shape = halfState.getShape(level, pos);
        shape.forAllBoxes((x1, y1, z1, x2, y2, z2) -> {
            double widthX = Math.min(1.0, x2 - x1);
            double widthY = Math.min(1.0, y2 - y1);
            double widthZ = Math.min(1.0, z2 - z1);
            int countX = Math.max(2, net.minecraft.util.Mth.ceil(widthX / 0.25));
            int countY = Math.max(2, net.minecraft.util.Mth.ceil(widthY / 0.25));
            int countZ = Math.max(2, net.minecraft.util.Mth.ceil(widthZ / 0.25));
            for (int xx = 0; xx < countX; xx++) {
                for (int yy = 0; yy < countY; yy++) {
                    for (int zz = 0; zz < countZ; zz++) {
                        double relX = (xx + 0.5) / countX;
                        double relY = (yy + 0.5) / countY;
                        double relZ = (zz + 0.5) / countZ;
                        double x = relX * widthX + x1;
                        double y = relY * widthY + y1;
                        double z = relZ * widthZ + z1;
                        manager.add(new TerrainParticle(clientLevel, pos.getX() + x, pos.getY() + y, pos.getZ() + z,
                                relX - 0.5, relY - 0.5, relZ - 0.5, halfState, pos).updateSprite(halfState, pos));
                    }
                }
            }
        });
        return true;
    }

    private static final class MixedSlabTintSource implements BlockTintSource {
        private final BlockColors blockColors;
        private final boolean top;
        private final int index;

        private MixedSlabTintSource(BlockColors blockColors, boolean top, int index) {
            this.blockColors = blockColors;
            this.top = top;
            this.index = index;
        }

        @Override
        public int color(BlockState state) {
            return -1;
        }

        @Override
        public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
            MixedSlabModelData halves = getHalfStates(level, pos);
            if (halves == null) {
                return -1;
            }
            BlockState halfState = MixedSlabBlock.normalizeHalf(
                    this.top ? halves.top() : halves.bottom(),
                    this.top ? SlabType.TOP : SlabType.BOTTOM);
            List<BlockTintSource> sources = this.blockColors.getTintSources(halfState);
            if (this.index >= sources.size()) {
                return -1;
            }
            return sources.get(this.index).colorInWorld(halfState, level, pos);
        }

        private static @Nullable MixedSlabModelData getHalfStates(BlockAndTintGetter level, BlockPos pos) {
            ModelDataManager modelDataManager = level.getModelDataManager();
            if (modelDataManager != null) {
                ModelData modelData = modelDataManager.getAt(pos);
                if (modelData != null) {
                    MixedSlabModelData data = modelData.get(MixedSlabBlockEntity.MODEL_DATA);
                    if (data != null) {
                        return data;
                    }
                }
            }
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof MixedSlabBlockEntity mixedBlockEntity) {
                return new MixedSlabModelData(mixedBlockEntity.getBottom(), mixedBlockEntity.getTop());
            }
            return null;
        }
    }
}
