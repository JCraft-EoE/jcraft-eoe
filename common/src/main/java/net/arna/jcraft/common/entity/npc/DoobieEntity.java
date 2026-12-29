package net.arna.jcraft.common.entity.npc;

import net.arna.jcraft.api.registry.JEntityTypeRegistry;
import net.arna.jcraft.api.registry.JSpecTypeRegistry;
import net.arna.jcraft.common.entity.spec.VampireSpecUser;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;

public class DoobieEntity extends VampireSpecUser implements Enemy {

    public DoobieEntity(final Level level) {
        super(JEntityTypeRegistry.DOOBIE.get(), level);
        setSpecType(JSpecTypeRegistry.BRAWLER.get());
    }

    public static AttributeSupplier.Builder createDoobieAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 300.0).add(Attributes.MOVEMENT_SPEED, 0.25);
    }

    @Override
    public boolean hurt(final DamageSource source, final float amount) {
        if (source.is(DamageTypes.FALLING_ANVIL)) {
            return super.hurt(source, amount * 2f);
        }
        return super.hurt(source, amount);
    }

}
