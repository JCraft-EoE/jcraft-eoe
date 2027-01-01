package net.arna.jcraft.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.arna.jcraft.api.component.living.CommonSpinComponent;
import net.arna.jcraft.common.item.Peacemaker;
import net.arna.jcraft.platform.JComponentPlatformUtils;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.player.Inventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerPlayNetworkHandlerMixin {

    @Shadow
    public ServerPlayer player;

    /**
     * Swapping hands bypasses the inventory slots entirely, so guns have to be turned away here
     * as well to keep them out of the offhand.
     */
    @WrapMethod(method = "handlePlayerAction")
    private void jcraft$noGunsInOffhand(final ServerboundPlayerActionPacket packet, final Operation<Void> original) {
        if (packet.getAction() != ServerboundPlayerActionPacket.Action.SWAP_ITEM_WITH_OFFHAND || !(
                player.getMainHandItem().getItem() instanceof Peacemaker ||
                        player.getOffhandItem().getItem() instanceof Peacemaker)
        ) {
            original.call(packet);
        }
    }

    @Inject(
            method = "handlePlayerAction(Lnet/minecraft/network/protocol/game/ServerboundPlayerActionPacket;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;stopUsingItem()V")
    )
    private void jcraft$switchSpinningHand(final ServerboundPlayerActionPacket packet, final CallbackInfo ci) {
        final CommonSpinComponent spin = JComponentPlatformUtils.getSpin(player);
        final Byte oldSlot = spin.getSlot();
        if (oldSlot != null) {
            if (oldSlot == Inventory.SLOT_OFFHAND) {
                spin.setSlot((byte)player.getInventory().selected);
            }
            else {
                spin.setSlot((byte)Inventory.SLOT_OFFHAND);
            }
        }
    }

}
