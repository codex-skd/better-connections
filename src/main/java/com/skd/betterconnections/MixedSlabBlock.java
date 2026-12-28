package com.skd.betterconnections;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

import com.mojang.serialization.MapCodec;
import com.skd.betterconnections.client.MixedSlabClientExtensions;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.client.extensions.common.IClientBlockExtensions;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.Nullable;

public class MixedSlabBlock extends Block implements EntityBlock {
    public static final MapCodec<MixedSlabBlock> CODEC = simpleCodec(MixedSlabBlock::new);

    public static final BooleanProperty SOLID = BooleanProperty.create("solid");
    public static final IntegerProperty LIGHT = IntegerProperty.create("light", 0, 15);

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, BetterConnections.MODID);
    public static final RegistryObject<MixedSlabBlock> BLOCK = BLOCKS.register("mixed_slab", () -> new MixedSlabBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.STONE)
            .strength(2.0F, 6.0F)
            .sound(SoundType.STONE)
            .noLootTable()
            .lightLevel(state -> state.getValue(LIGHT))
            .isRedstoneConductor((state, level, pos) -> state.getValue(SOLID))
            .isSuffocating((state, level, pos) -> state.getValue(SOLID))
            .isViewBlocking((state, level, pos) -> state.getValue(SOLID))
            .isValidSpawn((state, level, pos, type) -> state.getValue(SOLID) && state.getValue(LIGHT) < 14)));

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE,
            BetterConnections.MODID);
    public static final RegistryObject<BlockEntityType<MixedSlabBlockEntity>> BLOCK_ENTITY = BLOCK_ENTITIES
            .register("mixed_slab", () -> BlockEntityType.Builder.of(MixedSlabBlockEntity::new, BLOCK.get()).build(null));

    public MixedSlabBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(SOLID, true).setValue(LIGHT, 0));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SOLID, LIGHT);
    }

    @Override
    public void initializeClient(Consumer<IClientBlockExtensions> consumer) {
        consumer.accept(new MixedSlabClientExtensions());
    }

    public static BlockState stateFor(@Nullable BlockState bottom, @Nullable BlockState top) {
        BlockState normalisedBottom = normalizeHalf(bottom, SlabType.BOTTOM);
        BlockState normalisedTop = normalizeHalf(top, SlabType.TOP);
        boolean solid = normalisedBottom.canOcclude() && normalisedTop.canOcclude();
        int light = Math.min(15, Math.max(normalisedBottom.getLightEmission(), normalisedTop.getLightEmission()));
        return BLOCK.get().defaultBlockState().setValue(SOLID, solid).setValue(LIGHT, light);
    }

    public static boolean place(Level level, BlockPos pos, @Nullable BlockState bottom, @Nullable BlockState top) {
        BlockState normalisedBottom = normalizeHalf(bottom, SlabType.BOTTOM);
        BlockState normalisedTop = normalizeHalf(top, SlabType.TOP);
        BlockState mixedState = stateFor(normalisedBottom, normalisedTop);
        boolean placed = level.setBlock(pos, mixedState, Block.UPDATE_ALL_IMMEDIATE);
        if (!placed) {
            return false;
        }
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof MixedSlabBlockEntity mixedBlockEntity) {
            mixedBlockEntity.setStates(normalisedBottom, normalisedTop);
            mixedBlockEntity.setChanged();
            return true;
        }
        MixedSlabBlockEntity mixedBlockEntity = new MixedSlabBlockEntity(pos, mixedState);
        mixedBlockEntity.setStates(normalisedBottom, normalisedTop);
        level.setBlockEntity(mixedBlockEntity);
        return true;
    }

    public static BlockState normalizeHalf(@Nullable BlockState state, SlabType type) {
        if (state == null || !(state.getBlock() instanceof SlabBlock)) {
            return fallbackHalf(type);
        }
        if (!state.hasProperty(SlabBlock.TYPE) || !state.hasProperty(SlabBlock.WATERLOGGED)) {
            return fallbackHalf(type);
        }
        return state.setValue(SlabBlock.TYPE, type).setValue(SlabBlock.WATERLOGGED, false);
    }

    public static BlockState fallbackHalf(SlabType type) {
        return Blocks.STONE_SLAB.defaultBlockState()
                .setValue(SlabBlock.TYPE, type)
                .setValue(SlabBlock.WATERLOGGED, false);
    }

    public static BlockState getHalfState(BlockGetter level, BlockPos pos, boolean top) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof MixedSlabBlockEntity mixedBlockEntity) {
            return top ? mixedBlockEntity.getTop() : mixedBlockEntity.getBottom();
        }
        return fallbackHalf(top ? SlabType.TOP : SlabType.BOTTOM);
    }

    public static BlockState getTargetedHalf(BlockGetter level, BlockPos pos, @Nullable Entity entity) {
        return getHalfState(level, pos, targetsTop(pos, entity));
    }

    public static MixedSlabModelData getHalfStates(@Nullable BlockGetter level, @Nullable BlockPos pos) {
        if (level != null && pos != null) {
            try {
                var modelDataManager = level.getModelDataManager();
                if (modelDataManager != null) {
                    ModelData modelData = modelDataManager.getAt(pos);
                    if (modelData != null) {
                        MixedSlabModelData data = modelData.get(MixedSlabBlockEntity.MODEL_DATA);
                        if (data != null) {
                            return new MixedSlabModelData(
                                    normalizeHalf(data.bottom(), SlabType.BOTTOM),
                                    normalizeHalf(data.top(), SlabType.TOP));
                        }
                    }
                }
            } catch (RuntimeException ignored) {
                // Model data is not reachable from this block getter: try the block entity below.
            }
            try {
                BlockEntity blockEntity = level.getBlockEntity(pos);
                if (blockEntity instanceof MixedSlabBlockEntity mixedBlockEntity) {
                    return new MixedSlabModelData(mixedBlockEntity.getBottom(), mixedBlockEntity.getTop());
                }
            } catch (RuntimeException ignored) {
                // Level or render region not available: use the fallback halves below.
            }
        }
        return new MixedSlabModelData(fallbackHalf(SlabType.BOTTOM), fallbackHalf(SlabType.TOP));
    }

    /**
     * Pure ray test against the full unit cube at {@code pos}. Does not read the world so it can be used after the
     * block state has already been replaced.
     */
    public static boolean targetsTop(BlockPos pos, @Nullable Entity entity) {
        if (entity == null) {
            return true;
        }
        Vec3 eye = entity.getEyePosition();
        Vec3 end = eye.add(entity.getLookAngle().scale(32.0));
        BlockHitResult hit = AABB.clip(Collections.singletonList(new AABB(BlockPos.ZERO)), eye, end, pos);
        if (hit == null) {
            return true;
        }
        if (hit.getLocation().y > pos.getY() + 0.5) {
            return true;
        }
        Direction direction = hit.getDirection();
        if (direction == Direction.UP) {
            return true;
        }
        if (direction == Direction.DOWN) {
            return false;
        }
        return false;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MixedSlabBlockEntity(pos, state);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.block();
    }

    @Override
    protected VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
        return state.getValue(SOLID) ? Shapes.block() : Shapes.empty();
    }

    @Override
    protected boolean useShapeForLightOcclusion(BlockState state) {
        return state.getValue(SOLID);
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return !state.getValue(SOLID);
    }

    @Override
    protected int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) {
        return state.getValue(SOLID) ? 15 : 0;
    }

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        if (player == null) {
            return super.getDestroyProgress(state, player, level, pos);
        }
        BlockState half = getTargetedHalf(level, pos, player);
        return half.getDestroyProgress(player, level, pos);
    }

    @Override
    public boolean canHarvestBlock(BlockState state, BlockGetter level, BlockPos pos, Player player) {
        BlockState half = getTargetedHalf(level, pos, player);
        return half.canHarvestBlock(level, pos, player);
    }

    @Override
    public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, @Nullable Player player, boolean willHarvest, FluidState fluid) {
        this.playerWillDestroy(level, pos, state, player);
        boolean top = targetsTop(pos, player);
        BlockState remaining = getHalfState(level, pos, !top);
        int flags = level.isClientSide() ? Block.UPDATE_ALL_IMMEDIATE : Block.UPDATE_ALL;
        return level.setBlock(pos, remaining, flags);
    }

    @Override
    public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity,
            ItemStack destroyedWith) {
        if (level.isClientSide()) {
            return;
        }
        boolean top = targetsTop(pos, player);
        BlockState half;
        if (blockEntity instanceof MixedSlabBlockEntity mixedBlockEntity) {
            half = top ? mixedBlockEntity.getTop() : mixedBlockEntity.getBottom();
        } else {
            half = getHalfState(level, pos, top);
        }
        player.awardStat(Stats.BLOCK_MINED.get(half.getBlock()));
        player.causeFoodExhaustion(0.005F);
        Block.dropResources(half, level, pos, null, player, destroyedWith);
    }

    @Override
    protected void spawnDestroyParticles(Level level, Player player, BlockPos pos, BlockState state) {
        BlockState half = getTargetedHalf(level, pos, player);
        level.levelEvent(player, 2001, pos, Block.getId(half));
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        BlockEntity blockEntity = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (blockEntity instanceof MixedSlabBlockEntity mixedBlockEntity) {
            List<ItemStack> drops = new ArrayList<>();
            drops.addAll(mixedBlockEntity.getBottom().getDrops(params));
            drops.addAll(mixedBlockEntity.getTop().getDrops(params));
            return drops;
        }
        return Collections.emptyList();
    }

    @Override
    public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, @Nullable Player player) {
        boolean top = targetsTop(pos, player);
        BlockState half = getHalfState(level, pos, top);
        if (player != null) {
            return half.getCloneItemStack(target, level, pos, player);
        }
        return half.getBlock().getCloneItemStack(level, pos, half);
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        BlockState half = getHalfState(level, pos, true);
        return half.getBlock().getCloneItemStack(level, pos, half);
    }

    @Override
    public SoundType getSoundType(BlockState state, LevelReader level, BlockPos pos, @Nullable Entity entity) {
        boolean top;
        if (entity instanceof Player player) {
            top = targetsTop(pos, player);
        } else if (entity != null) {
            top = entity.getY() >= pos.getY() + 0.5;
        } else {
            top = true;
        }
        BlockState half = getHalfState(level, pos, top);
        return half.getSoundType(level, pos, entity);
    }

    @Override
    public float getFriction(BlockState state, LevelReader level, BlockPos pos, @Nullable Entity entity) {
        BlockState half = getHalfState(level, pos, true);
        return half.getFriction(level, pos, entity);
    }

    @Override
    public float getExplosionResistance(BlockState state, BlockGetter level, BlockPos pos, Explosion explosion) {
        BlockState bottom = getHalfState(level, pos, false);
        BlockState top = getHalfState(level, pos, true);
        return Math.max(bottom.getExplosionResistance(level, pos, explosion), top.getExplosionResistance(level, pos, explosion));
    }

    @Override
    public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        BlockState bottom = getHalfState(level, pos, false);
        BlockState top = getHalfState(level, pos, true);
        return Math.max(bottom.getFlammability(level, pos, direction), top.getFlammability(level, pos, direction));
    }

    @Override
    public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        BlockState bottom = getHalfState(level, pos, false);
        BlockState top = getHalfState(level, pos, true);
        return Math.max(bottom.getFireSpreadSpeed(level, pos, direction), top.getFireSpreadSpeed(level, pos, direction));
    }

    @Override
    public MapColor getMapColor(BlockState state, BlockGetter level, BlockPos pos, MapColor defaultColor) {
        BlockState half = getHalfState(level, pos, true);
        return half.getMapColor(level, pos);
    }
}
