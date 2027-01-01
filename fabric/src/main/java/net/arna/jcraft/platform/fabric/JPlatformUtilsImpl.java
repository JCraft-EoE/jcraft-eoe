package net.arna.jcraft.platform.fabric;

import lombok.NonNull;
import net.arna.jcraft.api.JRegistries;
import net.arna.jcraft.api.stand.StandType;
import net.arna.jcraft.client.rendering.api.MultiInstancePostProcessor;
import net.arna.jcraft.client.rendering.post.TimestopShaderFX;
import net.arna.jcraft.common.menu.DiscCaseMenu;
import net.arna.jcraft.fabric.client.JShaderRegistry;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

public class JPlatformUtilsImpl {

    public static MultiInstancePostProcessor<TimestopShaderFX> getZaWarudo(){
        return JShaderRegistry.ZA_WARUDO;
    }

    public static ShaderInstance getTest() {
        return JShaderRegistry.TEST.getInstance().get();
    }

    public static ShaderInstance getRred() {
        return JShaderRegistry.RREDE.getInstance().get();
    }

    public static void callDiscCaseMenu(final ServerPlayer player) {
        var factory = new ExtendedScreenHandlerFactory() {

            @Override
            public AbstractContainerMenu createMenu(final int i, final @NonNull Inventory inventory, final @NonNull Player player) {
                return new DiscCaseMenu(i, player);
            }

            @NonNull
            @Override
            public Component getDisplayName() {
                return Component.translatable("jcraft.gui.disc_case");
            }

            @Override
            public void writeScreenOpeningData(final ServerPlayer player, final FriendlyByteBuf buf) {

            }
        };
        player.openMenu(factory);
    }

    public static boolean isStandIn(final StandType type, final TagKey<StandType> tag, final @NonNull RegistryAccess registryAccess) {
        if (type == null || tag == null) {
            return false;
        }
        return registryAccess.registry(JRegistries.STAND_TYPE_REGISTRY_KEY)
                .flatMap(registry -> registry.getResourceKey(type).flatMap(registry::getHolder))
                .map(holder -> holder.is(tag))
                .orElse(false);
    }

}
