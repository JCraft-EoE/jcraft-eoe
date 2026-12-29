package net.arna.jcraft.client.renderer.entity.npc;

import lombok.NonNull;
import net.arna.jcraft.JCraft;
import net.arna.jcraft.client.renderer.entity.AbstractEntityRenderer;
import net.arna.jcraft.common.entity.npc.TarkusEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

/**
 * The {@link AbstractEntityRenderer} for {@link TarkusEntity}
 */
@Environment(EnvType.CLIENT)
public class TarkusRenderer extends SpecUserRenderer<TarkusEntity> {

    public static final String ID = "tarkus";

    public TarkusRenderer(final @NonNull EntityRendererProvider.Context context) {
        super(context, JCraft.id("geo/tarkus.geo.json"), JCraft.id(TEXTURE_STR_TEMPLATE.formatted(ID)));
    }

}
