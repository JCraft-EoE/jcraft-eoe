package net.arna.jcraft.platform.forge;

import lombok.NonNull;
import net.arna.jcraft.api.JRegistries;
import net.arna.jcraft.api.stand.StandType;
import net.arna.jcraft.common.menu.DiscCaseMenu;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryManager;

public class JPlatformUtilsImpl {

    public static void callDiscCaseMenu(final ServerPlayer player) {
        player.openMenu(new MenuProvider() {
            @Override
            public Component getDisplayName() {
                return Component.translatable("jcraft.gui.disc_case");
            }

            @Override
            public AbstractContainerMenu createMenu(final int i, final @NonNull Inventory inventory, final @NonNull Player player) {
                return new DiscCaseMenu(i, player);
            }
        });
        }

        public static boolean isStandIn(final StandType type, final TagKey<StandType> tag, final @NonNull RegistryAccess registryAccess) {
            if (type == null || tag == null) {
                return false;
            }
            IForgeRegistry<StandType> forgeRegistry = RegistryManager.ACTIVE.getRegistry(JRegistries.STAND_TYPE_REGISTRY_KEY);
            if (forgeRegistry == null) {
                return false;
            }
            final var delegate = forgeRegistry.getDelegate(type);
            return delegate.isPresent() && delegate.get().is(tag);
        }

}
