package dev.oskrrr.backrooms.shared.services;

import dev.oskrrr.backrooms.shared.services.types.INetworkHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterConfigurationTasksEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

public class NeoForgeNetworkHelper implements INetworkHelper {
    private static final String PROTOCOL_VERSION = "1";
    private static final List<Consumer<PayloadRegistrar>> REGISTRATIONS = new ArrayList<>();
    private static final List<Function<MinecraftServer, ? extends CustomPacketPayload>> JOIN_PAYLOADS = new ArrayList<>();

    public static void register(IEventBus eventBus) {
        eventBus.addListener(NeoForgeNetworkHelper::onRegisterPayloads);
        eventBus.addListener(NeoForgeNetworkHelper::onConfigurePlayer);
    }

    private static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION).optional();
        REGISTRATIONS.forEach(registration -> registration.accept(registrar));
    }

    private static void onConfigurePlayer(RegisterConfigurationTasksEvent event) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        JOIN_PAYLOADS.stream()
                .map(payload -> payload.apply(server))
                .filter(payload -> event.getListener().hasChannel(payload))
                .forEach(payload -> event.getListener().send(payload));
    }

    @Override
    public <T extends CustomPacketPayload> void registerClientboundPayload(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
        REGISTRATIONS.add(registrar -> registrar.playToClient(type, codec));
    }

    @Override
    public <T extends CustomPacketPayload> void registerJoinPayload(
            CustomPacketPayload.Type<T> type, StreamCodec<? super FriendlyByteBuf, T> codec, Function<MinecraftServer, T> payload) {
        REGISTRATIONS.add(registrar -> registrar.configurationToClient(type, codec));
        JOIN_PAYLOADS.add(payload);
    }

    @Override
    public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        if (player.connection.hasChannel(payload)) {
            PacketDistributor.sendToPlayer(player, payload);
        }
    }
}
