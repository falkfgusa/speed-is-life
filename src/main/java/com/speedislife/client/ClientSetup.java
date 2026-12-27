package com.speedislife.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.speedislife.ModConfigs;
import com.speedislife.SpeedIsLife;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.lwjgl.glfw.GLFW;

/** Регистрация клавиш и HUD (шина мода, только клиент). */
@Mod.EventBusSubscriber(modid = SpeedIsLife.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ClientSetup {
    public static final KeyMapping TOGGLE = new KeyMapping("key.speedislife.toggle",
            GLFW.GLFW_KEY_V, "key.categories.speedislife");
    public static final KeyMapping CYCLE = new KeyMapping("key.speedislife.cycle",
            GLFW.GLFW_KEY_B, "key.categories.speedislife");

    @SubscribeEvent
    public static void keys(RegisterKeyMappingsEvent event) {
        event.register(TOGGLE);
        event.register(CYCLE);
    }

    @SubscribeEvent
    public static void overlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("sandevistan", new SandevistanHud());
    }

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        // Конфиг уже загружен: применяем клавиши, если они в нём заданы
        event.enqueueWork(() -> {
            apply(TOGGLE, ModConfigs.KEY_TOGGLE.get());
            apply(CYCLE, ModConfigs.KEY_CYCLE.get());
            KeyMapping.resetMapping();
        });
    }

    private static void apply(KeyMapping mapping, String name) {
        if (name.isBlank()) return;
        try {
            mapping.setKey(InputConstants.getKey(name.trim()));
        } catch (IllegalArgumentException ignored) {
            // Неверное имя клавиши: оставляем текущую
        }
    }
}
