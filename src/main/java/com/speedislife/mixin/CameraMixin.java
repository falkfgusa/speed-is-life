package com.speedislife.mixin;

import com.speedislife.time.WorldTime;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Без этого камера замедленного игрока дрожала бы. */
@Mixin(Camera.class)
public abstract class CameraMixin {
    @ModifyVariable(method = "setup", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float sil$smooth(float partialTick, BlockGetter level, Entity entity) {
        return WorldTime.CLIENT.isImmune(entity) ? partialTick : WorldTime.CLIENT.smooth(partialTick);
    }
}
