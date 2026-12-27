package com.speedislife.mixin;

import com.speedislife.time.WorldTime;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Замедленный игрок долго висит в прыжке: не кикаем его за "полёт". */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerMixin {
    @Shadow public ServerPlayer player;
    @Shadow private int aboveGroundTickCount;
    @Shadow private int aboveGroundVehicleTickCount;

    @Inject(method = "tick", at = @At("HEAD"))
    private void sil$noFlyKick(CallbackInfo ci) {
        if (WorldTime.of(player.level()).shouldSkip(player)) {
            aboveGroundTickCount = 0;
            aboveGroundVehicleTickCount = 0;
        }
    }
}
