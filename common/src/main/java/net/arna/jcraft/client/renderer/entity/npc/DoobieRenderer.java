package net.arna.jcraft.client.renderer.entity.npc;

import lombok.NonNull;
import net.arna.jcraft.JCraft;
import net.arna.jcraft.client.renderer.entity.AbstractEntityRenderer;
import net.arna.jcraft.common.entity.npc.DoobieEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

/**
 * The {@link AbstractEntityRenderer} for {@link DoobieEntity}
 */
@Environment(EnvType.CLIENT)
public class DoobieRenderer extends SpecUserRenderer<DoobieEntity> {

    public static final String ID = "doobie";

    public DoobieRenderer(final @NonNull EntityRendererProvider.Context context) {
        super(context, JCraft.id("geo/doobie.geo.json"), JCraft.id(TEXTURE_STR_TEMPLATE.formatted(ID)));
    }

}
