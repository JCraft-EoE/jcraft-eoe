package net.arna.jcraft.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.arna.jcraft.api.stand.StandEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BasePressurePlateBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(BasePressurePlateBlock.class)
public class BasePressurePlateBlockMixin {

    @WrapMethod(method = "entityInside")
    public void jcraft$standsDontTriggerPressurePlates(final BlockState state, final Level level, final BlockPos pos, final Entity entity, final Operation<Void> original) {
        if (!(entity instanceof StandEntity<?,?>)) {
            original.call(state, level, pos, entity);
        }
    }

}
