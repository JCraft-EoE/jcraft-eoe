package net.arna.jcraft.client.rendering.shader;

import net.arna.jcraft.JCraft;
import net.arna.jcraft.client.rendering.api.PostEffect;
import net.arna.jcraft.client.rendering.api.callbacks.PostShaderRenderCallback;
import net.arna.jcraft.client.rendering.shader.api.ShaderEffect;
import net.arna.jcraft.common.spec.RangerSpec;
import net.arna.jcraft.common.util.JUtils;
import net.arna.jcraft.platform.JComponentPlatformUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

public class RangerFocusShaderEffect extends ShaderEffect implements PostShaderRenderCallback {

    private static final PostEffect EFFECT = new PostEffect(JCraft.id("shaders/post/ranger_focus.json"));
    private static final float FADE_PER_TICK = 0.1f;

    private float fade = 0f;

    public RangerFocusShaderEffect() {
        super(new LinkData(
                JCraft.id("shaders/program/blit.vsh"),
                JCraft.id("shaders/program/ranger_focus.fsh")
        ));

        linkData.addSampler("DiffuseSampler");

        linkData.freeze();

        PostShaderRenderCallback.EVENT.register(this);
    }

    @Override
    public void renderEffect(final float tickDelta) {
        final Minecraft instance = Minecraft.getInstance();
        final boolean focusing = instance.player != null &&
                JUtils.getSpec(instance.player) instanceof RangerSpec &&
                JComponentPlatformUtils.getGunslinger(instance.player).isFocusActive();
        fade = Mth.clamp(fade + (focusing ? FADE_PER_TICK : -FADE_PER_TICK), 0f, 1f);
        if (fade > 0f) {
            EFFECT.getUniform("Fade").set(fade);
            EFFECT.render(tickDelta);
        }
    }

    @Override
    public void update(final float tickProgress) {
        // left empty on purpose
    }

}
