package net.arna.jcraft.client.rendering.shader;

import net.arna.jcraft.JCraft;
import net.arna.jcraft.api.registry.JBiomeRegistry;
import net.arna.jcraft.client.rendering.api.PostEffect;
import net.arna.jcraft.client.rendering.api.callbacks.PostShaderRenderCallback;
import net.arna.jcraft.client.rendering.shader.api.BakedProgram;
import net.arna.jcraft.client.rendering.shader.api.ShaderEffect;
import net.arna.jcraft.client.rendering.shader.texture.api.ShaderSampler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;

public class DevilsPalmShaderEffect extends ShaderEffect implements PostShaderRenderCallback {

    public static final int SAMPLE_RADIUS = 2;
    private static final PostEffect EFFECT = new PostEffect(JCraft.id("shaders/post/devils_palm.json"));

    private ShaderSampler colorSampler;
    private float currentWeight = 0.0f;

    public DevilsPalmShaderEffect() {
        super(new LinkData(
                JCraft.id("shaders/program/blit.vsh"),
                JCraft.id("shaders/program/devils_palm.fsh")
        ));

        linkData.addSampler("DiffuseSampler");

        linkData.freeze();

        PostShaderRenderCallback.EVENT.register(this);
    }

    @Override
    public void link(final BakedProgram program) {
        super.link(program);
        this.colorSampler = getSampler("DiffuseSampler");
    }

    @Override
    public void update(final float tickProgress) {
        // left empty on purpose
    }

    @Override
    public void renderEffect(final float tickDelta) {
        final Minecraft instance = Minecraft.getInstance();
        final ClientLevel level = instance.level;
        final LocalPlayer player = instance.player;
        if (level != null && player != null) {
            final BlockPos playerPos = player.blockPosition();
            final int totalSamples = (SAMPLE_RADIUS * 2 + 1) * (SAMPLE_RADIUS * 2 + 1);
            int matchingBlocks = 0;
            // scan the surroundings
            for (int x = -SAMPLE_RADIUS; x <= SAMPLE_RADIUS; x++) {
                for (int z = -SAMPLE_RADIUS; z <= SAMPLE_RADIUS; z++) {
                    final BlockPos samplePos = playerPos.offset(x, 0, z);
                    if (level.getBiome(samplePos).is(JBiomeRegistry.DEVILS_PALM)) {
                        matchingBlocks++;
                    }
                }
            }

            // calculate the target density fraction (0.0 to 1.0)
            final float targetWeight = (float) matchingBlocks / totalSamples;
            // Linear interpolation to smoothly glide currentWeight towards targetWeight
            final float lerpSpeed = 0.05f;
            currentWeight = currentWeight + (targetWeight - currentWeight) * lerpSpeed;

            // only run the shader render if our tint is actually visible
            if (currentWeight > 0.001f) {
                final float timeFraction = (level.getDayTime() % 24000L) / 24000.0f;
                EFFECT.getUniform("GameTime").set(timeFraction);
                EFFECT.getUniform("BiomeWeight").set(currentWeight);
                EFFECT.render(tickDelta);
            } else {
                currentWeight = 0.0f; // fully reset when completely outside
            }
        }
    }

}
