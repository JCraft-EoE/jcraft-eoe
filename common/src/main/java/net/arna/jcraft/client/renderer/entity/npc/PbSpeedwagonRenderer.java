package net.arna.jcraft.client.renderer.entity.npc;

import lombok.NonNull;
import net.arna.jcraft.JCraft;
import net.arna.jcraft.client.renderer.entity.AbstractEntityRenderer;
import net.arna.jcraft.common.entity.npc.PbSpeedwagonEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

/**
 * The {@link AbstractEntityRenderer} for {@link PbSpeedwagonEntity}
 */
@Environment(EnvType.CLIENT)
public class PbSpeedwagonRenderer extends SpecUserRenderer<PbSpeedwagonEntity> {

    public static final String ID = "pb_speedwagon";

    public PbSpeedwagonRenderer(final @NonNull EntityRendererProvider.Context context) {
        super(context, JCraft.id("geo/pb_speedwagon.geo.json"), JCraft.id(TEXTURE_STR_TEMPLATE.formatted(ID)));
    }

}
