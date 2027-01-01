package net.arna.jcraft.mixin_logic;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import lombok.NonNull;
import net.arna.jcraft.api.registry.JStatusRegistry;
import net.arna.jcraft.api.registry.JTagRegistry;
import net.arna.jcraft.common.effects.AbstractFluidWalkingEffect;
import net.arna.jcraft.common.entity.stand.KingCrimsonEntity;
import net.arna.jcraft.common.gravity.api.GravityChangerAPI;
import net.arna.jcraft.common.gravity.util.RotationUtil;
import net.arna.jcraft.common.util.JUtils;
import net.arna.jcraft.platform.JComponentPlatformUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;

public class LivingEntityMixinLogic {

    public static double redirect_travel_getY_0(final LivingEntity livingEntity, final Operation<Double> original) {
        Direction gravityDirection = GravityChangerAPI.getGravityDirection(livingEntity);
        if (gravityDirection == Direction.DOWN) {
            return original.call(livingEntity);
        }

        return RotationUtil.vecWorldToPlayer(livingEntity.position(), gravityDirection).y;
    }

    public static Vec3 modify_travel_Vec3d_2(Entity entity, Vec3 vec3d) {
        Direction gravityDirection = GravityChangerAPI.getGravityDirection(entity);
        if (gravityDirection == Direction.DOWN) {
            return vec3d;
        }

        return RotationUtil.vecWorldToPlayer(vec3d, gravityDirection);
    }

    public static BlockPos modify_playBlockFallSound_getBlockState_0(Entity entity, BlockPos blockPos, Vec3 thisVec3d) {
        Direction gravityDirection = GravityChangerAPI.getGravityDirection(entity);
        if (gravityDirection == Direction.DOWN) {
            return blockPos;
        }

        return BlockPos.containing(thisVec3d.add(RotationUtil.vecPlayerToWorld(0, -0.20000000298023224D, 0, gravityDirection)));
    }

    public static Vec3 redirect_canSee_new_0(Entity entity, double x, double y, double z, Vec3 eyePos, Operation<Vec3> original) {
        Direction gravityDirection = GravityChangerAPI.getGravityDirection(entity);
        if (gravityDirection == Direction.DOWN) {
            return original.call(x, y, z);
        }

        return eyePos;
    }

    public static boolean canWalkOnLiquid(final @NonNull Level level, final @NonNull LivingEntity living) {
        final BlockPos below = living.blockPosition().below();
        final BlockPos[] toCheck = new BlockPos[] {
                below//, below.east(), below.east().south(), below.south(), below.west().south(), below.west(), below.west().north(), below.north(), below.east().north()
        };
        if (!level.getFluidState(living.blockPosition().above()).isEmpty()) {
            return false;
        }
        for (BlockPos pos : toCheck) {
            final FluidState state = level.getFluidState(living.blockPosition().below());
            AbstractFluidWalkingEffect[] walkingEffects = new AbstractFluidWalkingEffect[]{
                    JStatusRegistry.WATER_WALKING.get()
            };
            for (AbstractFluidWalkingEffect walkingEffect : walkingEffects) {
                if (living.hasEffect(walkingEffect) && !state.isEmpty() && walkingEffect.supports(state.getType())) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Checks if the attacker can target the other entity for attacks
     * @return <code>true</code> if the potential target can be attacked by the attacker
     */
    public static boolean checkPotentialTarget(Entity potentialTarget, LivingEntity attacker) {
        if (
                ((attacker.hasEffect(JStatusRegistry.DAZED.get()) && !JUtils.isBlocking(attacker))
                        || attacker.hasEffect(JStatusRegistry.KNOCKDOWN.get()))
                        && (!attacker.getType().is(JTagRegistry.CANNOT_BE_STUNNED))
        ) {
            return false;
        }
        if (potentialTarget.getFirstPassenger() instanceof KingCrimsonEntity kingCrimson && kingCrimson.getTETime() > 0) {
            return false;
        }
        if (JComponentPlatformUtils.getMiscData(attacker).getMaster() == potentialTarget) {
            return false;
        }
        return true;
    }

}
