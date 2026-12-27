package com.speedislife.mixin;

import com.speedislife.time.WorldTime;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Движение игроков считается на клиенте, поэтому замедляем и здесь. */
@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin {
    @Inject(method = "tickNonPassenger", at = @At("HEAD"), cancellable = true)
    private void sil$entity(Entity entity, CallbackInfo ci) {
        if (WorldTime.CLIENT.shouldSkip(entity)) ci.cancel();
    }
}
