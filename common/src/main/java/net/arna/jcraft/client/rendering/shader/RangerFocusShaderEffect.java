package net.arna.jcraft.client.rendering.shader;

import com.mojang.blaze3d.vertex.PoseStack;
import net.arna.jcraft.JCraft;
import net.arna.jcraft.client.rendering.api.PostEffect;
import net.arna.jcraft.client.rendering.api.callbacks.PostWorldRenderCallback;
import net.arna.jcraft.client.rendering.shader.api.ShaderEffect;
import net.arna.jcraft.common.spec.RangerSpec;
import net.arna.jcraft.common.util.JUtils;
import net.arna.jcraft.platform.JComponentPlatformUtils;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

public class RangerFocusShaderEffect extends ShaderEffect implements PostWorldRenderCallback {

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

        PostWorldRenderCallback.EVENT.register(this);
    }

    @Override
    public void onWorldRendered(final PoseStack matrices, final Camera camera, final float tickDelta, final long nanoTime) {
        EFFECT.getUniform("Fade").set(fade);
        if (fade > 0f)
            EFFECT.render(tickDelta);
    }

    @Override
    public void update(final float tickProgress) {
        final Minecraft instance = Minecraft.getInstance();
        final boolean focusing = instance.player != null &&
                JUtils.getSpec(instance.player) instanceof RangerSpec &&
                JComponentPlatformUtils.getGunslinger(instance.player).isFocusActive();
        fade = Mth.clamp(fade + (focusing ? FADE_PER_TICK : -FADE_PER_TICK), 0f, 1f);
    }
}
