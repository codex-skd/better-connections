package com.skd.betterconnections.client;

import com.skd.betterconnections.MixedSlabBlock;
import com.skd.betterconnections.MixedSlabModelData;

import it.unimi.dsi.fastutil.ints.IntList;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.client.extensions.common.IClientBlockExtensions;
import org.jspecify.annotations.Nullable;

public class MixedSlabClientExtensions implements IClientBlockExtensions {

    @Override
    public void collectDynamicTintValues(BlockState state, BlockAndTintGetter level, BlockPos pos, IntList tintValues) {
        MixedSlabModelData halves = MixedSlabBlock.getHalfStates(level, pos);
        BlockColors blockColors = Minecraft.getInstance().getBlockColors();
        if (blockColors == null) {
            return;
        }
        appendTints(blockColors, halves.bottom(), level, pos, tintValues);
        appendTints(blockColors, halves.top(), level, pos, tintValues);
    }

    private static void appendTints(BlockColors blockColors, BlockState halfState, BlockAndTintGetter level, BlockPos pos,
            IntList tintValues) {
        BlockState normalised = MixedSlabBlock.normalizeHalf(halfState, halfState.hasProperty(net.minecraft.world.level.block.SlabBlock.TYPE)
                ? halfState.getValue(net.minecraft.world.level.block.SlabBlock.TYPE)
                : SlabType.BOTTOM);
        for (BlockTintSource source : blockColors.getTintSources(normalised)) {
            tintValues.add(source.colorInWorld(normalised, level, pos));
        }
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
}
