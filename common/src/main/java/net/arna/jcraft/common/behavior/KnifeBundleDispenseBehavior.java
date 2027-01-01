package net.arna.jcraft.common.behavior;

import lombok.NonNull;
import net.arna.jcraft.api.registry.JItemRegistry;
import net.arna.jcraft.common.entity.projectile.KnifeProjectile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockSource;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;

public class KnifeBundleDispenseBehavior extends DefaultDispenseItemBehavior {

    @NonNull
    @Override
    protected ItemStack execute(final @NonNull BlockSource source, final @NonNull ItemStack stack) {
        if (!stack.is(JItemRegistry.KNIFEBUNDLE.get())) {
            return super.execute(source, stack);
        }
        final ServerLevel level = source.getLevel();
        final Direction direction = source.getBlockState().getValue(DispenserBlock.FACING);
        final BlockPos spawnPos = source.getPos().relative(direction);
        for (int i = 0; i < 9; i++) {
            final KnifeProjectile knife = new KnifeProjectile(level);
            knife.setPos(spawnPos.getCenter().add(
                    level.random.triangle(-0.5, 0.5),
                    level.random.triangle(-0.5, 0.5),
                    level.random.triangle(-0.5, 0.5)
            ));
            knife.shoot(direction.getStepX(), direction.getStepY(), direction.getStepZ(), 1.1f, 5f);
            level.addFreshEntity(knife);
        }
        stack.shrink(1);
        return stack;
    }

}
