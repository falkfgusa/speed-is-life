package com.speedislife.mixin;

import net.minecraft.client.particle.Particle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Particle.class)
public interface ParticleAccessor {
    @Accessor("x") double sil$x();
    @Accessor("y") double sil$y();
    @Accessor("z") double sil$z();
    @Accessor("xo") void sil$setXo(double v);
    @Accessor("yo") void sil$setYo(double v);
    @Accessor("zo") void sil$setZo(double v);
}
