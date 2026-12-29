package net.arna.jcraft.client.renderer.entity.npc;

import lombok.NonNull;
import net.arna.jcraft.JCraft;
import net.arna.jcraft.client.renderer.entity.AbstractEntityRenderer;
import net.arna.jcraft.common.entity.npc.ZeppeliEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

/**
 * The {@link AbstractEntityRenderer} for {@link ZeppeliEntity}
 */
@Environment(EnvType.CLIENT)
public class ZeppeliRenderer extends SpecUserRenderer<ZeppeliEntity> {

    public static final String ID = "zeppeli";

    public ZeppeliRenderer(final @NonNull EntityRendererProvider.Context context) {
        super(context, JCraft.id("geo/zeppeli.geo.json"), JCraft.id(TEXTURE_STR_TEMPLATE.formatted(ID)));
    }

}
