package net.arna.jcraft.client.renderer.entity.npc;

import lombok.NonNull;
import net.arna.jcraft.JCraft;
import net.arna.jcraft.client.renderer.entity.AbstractEntityRenderer;
import net.arna.jcraft.common.entity.npc.WangChenEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

/**
 * The {@link AbstractEntityRenderer} for {@link WangChenEntity}
 */
@Environment(EnvType.CLIENT)
public class WangChenRenderer extends SpecUserRenderer<WangChenEntity> {

    public static final String ID = "wang_chen";

    public WangChenRenderer(final @NonNull EntityRendererProvider.Context context) {
        super(context, JCraft.id("geo/wang_chen.geo.json"), JCraft.id(TEXTURE_STR_TEMPLATE.formatted(ID)));
    }

}
