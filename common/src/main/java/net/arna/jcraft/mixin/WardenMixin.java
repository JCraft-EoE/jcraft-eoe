package net.arna.jcraft.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.arna.jcraft.common.util.JUtils;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.warden.Warden;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Warden.class)
public abstract class WardenMixin {

    @WrapMethod(method = "canTargetEntity")
    public boolean jcraft$dontAttackOwnStand(final Entity entity, final Operation<Boolean> original) {
        final Warden warden = (Warden)(Object)this;
        if (entity != null && JUtils.getStand(warden) == entity) {
            return false;
        }
        return original.call(entity);
    }

}
