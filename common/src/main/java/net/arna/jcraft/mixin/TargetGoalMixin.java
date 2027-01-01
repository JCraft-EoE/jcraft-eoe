package net.arna.jcraft.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.arna.jcraft.mixin_logic.LivingEntityMixinLogic;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(TargetGoal.class)
public abstract class TargetGoalMixin {

    @Shadow
    @Final
    protected Mob mob;

    @WrapMethod(method = "canAttack")
    protected boolean jcraft$checkPotentialTarget(final LivingEntity potentialTarget, final TargetingConditions targetPredicate, final Operation<Boolean> original) {
        if (LivingEntityMixinLogic.checkPotentialTarget(potentialTarget, mob)) {
            return original.call(potentialTarget, targetPredicate);
        }
        return false;
    }

}
