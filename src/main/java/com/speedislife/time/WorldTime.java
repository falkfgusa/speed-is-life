package com.speedislife.time;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/**
 * У сервера свои часы на каждое измерение, у клиента - одни (его мир).
 * В одиночной игре клиент и сервер живут в разных потоках, поэтому часы раздельные.
 */
public final class WorldTime {
    public static final TimeScale CLIENT = new TimeScale();
    private static final Map<ResourceKey<Level>, TimeScale> SERVER = new HashMap<>();

    public static TimeScale server(ResourceKey<Level> dimension) {
        return SERVER.computeIfAbsent(dimension, k -> new TimeScale());
    }

    public static TimeScale of(Level level) {
        return level.isClientSide ? CLIENT : server(level.dimension());
    }

    public static void clearServer() {
        SERVER.clear();
    }
}
