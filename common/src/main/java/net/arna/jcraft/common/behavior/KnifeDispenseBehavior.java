package net.arna.jcraft.common.behavior;

import lombok.NonNull;
import net.arna.jcraft.common.entity.projectile.KnifeProjectile;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.AbstractProjectileDispenseBehavior;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class KnifeDispenseBehavior extends AbstractProjectileDispenseBehavior {
    @Override
    protected @NonNull Projectile getProjectile(final @NonNull Level level, final @NonNull Position position, final @NonNull ItemStack stack) {
        final KnifeProjectile knife = new KnifeProjectile(level);
        knife.pickup = AbstractArrow.Pickup.ALLOWED;
        knife.setPos(position.x(), position.y(), position.z());
        return knife;
    }
}
