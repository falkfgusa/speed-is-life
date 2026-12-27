package com.speedislife.mixin;

import com.speedislife.time.WorldTime;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Замедление частиц. */
@Mixin(ParticleEngine.class)
public abstract class ParticleEngineMixin {
    @Inject(method = "tickParticle", at = @At("HEAD"), cancellable = true)
    private void sil$particle(Particle particle, CallbackInfo ci) {
        if (!WorldTime.CLIENT.skipWorld()) return;
        ParticleAccessor p = (ParticleAccessor) particle;
        p.sil$setXo(p.sil$x()); // фиксируем, чтобы частица не дрожала
        p.sil$setYo(p.sil$y());
        p.sil$setZo(p.sil$z());
        ci.cancel();
    }
}
