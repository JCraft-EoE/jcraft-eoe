package net.arna.jcraft.client.renderer.entity.npc;

import lombok.NonNull;
import net.arna.jcraft.JCraft;
import net.arna.jcraft.client.renderer.entity.AbstractEntityRenderer;
import net.arna.jcraft.common.entity.npc.PbDioEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

/**
 * The {@link AbstractEntityRenderer} for {@link PbDioEntity}
 */
@Environment(EnvType.CLIENT)
public class PbDioRenderer extends SpecUserRenderer<PbDioEntity> {

    public static final String ID = "pb_dio";

    public PbDioRenderer(final @NonNull EntityRendererProvider.Context context) {
        super(context, JCraft.id("geo/pb_dio.geo.json"), JCraft.id(TEXTURE_STR_TEMPLATE.formatted(ID)));
    }

}
