package net.arna.jcraft.common.entity.npc;

import net.arna.jcraft.api.registry.JEntityTypeRegistry;
import net.arna.jcraft.api.registry.JSpecTypeRegistry;
import net.arna.jcraft.common.entity.spec.VampireSpecUser;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

public class WangChenEntity extends VampireSpecUser {

    public WangChenEntity(final Level level) {
        super(JEntityTypeRegistry.WANG_CHEN.get(), level);
        setSpecType(JSpecTypeRegistry.BRAWLER.get());
    }

    public static AttributeSupplier.Builder createWangChenAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 150.0).add(Attributes.MOVEMENT_SPEED, 0.25);
    }

}
