package net.arna.jcraft.common.block;

import lombok.NonNull;
import net.arna.jcraft.api.registry.JBlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SpikeTrapBlock extends Block {

    public SpikeTrapBlock(final Properties properties) {
        super(properties);
    }

    @Override
    public void onPlace(final @NonNull BlockState state, final @NonNull Level level, final @NonNull BlockPos pos, final @NonNull BlockState oldState, final boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        final int signal = level.getBestNeighborSignal(pos);
        maybeChangeSpikes(level, pos, null, signal);
    }

    @Override
    public boolean isSignalSource(final @NonNull BlockState state) {
        return true;
    }

    @Override
    public void neighborChanged(final @NonNull BlockState state, final @NonNull Level level, final @NonNull BlockPos pos, final @NonNull Block neighborBlock, final @NonNull BlockPos neighborPos, final boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);
        final int signal = level.getBestNeighborSignal(pos);
        maybeChangeSpikes(level, pos, neighborPos, signal);
    }

    private static void maybeChangeSpikes(final @NotNull Level level, final @NotNull BlockPos pos, final @Nullable BlockPos neighborPos, final int signal) {
        // retract spikes
        if (signal <= 0) {
            for (final Direction direction : Direction.values()) {
                final BlockPos neighboringPos = pos.relative(direction);
                if (neighboringPos.equals(neighborPos)) {
                    continue;
                }
                final BlockState neighbor = level.getBlockState(neighboringPos);
                if (neighbor.is(JBlockRegistry.SPIKE_BLOCK.get()) && neighbor.getValue(SpikeBlock.FACING) == direction) {
                    if (neighbor.getValue(SpikeBlock.WATERLOGGED)) {
                        level.setBlock(neighboringPos, Blocks.WATER.defaultBlockState(), Block.UPDATE_ALL, 0);
                    }
                    else {
                        level.setBlock(neighboringPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL, 0);
                    }
                }
            }
        }
        // extend spikes
        else {
            for (final Direction direction : Direction.values()) {
                final BlockPos neighboringPos = pos.relative(direction);
                if (neighboringPos.equals(neighborPos)) {
                    continue;
                }
                final BlockState neighbor = level.getBlockState(neighboringPos);
                if (neighbor.isAir()) {
                    level.setBlock(neighboringPos, JBlockRegistry.SPIKE_BLOCK.get().defaultBlockState().setValue(SpikeBlock.FACING, direction), Block.UPDATE_ALL, 0);
                }
                else if (neighbor.is(Blocks.WATER) && level.getFluidState(neighboringPos).isSource()) {
                    level.setBlock(neighboringPos, JBlockRegistry.SPIKE_BLOCK.get().defaultBlockState().setValue(SpikeBlock.FACING, direction).setValue(SpikeBlock.WATERLOGGED, true), Block.UPDATE_ALL, 0);
                }
            }
        }
    }

}
