package com.speedislife.mixin;

import com.speedislife.time.TimeScale;
import com.speedislife.time.WorldTime;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Замедляет сущности, время суток, запланированные и случайные тики, погоду. */
@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {
    private TimeScale sil$clock() {
        return WorldTime.server(((ServerLevel) (Object) this).dimension());
    }

    @Inject(method = "tickNonPassenger", at = @At("HEAD"), cancellable = true)
    private void sil$entity(Entity entity, CallbackInfo ci) {
        // Серверную часть игроков обрабатывает ServerPlayerMixin
        if (entity instanceof ServerPlayer || !sil$clock().shouldSkip(entity)) return;
        // Неуязвимость после удара идёт в реальном времени, иначе бить можно было бы редко
        if (entity.invulnerableTime > 0) entity.invulnerableTime--;
        ci.cancel();
    }

    @Inject(method = "tickTime", at = @At("HEAD"), cancellable = true)
    private void sil$time(CallbackInfo ci) {
        if (sil$clock().skipWorld()) ci.cancel();
    }

    @Inject(method = "advanceWeatherCycle", at = @At("HEAD"), cancellable = true)
    private void sil$weather(CallbackInfo ci) {
        if (sil$clock().skipWorld()) ci.cancel();
    }

    @Inject(method = "tickChunk", at = @At("HEAD"), cancellable = true)
    private void sil$randomTicks(LevelChunk chunk, int speed, CallbackInfo ci) {
        if (sil$clock().skipWorld()) ci.cancel();
    }
}
