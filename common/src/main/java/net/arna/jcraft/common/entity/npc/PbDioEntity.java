package net.arna.jcraft.common.entity.npc;

import net.arna.jcraft.api.registry.JEntityTypeRegistry;
import net.arna.jcraft.common.entity.spec.VampireSpecUser;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class PbDioEntity extends VampireSpecUser implements Enemy {

    public static final int MINING_FATIGUE_INTERVAL = 1200; // in ticks
    public static final int MINING_FATIGUE_DURATION = 6000;
    public static final double MINING_FATIGUE_RADIUS = 50.0;

    private final ServerBossEvent bossEvent = new ServerBossEvent(getDisplayName(), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS);

    public PbDioEntity(final Level level) {
        super(JEntityTypeRegistry.PB_DIO.get(), level);
        bossEvent.setVisible(true);
    }

    public static AttributeSupplier.Builder createPbDioAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 300.0).add(Attributes.MOVEMENT_SPEED, 0.25);
    }

    @Override
    public boolean isInvulnerableTo(final DamageSource source) {
        return super.isInvulnerableTo(source) || source.is(DamageTypes.FALLING_STALACTITE);
    }

    @Override
    public boolean hurt(final DamageSource source, final float amount) {
        if (source.is(DamageTypes.FALL)) {
            return super.hurt(source, amount / 2f);
        }
        return super.hurt(source, amount);
    }

    @Override
    public void customServerAiStep() {
        bossEvent.setProgress(getHealth() / getMaxHealth());
        if ((this.tickCount + this.getId()) % MINING_FATIGUE_INTERVAL == 0) {
            MobEffectInstance mobEffectInstance = new MobEffectInstance(MobEffects.DIG_SLOWDOWN, MINING_FATIGUE_DURATION, 2, false, false);
            MobEffectUtil.addEffectToPlayersAround((ServerLevel)level(), this, position(), MINING_FATIGUE_RADIUS, mobEffectInstance, MINING_FATIGUE_INTERVAL);
        }
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        if (hasCustomName()) {
            bossEvent.setName(getDisplayName());
        }
    }

    @Override
    public void setCustomName(@Nullable Component name) {
        super.setCustomName(name);
        bossEvent.setName(getDisplayName());
    }

    @Override
    public void startSeenByPlayer(@NotNull ServerPlayer player) {
        bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(@NotNull ServerPlayer player) {
        bossEvent.removePlayer(player);
    }

}
