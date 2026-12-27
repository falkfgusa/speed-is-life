package com.speedislife.mixin;

import com.speedislife.time.WorldTime;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Плавная анимация поршней, сундуков и т. п. */
@Mixin(BlockEntityRenderDispatcher.class)
public abstract class BlockEntityRenderDispatcherMixin {
    @ModifyVariable(method = "render", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float sil$smooth(float partialTick) {
        return WorldTime.CLIENT.smooth(partialTick);
    }
}
