package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.Constants;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;

public record WorldSeedPayload(long hashedSeed) implements CustomPacketPayload {
    public static final Type<WorldSeedPayload> TYPE = new Type<>(Constants.id("world_seed"));
    public static final StreamCodec<ByteBuf, WorldSeedPayload> STREAM_CODEC =
            ByteBufCodecs.LONG.map(WorldSeedPayload::new, WorldSeedPayload::hashedSeed);

    public static WorldSeedPayload of(MinecraftServer server) {
        return new WorldSeedPayload(WorldSeed.hashedSeedOf(server.overworld()));
    }

    @Override
    public Type<WorldSeedPayload> type() {
        return TYPE;
    }
}
