package com.speedislife.ability;

import com.speedislife.ModConfigs;
import com.speedislife.SpeedIsLife;
import com.speedislife.net.ModNetwork;
import com.speedislife.time.TimeScale;
import com.speedislife.time.WorldTime;
import java.util.*;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Вся серверная логика способности. Клиент только присылает нажатия клавиш. */
@Mod.EventBusSubscriber(modid = SpeedIsLife.MODID)
public final class AbilityManager {
    private static final Set<UUID> ACTIVE = new HashSet<>();
    /** Что уже отправлено игроку, чтобы не слать одинаковые пакеты. */
    private static final Map<UUID, ModNetwork.WorldState> SENT_WORLD = new HashMap<>();

    /** Данные игрока в NBT: сохраняются после выхода и смерти. */
    private static CompoundTag data(Player player) {
        CompoundTag root = player.getPersistentData();
        CompoundTag persisted = root.getCompound(Player.PERSISTED_NBT_TAG);
        root.put(Player.PERSISTED_NBT_TAG, persisted);
        CompoundTag tag = persisted.getCompound(SpeedIsLife.MODID);
        persisted.put(SpeedIsLife.MODID, tag);
        if (!tag.contains("preset")) tag.putInt("preset", ModConfigs.DEFAULT_PRESET.get() - 1);
        return tag;
    }

    private static boolean hasImplant(ServerPlayer player) {
        return !ModConfigs.REQUIRE_ITEM.get()
                || player.getInventory().countItem(SpeedIsLife.SANDEVISTAN.get()) > 0;
    }

    public static void toggle(ServerPlayer player) {
        if (ACTIVE.contains(player.getUUID())) {
            deactivate(player, true);
        } else if (!player.isAlive() || player.isSpectator()) {
            return;
        } else if (!hasImplant(player)) {
            message(player, Component.translatable("message.speedislife.no_item"));
        } else if (data(player).getBoolean("locked")) {
            message(player, Component.translatable("message.speedislife.locked"));
        } else {
            ACTIVE.add(player.getUUID());
            play(player, SpeedIsLife.SOUND_ON.get());
        }
    }

    public static void cyclePreset(ServerPlayer player) {
        CompoundTag tag = data(player);
        int next = (tag.getInt("preset") + 1) % 4;
        tag.putInt("preset", next);
        message(player, Component.translatable("message.speedislife.preset", ModConfigs.percent(next)));
    }

    private static void deactivate(ServerPlayer player, boolean sound) {
        if (ACTIVE.remove(player.getUUID()) && sound) play(player, SpeedIsLife.SOUND_OFF.get());
    }

    private static void overheat(ServerPlayer player, CompoundTag tag) {
        deactivate(player, false);
        tag.putBoolean("locked", true);
        int ticks = ModConfigs.DEBUFF_SECONDS.get() * 20;
        if (ticks > 0) {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks,
                    ModConfigs.SLOWNESS_LEVEL.get() - 1));
            player.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, ticks,
                    ModConfigs.FATIGUE_LEVEL.get() - 1));
        }
        play(player, SpeedIsLife.SOUND_OVERHEAT.get());
        message(player, Component.translatable("message.speedislife.overheat")
                .withStyle(ChatFormatting.RED));
    }

    /** Нагрев и остывание: считаются в реальных тиках сервера. */
    private static void updateHeat(ServerPlayer player) {
        CompoundTag tag = data(player);
        float heat = tag.getFloat("heat");
        if (ACTIVE.contains(player.getUUID())
                && (!player.isAlive() || player.isSpectator() || !hasImplant(player))) {
            deactivate(player, true);
        }
        if (ACTIVE.contains(player.getUUID())) {
            double perTick = 100.0 / (ModConfigs.BASE_DURATION.get() * 20.0)
                    * (ModConfigs.percent(tag.getInt("preset")) / 50.0);
            heat = (float) Math.min(100.0, heat + perTick);
            if (heat >= 100.0F) overheat(player, tag);
        } else {
            double cool = ModConfigs.COOL_PER_SECOND.get() / 20.0;
            if (tag.getBoolean("locked")) cool *= ModConfigs.OVERHEAT_COOL_MULT.get();
            heat = (float) Math.max(0.0, heat - cool);
            if (heat <= 0.0F) tag.putBoolean("locked", false);
        }
        tag.putFloat("heat", heat);
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        List<ServerPlayer> players = event.getServer().getPlayerList().getPlayers();
        players.forEach(AbilityManager::updateHeat);

        for (ServerLevel level : event.getServer().getAllLevels()) {
            float speed = 1.0F;
            Set<UUID> immune = new HashSet<>();
            for (ServerPlayer p : level.players()) {
                if (!ACTIVE.contains(p.getUUID())) continue;
                immune.add(p.getUUID());
                // Несколько активных игроков: действует самое сильное замедление
                speed = Math.min(speed, 1.0F - ModConfigs.percent(data(p).getInt("preset")) / 100.0F);
            }
            TimeScale clock = WorldTime.server(level.dimension());
            boolean fast = ModConfigs.OWN_PROJECTILES_FAST.get();
            clock.set(speed, immune, fast);
            clock.advance();

            ModNetwork.WorldState state = new ModNetwork.WorldState(speed, immune, fast);
            for (ServerPlayer p : level.players()) {
                if (!state.equals(SENT_WORLD.put(p.getUUID(), state))) ModNetwork.send(p, state);
            }
        }

        for (ServerPlayer p : players) {
            CompoundTag tag = data(p);
            int preset = tag.getInt("preset");
            // HUD обновляется 10 раз в секунду
            if (event.getServer().getTickCount() % 2 == 0) {
                ModNetwork.send(p, new ModNetwork.HudState(tag.getFloat("heat"),
                        ModConfigs.percent(preset), ACTIVE.contains(p.getUUID()),
                        tag.getBoolean("locked"), hasImplant(p)));
            }
        }
    }

    /** Замедленные игроки медленнее ломают блоки. */
    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        Player player = event.getEntity();
        TimeScale clock = WorldTime.of(player.level());
        if (clock.isSlowed() && !clock.isImmune(player)) {
            event.setNewSpeed(event.getNewSpeed() * clock.speed());
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        ACTIVE.remove(event.getEntity().getUUID());
        SENT_WORLD.remove(event.getEntity().getUUID());
    }

    // После смены измерения или возрождения клиенту нужно заново прислать состояние
    @SubscribeEvent
    public static void onDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        SENT_WORLD.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        SENT_WORLD.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onStop(ServerStoppedEvent event) {
        ACTIVE.clear();
        SENT_WORLD.clear();
        WorldTime.clearServer();
    }

    private static void message(ServerPlayer player, Component text) {
        player.displayClientMessage(text, true);
    }

    private static void play(ServerPlayer player, SoundEvent sound) {
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                sound, SoundSource.PLAYERS, 1.0F, 1.0F);
    }
}
