package com.speedislife.client;

import com.speedislife.SpeedIsLife;
import com.speedislife.net.ClientData;
import com.speedislife.net.ModNetwork;
import com.speedislife.time.WorldTime;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SpeedIsLife.MODID, value = Dist.CLIENT)
public final class ClientEvents {
    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.isPaused()) return;
        if (event.phase == TickEvent.Phase.START) {
            WorldTime.CLIENT.advance(); // до тика сущностей
            return;
        }
        while (ClientSetup.TOGGLE.consumeClick()) {
            ModNetwork.CHANNEL.sendToServer(new ModNetwork.KeyPress(false));
        }
        while (ClientSetup.CYCLE.consumeClick()) {
            ModNetwork.CHANNEL.sendToServer(new ModNetwork.KeyPress(true));
        }
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        WorldTime.CLIENT.reset();
        ClientData.hud = ClientData.empty();
    }
}
