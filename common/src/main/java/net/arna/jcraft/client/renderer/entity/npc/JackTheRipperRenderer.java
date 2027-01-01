package net.arna.jcraft.client.renderer.entity.npc;

import lombok.NonNull;
import net.arna.jcraft.JCraft;
import net.arna.jcraft.client.renderer.entity.AbstractEntityRenderer;
import net.arna.jcraft.common.entity.npc.JackTheRipperEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

/**
 * The {@link AbstractEntityRenderer} for {@link JackTheRipperEntity}
 */
@Environment(EnvType.CLIENT)
public class JackTheRipperRenderer extends SpecUserRenderer<JackTheRipperEntity> {

    public static final String ID = "jack_the_ripper";

    public JackTheRipperRenderer(final @NonNull EntityRendererProvider.Context context) {
        super(context, JCraft.id("geo/jack_the_ripper.geo.json"), JCraft.id(TEXTURE_STR_TEMPLATE.formatted(ID)));
    }

}
