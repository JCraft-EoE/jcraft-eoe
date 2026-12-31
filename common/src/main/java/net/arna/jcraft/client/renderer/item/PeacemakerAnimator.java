package net.arna.jcraft.client.renderer.item;

import lombok.NonNull;
import mod.azure.azurelib.animation.controller.AzAnimationController;
import mod.azure.azurelib.animation.controller.AzAnimationControllerContainer;
import mod.azure.azurelib.animation.impl.AzItemAnimator;
import net.arna.jcraft.JCraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public class PeacemakerAnimator extends AzItemAnimator {
    private static final ResourceLocation ANIMATION = JCraft.id("animations/peacemaker.animation.json");

    private AzAnimationController<ItemStack> baseController;

    @Override
    public void registerControllers(AzAnimationControllerContainer<ItemStack> container) {
        baseController = AzAnimationController.builder(this, JCraft.BASE_CONTROLLER).build();
        container.add(baseController);
    }

    @Override
    public @NonNull ResourceLocation getAnimationLocation(ItemStack stack) {
        return ANIMATION;
    }

    public boolean isFireEffectVisible() {
        final var queuedAnim = baseController.currentAnimation();
        if (queuedAnim == null) return false;
        final var anim = queuedAnim.animation();
        if (!baseController.stateMachine().isPlaying()) return false;
        return "fire".equals(anim.name());
    }
}
