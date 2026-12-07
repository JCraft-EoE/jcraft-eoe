package net.arna.jcraft.platform;

import dev.architectury.injectables.annotations.ExpectPlatform;
import lombok.NonNull;
import net.arna.jcraft.api.stand.StandType;
import net.arna.jcraft.client.rendering.api.MultiInstancePostProcessor;
import net.arna.jcraft.client.rendering.post.TimestopShaderFX;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;

public class JPlatformUtils {

    @ExpectPlatform
    public static MultiInstancePostProcessor<TimestopShaderFX> getZaWarudo(){
        throw new AssertionError("This shouldn't happen");
    }

    @ExpectPlatform
    public static ShaderInstance getTest() {
        throw new AssertionError("This shouldn't happen");
    }

    @ExpectPlatform
    public static ShaderInstance getRred() {
        throw new AssertionError("This shouldn't happen");
    }

    @ExpectPlatform
    public static void callDiscCaseMenu(final ServerPlayer player) {
        throw new AssertionError("This shouldn't happen");
    }

    /**
     * Checks if the given stand type is in the specified tag.
     * @param type the type to check
     * @param tag the tag to check against
     * @param registryAccess not <code>null</code>, needed for lookups, can be gotten via {@link Level#registryAccess()} for example
     * @return <code>true</code> if the type is in the tag, <code>false</code> otherwise. If <code>type</code> or <code>tag</code>
     * is <code>null</code>, will return <code>false</code>.
     */
    @ExpectPlatform
    public static boolean isStandIn(final StandType type, final TagKey<StandType> tag, final @NonNull RegistryAccess registryAccess) {
        throw new AssertionError("This shouldn't happen");
    }

}
