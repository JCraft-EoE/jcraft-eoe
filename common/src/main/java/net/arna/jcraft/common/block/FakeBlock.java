package net.arna.jcraft.common.block;

import lombok.NonNull;
import net.arna.jcraft.api.registry.JBlockEntityTypeRegistry;
import net.arna.jcraft.common.block.entity.FakeBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * A fake block that can be disguised as another block and will fall if a player steps on it.
 */
public class FakeBlock extends BaseEntityBlock {

    public FakeBlock(final Properties properties) {
        super(properties.noOcclusion().noLootTable());
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(final @NonNull BlockPos pos, final @NonNull BlockState state) {
        return JBlockEntityTypeRegistry.FAKE_BLOCK.get().create(pos, state);
    }

    @NonNull
    @Override
    public InteractionResult use(final @NonNull BlockState state, final @NonNull Level level, final @NonNull BlockPos pos, final @NonNull Player player, final @NonNull InteractionHand hand, final @NonNull BlockHitResult hit) {
        final ItemStack heldItem = player.getItemInHand(hand);
        if (heldItem.getItem() instanceof final BlockItem blockItem && !level.isClientSide() &&
                level.getBlockEntity(pos) instanceof final FakeBlockEntity fakeBlock &&
                fakeBlock.getFakeState() == FakeBlockEntity.DEFAULT_FAKE_STATE)
        {
            fakeBlock.setFakeState(blockItem.getBlock().getStateForPlacement(new BlockPlaceContext(level, player, hand, heldItem, hit)));
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    /**
     * Lets the specified fake block fall at the given position.
     */
    public static void fall(final @NonNull Level level, final @NonNull BlockPos pos, final @NonNull FakeBlockEntity fakeBlock) {
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        final Entity falling = new FallingBlockEntity(level, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, fakeBlock.getFakeState());
        level.addFreshEntity(falling);
        Direction.Plane.HORIZONTAL.stream().forEach(dir -> {
                final BlockPos relPos = pos.relative(dir);
                if (level.getBlockEntity(relPos) instanceof final FakeBlockEntity fb) {
                    fall(level, relPos, fb);
                }
            }
        );
    }

    @Override
    public void neighborChanged(final @NonNull BlockState state, final @NonNull Level level, final @NonNull BlockPos pos, final @NonNull Block neighborBlock, final @NonNull BlockPos neighborPos, final boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);
        if (level.getBestNeighborSignal(pos) > 0 && level.getBlockEntity(pos) instanceof final FakeBlockEntity fakeBlock) {
            fall(level, pos, fakeBlock);
        }
    }

    @Override
    public void stepOn(final @NonNull Level level, final @NonNull BlockPos pos, final @NonNull BlockState state, final @NonNull Entity entity) {
        super.stepOn(level, pos, state, entity);
        if (entity instanceof final ServerPlayer player && !player.isCreative() && level.getBlockEntity(pos) instanceof final FakeBlockEntity fakeBlock) {
            fall(level, pos, fakeBlock);
        }
    }

    @NonNull
    @Override
    public RenderShape getRenderShape(final @NonNull BlockState state) {
        return RenderShape.INVISIBLE;
    }

}
