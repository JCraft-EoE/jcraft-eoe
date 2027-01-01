package net.arna.jcraft.common.attack.moves.vampire;

import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lombok.NonNull;
import net.arna.jcraft.api.attack.IAttacker;
import net.arna.jcraft.api.attack.MoveType;
import net.arna.jcraft.api.attack.moves.AbstractMove;
import net.arna.jcraft.api.registry.JTagRegistry;
import net.arna.jcraft.common.tickable.Revivables;
import net.arna.jcraft.platform.JComponentPlatformUtils;
import net.arna.jcraft.api.registry.JStatRegistry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

import java.util.Set;

public final class ReviveMove<A extends IAttacker<? extends A, ?>> extends AbstractMove<ReviveMove<A>, A> {
    public ReviveMove(final int cooldown, final int windup, final int duration, final float reviveDistance) {
        super(cooldown, windup, duration, reviveDistance);
    }

    @Override
    public @NonNull MoveType<ReviveMove<A>> getMoveType() {
        return Type.INSTANCE.cast();
    }

    @Override
    public @NonNull Set<LivingEntity> perform(final A attacker, final LivingEntity user) {
        final MinecraftServer server = user.getServer();
        if (server == null) {
            return Set.of();
        }
        final ServerLevel serverWorld = server.getLevel(user.level().dimension());
        if (serverWorld == null) {
            return Set.of();
        }

        for (Revivables.ReviveData revivable : Revivables.getAround(user.position(), getMoveDistance())) {
            EntityType<?> entityType = revivable.getType();

            // blacklist before conversion
            if (entityType.is(JTagRegistry.CANNOT_BE_REVIVED)) {
                continue;
            }
            // Convert Testificates to zombie Testificates
            if (entityType.is(EntityTypeTags.RAIDERS) || entityType.equals(EntityType.VILLAGER)) {
                entityType = EntityType.ZOMBIE_VILLAGER;
            }
            // Humans to zombies
            else if (entityType.equals(EntityType.PLAYER)) {
                entityType = EntityType.ZOMBIE;
            }
            // piglins to zombified piglins
            else if (entityType.equals(EntityType.PIGLIN) || entityType.equals(EntityType.PIGLIN_BRUTE)) {
                entityType = EntityType.ZOMBIFIED_PIGLIN;
            }
            // hoglins to zoglins
            else if (entityType.equals(EntityType.HOGLIN)) {
                entityType = EntityType.ZOGLIN;
            }
            // blacklist after conversion
            if (entityType.is(JTagRegistry.CANNOT_BE_REVIVED)) {
                continue;
            }

            Entity entity = entityType.create(serverWorld);
            if (entity instanceof final LivingEntity living) {
                living.skipDropExperience();
                // only undead can be revived
                if (living.isInvertedHealAndHarm()) {
                    entity.setPos(revivable.getPos());
                    entity.tickCount = 1;
                    if (user instanceof final ServerPlayer serverPlayer) {
                        JComponentPlatformUtils.getMiscData(living).setSlavedTo(serverPlayer.getUUID());
                        serverPlayer.awardStat(JStatRegistry.VAMPIRE_REVIVES.get());
                    }
                    serverWorld.addFreshEntity(entity);
                    Revivables.removeRevivable(revivable);
                }
            }
        }
        return Set.of();
    }

    @Override
    protected @NonNull ReviveMove<A> getThis() {
        return this;
    }

    @Override
    public @NonNull ReviveMove<A> copy() {
        return copyExtras(new ReviveMove<>(getCooldown(), getWindup(), getDuration(), getMoveDistance()));
    }

    public static class Type extends AbstractMove.Type<ReviveMove<?>> {
        public static final Type INSTANCE = new Type();

        @Override
        protected @NonNull App<RecordCodecBuilder.Mu<ReviveMove<?>>, ReviveMove<?>> buildCodec(RecordCodecBuilder.Instance<ReviveMove<?>> instance) {
            return baseDefault(instance, ReviveMove::new);
        }
    }
}
