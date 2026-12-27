package com.speedislife.client;

import com.speedislife.ModConfigs;
import com.speedislife.net.ClientData;
import com.speedislife.net.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

/** Рамка по краям экрана и шкала нагрева. */
public class SandevistanHud implements IGuiOverlay {
    private static final int BAR_WIDTH = 100;

    @Override
    public void render(ForgeGui gui, GuiGraphics g, float partialTick, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        ModNetwork.HudState s = ClientData.hud;
        if (mc.options.hideGui || (!s.implant() && s.heat() <= 0)) return;

        if (s.active()) frame(g, width, height, 0x00E5C8);
        else if (s.locked()) frame(g, width, height, 0xFF2020);

        int x = ModConfigs.HUD_X.get();
        int y = height - ModConfigs.HUD_Y.get();
        int color = s.locked() || s.heat() > 80 ? 0xFFFF3030
                : s.heat() > 50 ? 0xFFFFA500 : 0xFF00E5C8;

        g.drawString(mc.font, Component.translatable(
                s.locked() ? "hud.speedislife.locked" : "hud.speedislife.heat",
                (int) s.heat(), s.percent()), x, y - 11, color);
        g.fill(x - 1, y - 1, x + BAR_WIDTH + 1, y + 6, 0xC0000000);
        g.fill(x, y, x + (int) (BAR_WIDTH * s.heat() / 100.0F), y + 5, color);
    }

    /** Мягкая рамка: полосы, прозрачность которых растёт к краю. */
    private void frame(GuiGraphics g, int w, int h, int rgb) {
        int layers = 16;
        for (int i = 0; i < layers; i++) {
            float k = 1.0F - (float) i / layers;
            int alpha = (int) (ModConfigs.FILTER_ALPHA.get() * k * k);
            if (alpha <= 0) continue;
            int c = (alpha << 24) | rgb;
            int o = i * 2;
            g.fill(o, o, w - o, o + 2, c);                 // верх
            g.fill(o, h - o - 2, w - o, h - o, c);         // низ
            g.fill(o, o + 2, o + 2, h - o - 2, c);         // лево
            g.fill(w - o - 2, o + 2, w - o, h - o - 2, c); // право
        }
    }
}
