package net.arna.jcraft.common.behavior;

import dev.architectury.registry.registries.RegistrySupplier;
import lombok.NonNull;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockSource;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;

import java.util.function.Function;

public class CustomDispenseBehavior extends DefaultDispenseItemBehavior {

    private final RegistrySupplier<Item> item;
    private final Function<Level, ? extends Projectile> projectileFactory;

    public CustomDispenseBehavior(final RegistrySupplier<Item> item, final Function<Level, ? extends Projectile> projectileFactory) {
        this.item = item;
        this.projectileFactory = projectileFactory;
    }

    @NonNull
    @Override
    protected ItemStack execute(final @NonNull BlockSource source, final @NonNull ItemStack stack) {
        if (!stack.is(item.get())) {
            return super.execute(source, stack);
        }
        final ServerLevel level = source.getLevel();
        final Direction direction = source.getBlockState().getValue(DispenserBlock.FACING);
        final BlockPos spawnPos = source.getPos().relative(direction);
        final Projectile spawned = projectileFactory.apply(level);

        spawned.setPos(spawnPos.getCenter());
        spawned.shoot(direction.getStepX(), direction.getStepY(), direction.getStepZ(), 1f, 1f);
        level.addFreshEntity(spawned);
        stack.shrink(1);
        return stack;
    }

}
