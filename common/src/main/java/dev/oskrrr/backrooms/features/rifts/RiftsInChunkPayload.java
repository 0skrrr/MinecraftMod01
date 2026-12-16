package dev.oskrrr.backrooms.features.rifts;

import dev.oskrrr.backrooms.Constants;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.level.ChunkPos;

import java.util.List;

public record RiftsInChunkPayload(ChunkPos chunk, List<RiftSeam> seams) implements CustomPacketPayload {
    public static final Type<RiftsInChunkPayload> TYPE = new Type<>(Constants.id("rifts_in_chunk"));
    public static final StreamCodec<ByteBuf, RiftsInChunkPayload> STREAM_CODEC = StreamCodec.composite(
            ChunkPos.STREAM_CODEC, RiftsInChunkPayload::chunk,
            RiftSeam.STREAM_CODEC.apply(ByteBufCodecs.list()), RiftsInChunkPayload::seams,
            RiftsInChunkPayload::new
    );

    @Override
    public Type<RiftsInChunkPayload> type() {
        return TYPE;
    }
}
