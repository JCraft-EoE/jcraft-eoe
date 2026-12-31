package net.arna.jcraft.common.entity.npc;

import net.arna.jcraft.api.registry.JEntityTypeRegistry;
import net.arna.jcraft.common.entity.spec.BrawlerSpecUser;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

public class PbSpeedwagonEntity extends BrawlerSpecUser {

    public PbSpeedwagonEntity(final Level level) {
        super(JEntityTypeRegistry.PB_SPEEDWAGON.get(), level);
    }

    public static AttributeSupplier.Builder createPbSpeedwagonAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 100.0).add(Attributes.MOVEMENT_SPEED, 0.25);
    }

}
