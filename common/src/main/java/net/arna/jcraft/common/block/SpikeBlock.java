package net.arna.jcraft.common.block;

import lombok.NonNull;
import net.arna.jcraft.api.registry.JTagRegistry;
import net.arna.jcraft.common.entity.damage.JDamageSources;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class SpikeBlock extends Block implements SimpleWaterloggedBlock {
    
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final DirectionProperty FACING = BlockStateProperties.FACING;
    
    protected final VoxelShape northAabb;
    protected final VoxelShape southAabb;
    protected final VoxelShape eastAabb;
    protected final VoxelShape westAabb;
    protected final VoxelShape upAabb;
    protected final VoxelShape downAabb;

    public SpikeBlock(final Properties properties) {
        super(properties.noCollission().noOcclusion().forceSolidOn().pushReaction(PushReaction.DESTROY));
        this.registerDefaultState(this.defaultBlockState().setValue(WATERLOGGED, Boolean.FALSE).setValue(FACING, Direction.UP));
        this.upAabb = Block.box(3, 0.0, 3, 16 - 3, 7, 16 - 3);
        this.downAabb = Block.box(3, 16 - 7, 3, 16 - 3, 16.0, 16 - 3);
        this.northAabb = Block.box(3, 3, 16 - 7, 16 - 3, 16 - 3, 16.0);
        this.southAabb = Block.box(3, 3, 0.0, 16 - 3, 16 - 3, 7);
        this.eastAabb = Block.box(0.0, 3, 3, 7, 16 - 3, 16 - 3);
        this.westAabb = Block.box(16 - 7, 3, 3, 16.0, 16 - 3, 16 - 3);
    }

    @Override
    public @NonNull VoxelShape getShape(final @NonNull BlockState state, final @NonNull BlockGetter level, final @NonNull BlockPos pos, final @NonNull CollisionContext context) {
        final Direction direction = state.getValue(FACING);
        return switch (direction) {
            case NORTH -> this.northAabb;
            case SOUTH -> this.southAabb;
            case EAST -> this.eastAabb;
            case WEST -> this.westAabb;
            case DOWN -> this.downAabb;
            default -> this.upAabb;
        };
    }

    @Override
    public boolean canSurvive(final @NonNull BlockState state, final @NonNull LevelReader level, final @NonNull BlockPos pos) {
        final Direction direction = state.getValue(FACING);
        final BlockPos blockPos = pos.relative(direction.getOpposite());
        return level.getBlockState(blockPos).isFaceSturdy(level, blockPos, direction);
    }

    @Override
    public @NonNull BlockState updateShape(final @NonNull BlockState state, final @NonNull Direction direction, final @NonNull BlockState neighborState, @NonNull LevelAccessor level, final @NonNull BlockPos pos, final @NonNull BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return direction == (state.getValue(FACING)).getOpposite() && !state.canSurvive(level, pos)
                ? Blocks.AIR.defaultBlockState()
                : super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(final @NonNull BlockPlaceContext context) {
        LevelAccessor levelAccessor = context.getLevel();
        BlockPos blockPos = context.getClickedPos();
        return this.defaultBlockState()
                .setValue(WATERLOGGED, levelAccessor.getFluidState(blockPos).getType() == Fluids.WATER)
                .setValue(FACING, context.getClickedFace());
    }

    @Override
    public @NonNull BlockState rotate(final @NonNull BlockState state, final @NonNull Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public @NonNull BlockState mirror(final @NonNull BlockState state, final @NonNull Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public @NonNull FluidState getFluidState(final @NonNull BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected void createBlockStateDefinition(final @NonNull StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WATERLOGGED, FACING);
    }

    @Override
    public void entityInside(final @NonNull BlockState state, final @NonNull Level level, final @NonNull BlockPos pos, final @NonNull Entity entity) {
        super.entityInside(state, level, pos, entity);
        if (entity instanceof final LivingEntity living && !living.getType().is(JTagRegistry.IMMUNE_TO_SPIKES)) {
            entity.makeStuckInBlock(state, new Vec3(0.8F, 0.75, 0.8F));
            if (!level.isClientSide()) {
                entity.hurt(JDamageSources.spikes(level), 2f);
            }
        }
    }

}
