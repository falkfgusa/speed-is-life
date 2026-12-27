package com.speedislife.mixin;

import com.speedislife.time.WorldTime;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Плавная отрисовка замедленных сущностей. */
@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
    @ModifyVariable(method = "renderEntity", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float sil$smooth(float partialTick, Entity entity) {
        return WorldTime.CLIENT.isImmune(entity) ? partialTick : WorldTime.CLIENT.smooth(partialTick);
    }
}
