package net.arna.jcraft.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.arna.jcraft.api.registry.JBiomeRegistry;
import net.arna.jcraft.common.entity.stand.CreamEntity;
import net.arna.jcraft.common.util.IJSplatterManagerHolder;
import net.arna.jcraft.platform.JComponentPlatformUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.CubicSampler;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BooleanSupplier;

@Environment(EnvType.CLIENT)
@Mixin(ClientLevel.class)
public abstract class ClientWorldMixin implements IJSplatterManagerHolder {

    @Unique
    private static final Vec3 DEVILS_PALM_NIGHT_SKY_COLOR = new Vec3(0.15, 0.31, 0.46);

    // Clientside timestop handling
    @WrapMethod(method = "tickNonPassenger")
    private void jcraft$timestopTick(final Entity entity, final Operation<Void> original) {
        if (JComponentPlatformUtils.getTimeStopData(entity).isEmpty() || !JComponentPlatformUtils.getTimeStopData(entity).get().tick()) {
            original.call(entity);
        }
    }

    // Cream void deafness
    @WrapMethod(method = "playSound")
    private void jcraft$playSound(final double x, final double y, final double z, final SoundEvent soundEvent, final SoundSource source, final float volume, final float pitch, final boolean distanceDelay, final long seed, final Operation<Void> original) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !(player.getFirstPassenger() instanceof CreamEntity cream) || cream.getVoidTime() <= 0) {
            original.call(x, y, z, soundEvent, source, volume, pitch, distanceDelay, seed);
        }
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void jcraft$tickSplatters(final BooleanSupplier hasTimeLeft, final CallbackInfo ci) {
        jcraft$getSplatterManager().tick();
    }

    @WrapOperation(
            method = "getSkyColor",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/util/CubicSampler;gaussianSampleVec3(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/util/CubicSampler$Vec3Fetcher;)Lnet/minecraft/world/phys/Vec3;"
            )
    )
    private Vec3 jcraft$blendDevilsPalmNightSky(
            Vec3 vec,
            CubicSampler.Vec3Fetcher fetcher,
            Operation<Vec3> originalSampler,
            Vec3 pos,
            float partialTick
    ) {
        final ClientLevel level = (ClientLevel)(Object)this;
        final float timeOfDay = level.getTimeOfDay(partialTick);
        final float cos = Mth.cos(timeOfDay * ((float) Math.PI * 2F)) * 2.0F + 0.5F;
        final float dayFactor = Mth.clamp(cos, 0.0F, 1.0F);
        final BiomeManager biomeManager = level.getBiomeManager();
        final CubicSampler.Vec3Fetcher customFetcher = (ix, jx, kx) -> {
            final Vec3 baseColor = fetcher.fetch(ix, jx, kx);
            final Holder<Biome> biome = biomeManager.getNoiseBiomeAtQuart(ix, jx, kx);
            final Vec3 nightTarget = biome.is(JBiomeRegistry.DEVILS_PALM) ? DEVILS_PALM_NIGHT_SKY_COLOR : Vec3.ZERO;
            return nightTarget.lerp(baseColor, dayFactor);
        };
        return originalSampler.call(vec, customFetcher);
    }

    @ModifyExpressionValue(method = "getSkyColor", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;clamp(FFF)F"))
    private float jcraft$dontDarkenSkiesTwice(final float original) {
        return 1f;
    }

}
