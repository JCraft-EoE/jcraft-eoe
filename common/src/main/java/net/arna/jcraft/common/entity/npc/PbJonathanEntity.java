package net.arna.jcraft.common.entity.npc;

import net.arna.jcraft.api.registry.JEntityTypeRegistry;
import net.arna.jcraft.common.entity.spec.HamonSpecUser;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

public class PbJonathanEntity extends HamonSpecUser {

    public PbJonathanEntity(final Level level) {
        super(JEntityTypeRegistry.PB_JONATHAN.get(), level);
    }

    public static AttributeSupplier.Builder createPbJonathanAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 250.0).add(Attributes.MOVEMENT_SPEED, 0.25);
    }

}
