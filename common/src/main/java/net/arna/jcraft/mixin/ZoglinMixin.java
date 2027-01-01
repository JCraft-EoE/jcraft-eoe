package net.arna.jcraft.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.arna.jcraft.common.util.JUtils;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Zoglin;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Zoglin.class)
public abstract class ZoglinMixin {

    @WrapMethod(method = "isTargetable")
    private boolean jcraft$dontAttackOwnStand(final LivingEntity livingEntity, final Operation<Boolean> original) {
        final Zoglin zoglin = (Zoglin)(Object)this;
        if (livingEntity != null && JUtils.getStand(zoglin) == livingEntity) {
            return false;
        }
        return original.call(livingEntity);
    }

}
