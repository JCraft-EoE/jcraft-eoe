package net.arna.jcraft.client.renderer.block;

import com.mojang.blaze3d.vertex.PoseStack;
import lombok.NonNull;
import net.arna.jcraft.common.block.entity.FakeBlockEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.level.block.state.BlockState;

@Environment(EnvType.CLIENT)
public class FakeBlockRenderer implements BlockEntityRenderer<FakeBlockEntity> {

    @Override
    public void render(final @NonNull FakeBlockEntity fakeBlock, final float partialTick, final @NonNull PoseStack poseStack, final @NonNull MultiBufferSource buffer, final int packedLight, final int packedOverlay) {
        final BlockState fakeState = fakeBlock.getFakeState();
        if (fakeState.isAir() || fakeBlock.getLevel() == null) {
            return;
        }
        final var dispatcher = Minecraft.getInstance().getBlockRenderer();
        final var model = dispatcher.getBlockModel(fakeState);
        final var renderType = ItemBlockRenderTypes.getRenderType(fakeState, false);
        final var consumer = buffer.getBuffer(renderType);
        dispatcher.getModelRenderer().tesselateBlock(
                fakeBlock.getLevel(),
                model,
                fakeState,
                fakeBlock.getBlockPos(),
                poseStack,
                consumer,
                false,
                fakeBlock.getLevel().random,
                fakeState.getSeed(fakeBlock.getBlockPos()),
                packedOverlay
        );
    }

}
