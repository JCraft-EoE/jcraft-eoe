package net.arna.jcraft.mixin;

import net.arna.jcraft.common.util.JUtils;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Vindicator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.function.Predicate;

@Mixin(Vindicator.VindicatorJohnnyAttackGoal.class)
public abstract class VindicatorJohnnyAttackGoalMixin {

    @ModifyArg(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/goal/target/NearestAttackableTargetGoal;<init>(Lnet/minecraft/world/entity/Mob;Ljava/lang/Class;IZZLjava/util/function/Predicate;)V"), index = 5)
    private static Predicate<LivingEntity> jcraft$dontAttackOwnStand(final Mob mob, Class<LivingEntity> targetType, int randomInterval, boolean mustSee, boolean mustReach, final Predicate<LivingEntity> targetPredicate) {
        return targetPredicate == null ? null : targetPredicate.and(living -> living != JUtils.getStand(mob));
    }

}
