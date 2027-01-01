package net.arna.jcraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.arna.jcraft.common.util.IJSplatterManagerHolder;
import net.arna.jcraft.platform.JComponentPlatformUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BooleanSupplier;

@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin implements IJSplatterManagerHolder {

    @Unique
    private static final MutableComponent DAY_SKIP_MESSAGE = Component.translatable("sleep.jcraft.skipping_day");

    // Serverside timestop handling
    @WrapMethod(method = "tickNonPassenger")
    private void jcraft$timestopTick(final Entity entity, final Operation<Void> original) {
        if (JComponentPlatformUtils.getTimeStopData(entity).isEmpty() || !JComponentPlatformUtils.getTimeStopData(entity).get().tick()) {
            original.call(entity);
        }
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void jcraft$tickSplatters(final BooleanSupplier hasTimeLeft, final CallbackInfo ci) {
        jcraft$getSplatterManager().tick();
    }

    @ModifyExpressionValue(method = "announceSleepStatus", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/chat/Component;translatable(Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;", ordinal = 0))
    private MutableComponent jcraft$sleepDuringDayAnnouncement(final MutableComponent original) {
        final ServerLevel level = (ServerLevel)(Object)this;
        if (level.isDay()) {
            return DAY_SKIP_MESSAGE;
        }
        return original;
    }

}
