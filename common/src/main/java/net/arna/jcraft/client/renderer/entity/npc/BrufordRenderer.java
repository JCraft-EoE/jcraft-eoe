package net.arna.jcraft.client.renderer.entity.npc;

import lombok.NonNull;
import net.arna.jcraft.JCraft;
import net.arna.jcraft.client.renderer.entity.AbstractEntityRenderer;
import net.arna.jcraft.common.entity.npc.BrufordEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

/**
 * The {@link AbstractEntityRenderer} for {@link BrufordEntity}
 */
@Environment(EnvType.CLIENT)
public class BrufordRenderer extends SpecUserRenderer<BrufordEntity> {

    public static final String ID = "bruford";

    public BrufordRenderer(final @NonNull EntityRendererProvider.Context context) {
        super(context, JCraft.id("geo/bruford.geo.json"), JCraft.id(TEXTURE_STR_TEMPLATE.formatted(ID)));
    }

}
