package net.arna.jcraft.common.attack.moves.madeinheaven;

import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lombok.NonNull;
import net.arna.jcraft.api.attack.MoveType;
import net.arna.jcraft.api.attack.enums.MobilityType;
import net.arna.jcraft.api.attack.moves.AbstractMove;
import net.arna.jcraft.api.stand.StandEntity;
import net.arna.jcraft.common.entity.stand.MadeInHeavenEntity;
import net.arna.jcraft.common.util.JUtils;
import net.arna.jcraft.api.registry.JParticleTypeRegistry;
import net.arna.jcraft.api.registry.JStatusRegistry;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

import java.lang.ref.WeakReference;
import java.util.Set;

public final class CircleAttack extends AbstractMove<CircleAttack, MadeInHeavenEntity> {
    private int circlingTime = 0;
    private float orbitProg = 0f;
    private WeakReference<LivingEntity> target = new WeakReference<>(null);

    public CircleAttack(final int cooldown, final int windup, final int duration, final float moveDistance) {
        super(cooldown, windup, duration, moveDistance);
        ranged = true;
        mobilityType = MobilityType.DASH;
    }

    @Override
    public @NonNull MoveType<CircleAttack> getMoveType() {
        return Type.INSTANCE;
    }

    @Override
    public void onInitiate(final MadeInHeavenEntity attacker) {
        super.onInitiate(attacker);

        LivingEntity user = attacker.getUserOrThrow();

        // Pick the entity the user is actually looking at within range, instead of an arbitrary one in a box.
        final double range = 6d;
        final Vec3 eye = user.getEyePosition();
        final Vec3 end = eye.add(user.getLookAngle().scale(range));
        final EntityHitResult hit = ProjectileUtil.getEntityHitResult(user, eye, end,
                user.getBoundingBox().inflate(range),
                EntitySelector.NO_CREATIVE_OR_SPECTATOR.and(e -> e != user && e != attacker && e instanceof LivingEntity),
                range * range);

        LivingEntity target = null;
        if (hit != null && hit.getEntity() instanceof LivingEntity living) {
            if (living instanceof final StandEntity<?,?> stand && !stand.isRemote()) {
                living = JUtils.getUserIfStand(living); // circle the stand's user, not the stand
            }
            if (living != user) {
                target = living;
            }
        }

        attacker.setCirclingTarget(target);
        this.target = new WeakReference<>(target);
        orbitProg = 0; // user.getYHeadRot() * Mth.DEG_TO_RAD; // start position (behind the target btw) doesn't matter
    }

    @Override
    public void onCancel(final MadeInHeavenEntity attacker) {
        endCircle(attacker);
    }

    @Override
    public void tick(MadeInHeavenEntity attacker) {
        super.tick(attacker);

        tickCircle(attacker);
    }

    @Override
    public @NonNull Set<LivingEntity> perform(final MadeInHeavenEntity attacker, final LivingEntity user) {
        circlingTime = 100;
        attacker.setAfterimage(true);
        attacker.updateRemoteInputs(0, 0, false, false);
        LivingEntity target = this.target.get();
        return target == null ? Set.of() : Set.of(target);
    }

    public void endCircle(final MadeInHeavenEntity attacker) {
        circlingTime = 0;
        target = new WeakReference<>(null);
        attacker.setCirclingTarget(null);
        if (attacker.getAccelTime() <= 0) {
            attacker.setAfterimage(false);
        }
    }

    private void tickCircle(final MadeInHeavenEntity attacker) {
        if (circlingTime <= 0 || !attacker.hasUser()) {
            return;
        }

        LivingEntity user = attacker.getUserOrThrow();

        --circlingTime;
        LivingEntity target = this.target.get();

        if (target == null || !target.isAlive() || target.isRemoved()) {
            circlingTime = 1;
        } else {
            tickOrbit(attacker, user, target);
        }

        if (circlingTime == 1 || user.hasEffect(JStatusRegistry.DAZED.get())) {
            endCircle(attacker);
        }
    }

    public void tickOrbit(final MadeInHeavenEntity attacker, LivingEntity user, Entity target) {
        orbitProg += 0.15f;

        // On client, read local input directly (user.xxa / user.zza); on server, use remote input
        double side = user.level().isClientSide ? user.xxa : attacker.getRemoteSideInput();
        double forw = user.level().isClientSide ? user.zza : attacker.getRemoteForwardInput();

        boolean toExit = attacker.getCurrentMove() != null && attacker.getCurrentMove() != this;
        Vec3 rotVec = user.getLookAngle();
        Vec3 exitVel = Vec3.ZERO;

        if (side != 0) {
            exitVel = exitVel.add(rotVec.yRot(1.5707963f).scale(side));
            toExit = true;
        }
        if (forw != 0) {
            exitVel = exitVel.add(rotVec.scale(forw));
            toExit = true;
        }

        if (toExit) {
            Vec3 newVelocity = exitVel.add(0, 0.5, 0);
            user.setDeltaMovement(newVelocity);
            if (!user.level().isClientSide) {
                JUtils.setVelocity(user, newVelocity.x, newVelocity.y, newVelocity.z);
                endCircle(attacker);
            }
            return;
        }
        Vec3 orbitPos = target.getEyePosition().add(Math.sin(orbitProg) * 7.0, 0, Math.cos(orbitProg) * 7.0);
        Vec3 diff = orbitPos.subtract(user.position());
        // prevent overshoot jitter when close to orbitPos
        double dist = diff.length();
        Vec3 towardsVel = dist > 1e-4 ? diff.scale(1.0 / dist) : Vec3.ZERO;
        double stabilization = Math.min(dist, 0.5);
        Vec3 newVelocity = user.getDeltaMovement().scale(stabilization).add(towardsVel);
        user.setDeltaMovement(newVelocity);
        user.hurtMarked = false; // prevents server from sending redundant motion packets every tick if desync is tiny
    }

    public static void createSpeedParticles(final MadeInHeavenEntity attacker, final Entity entity) {
        final RandomSource random = attacker.getRandom();
        final AABB box = entity.getBoundingBox();
        for (int i = 0; i < box.getSize(); i++) {
            entity.level().addParticle(JParticleTypeRegistry.SPEED_PARTICLE.get(),
                    random.nextDouble() * box.getXsize() + box.minX,
                    random.nextDouble() * box.getYsize() + box.minY,
                    random.nextDouble() * box.getZsize() + box.minZ,
                    0, 0, 0);
        }
    }

    @Override
    protected @NonNull CircleAttack getThis() {
        return this;
    }

    @Override
    public @NonNull CircleAttack copy() {
        return copyExtras(new CircleAttack(getCooldown(), getWindup(), getDuration(), getMoveDistance()));
    }

    public static class Type extends AbstractMove.Type<CircleAttack> {
        public static final Type INSTANCE = new Type();

        @Override
        protected @NonNull App<RecordCodecBuilder.Mu<CircleAttack>, CircleAttack> buildCodec(RecordCodecBuilder.Instance<CircleAttack> instance) {
            return baseDefault(instance, CircleAttack::new);
        }
    }
}
