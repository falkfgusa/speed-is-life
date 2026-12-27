package com.speedislife.net;

/** Данные для HUD. Без клиентских импортов, поэтому безопасен для выделенного сервера. */
public final class ClientData {
    public static ModNetwork.HudState hud = empty();

    public static ModNetwork.HudState empty() {
        return new ModNetwork.HudState(0.0F, 50, false, false, false);
    }
}
