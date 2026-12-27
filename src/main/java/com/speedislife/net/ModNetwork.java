package com.speedislife.net;

import com.speedislife.SpeedIsLife;
import com.speedislife.ability.AbilityManager;
import com.speedislife.time.WorldTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ModNetwork {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(SpeedIsLife.MODID, "main"),
            () -> VERSION, VERSION::equals, VERSION::equals);

    public static void register() {
        CHANNEL.messageBuilder(KeyPress.class, 0, NetworkDirection.PLAY_TO_SERVER)
                .encoder(KeyPress::encode).decoder(KeyPress::decode)
                .consumerMainThread(KeyPress::handle).add();
        CHANNEL.messageBuilder(WorldState.class, 1, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(WorldState::encode).decoder(WorldState::decode)
                .consumerMainThread(WorldState::handle).add();
        CHANNEL.messageBuilder(HudState.class, 2, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(HudState::encode).decoder(HudState::decode)
                .consumerMainThread(HudState::handle).add();
    }

    public static void send(ServerPlayer player, Object packet) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }

    /** Клиент -> сервер: cycle=false - вкл/выкл, cycle=true - следующий пресет. */
    public record KeyPress(boolean cycle) {
        void encode(FriendlyByteBuf buf) { buf.writeBoolean(cycle); }
        static KeyPress decode(FriendlyByteBuf buf) { return new KeyPress(buf.readBoolean()); }
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ServerPlayer player = ctx.get().getSender();
            if (player == null) return;
            if (cycle) AbilityManager.cyclePreset(player);
            else AbilityManager.toggle(player);
        }
    }

    /** Сервер -> клиент: скорость мира и кто от неё не зависит. */
    public record WorldState(float speed, Set<UUID> immune, boolean projectilesFast) {
        void encode(FriendlyByteBuf buf) {
            buf.writeFloat(speed);
            buf.writeVarInt(immune.size());
            immune.forEach(buf::writeUUID);
            buf.writeBoolean(projectilesFast);
        }
        static WorldState decode(FriendlyByteBuf buf) {
            float speed = buf.readFloat();
            int size = buf.readVarInt();
            Set<UUID> ids = new HashSet<>();
            for (int i = 0; i < size; i++) ids.add(buf.readUUID());
            return new WorldState(speed, ids, buf.readBoolean());
        }
        void handle(Supplier<NetworkEvent.Context> ctx) {
            WorldTime.CLIENT.set(speed, immune, projectilesFast);
        }
    }

    /** Сервер -> клиент: шкала нагрева. */
    public record HudState(float heat, int percent, boolean active, boolean locked, boolean implant) {
        void encode(FriendlyByteBuf buf) {
            buf.writeFloat(heat);
            buf.writeVarInt(percent);
            buf.writeBoolean(active);
            buf.writeBoolean(locked);
            buf.writeBoolean(implant);
        }
        static HudState decode(FriendlyByteBuf buf) {
            return new HudState(buf.readFloat(), buf.readVarInt(), buf.readBoolean(),
                    buf.readBoolean(), buf.readBoolean());
        }
        void handle(Supplier<NetworkEvent.Context> ctx) { ClientData.hud = this; }
    }
}
