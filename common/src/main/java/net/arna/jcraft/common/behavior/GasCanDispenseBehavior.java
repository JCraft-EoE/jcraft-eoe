package net.arna.jcraft.common.behavior;

import lombok.NonNull;
import net.arna.jcraft.common.entity.projectile.GasCanProjectile;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.AbstractProjectileDispenseBehavior;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class GasCanDispenseBehavior extends AbstractProjectileDispenseBehavior {
    @Override
    protected @NonNull Projectile getProjectile(final @NonNull Level level, final @NonNull Position position, final @NonNull ItemStack stack) {
        final GasCanProjectile gasCan = new GasCanProjectile(level);
        gasCan.setPos(position.x(), position.y(), position.z());
        return gasCan;
    }

    @Override
    protected float getPower() {
        return 1f;
    }

    @Override
    protected float getUncertainty() {
        return 1f;
    }
}
