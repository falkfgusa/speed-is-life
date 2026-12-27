package com.speedislife.mixin;

import com.speedislife.time.WorldTime;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Перезарядка атаки, эффекты, голод замедленных игроков. */
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {
    @Inject(method = "doTick", at = @At("HEAD"), cancellable = true)
    private void sil$doTick(CallbackInfo ci) {
        ServerPlayer self = (ServerPlayer) (Object) this;
        if (WorldTime.of(self.level()).shouldSkip(self)) ci.cancel();
    }
}
