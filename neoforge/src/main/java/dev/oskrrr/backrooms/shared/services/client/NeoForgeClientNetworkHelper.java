package dev.oskrrr.backrooms.shared.services.client;

import dev.oskrrr.backrooms.shared.services.types.client.IClientNetworkHelper;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class NeoForgeClientNetworkHelper implements IClientNetworkHelper {
    private static final List<Consumer<RegisterClientPayloadHandlersEvent>> REGISTRATIONS = new ArrayList<>();

    public static void register(IEventBus eventBus) {
        eventBus.addListener(NeoForgeClientNetworkHelper::onRegisterHandlers);
    }

    private static void onRegisterHandlers(RegisterClientPayloadHandlersEvent event) {
        REGISTRATIONS.forEach(registration -> registration.accept(event));
    }

    @Override
    public <T extends CustomPacketPayload> void registerPayloadHandler(CustomPacketPayload.Type<T> type, Consumer<T> handler) {
        REGISTRATIONS.add(event -> event.register(type, (payload, _) -> handler.accept(payload)));
    }

    @Override
    public <T extends CustomPacketPayload> void registerJoinPayloadHandler(CustomPacketPayload.Type<T> type, Consumer<T> handler) {
        registerPayloadHandler(type, handler);
    }
}
