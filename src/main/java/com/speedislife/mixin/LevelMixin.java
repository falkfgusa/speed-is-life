package com.speedislife.mixin;

import com.speedislife.time.WorldTime;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Печи, воронки, поршни и другие блок-сущности. */
@Mixin(Level.class)
public abstract class LevelMixin {
    @Inject(method = "tickBlockEntities", at = @At("HEAD"), cancellable = true)
    private void sil$blockEntities(CallbackInfo ci) {
        if (WorldTime.of((Level) (Object) this).skipWorld()) ci.cancel();
    }
}
