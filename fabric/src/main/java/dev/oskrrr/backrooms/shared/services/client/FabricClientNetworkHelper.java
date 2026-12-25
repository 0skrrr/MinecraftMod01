package dev.oskrrr.backrooms.shared.services.client;

import dev.oskrrr.backrooms.shared.services.types.client.IClientNetworkHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.function.Consumer;

public final class FabricClientNetworkHelper implements IClientNetworkHelper {
    @Override
    public <T extends CustomPacketPayload> void registerPayloadHandler(CustomPacketPayload.Type<T> type, Consumer<T> handler) {
        ClientPlayNetworking.registerGlobalReceiver(type, (payload, _) -> handler.accept(payload));
    }

    @Override
    public <T extends CustomPacketPayload> void registerJoinPayloadHandler(CustomPacketPayload.Type<T> type, Consumer<T> handler) {
        ClientConfigurationNetworking.registerGlobalReceiver(type, (payload, _) -> handler.accept(payload));
    }
}
