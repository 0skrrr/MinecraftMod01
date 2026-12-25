package dev.oskrrr.backrooms.shared.services.types.client;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.function.Consumer;

public interface IClientNetworkHelper {
    <T extends CustomPacketPayload> void registerPayloadHandler(CustomPacketPayload.Type<T> type, Consumer<T> handler);

    <T extends CustomPacketPayload> void registerJoinPayloadHandler(CustomPacketPayload.Type<T> type, Consumer<T> handler);
}
