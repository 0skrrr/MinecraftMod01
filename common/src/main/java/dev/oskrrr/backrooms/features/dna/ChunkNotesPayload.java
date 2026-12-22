package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.Constants;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.level.ChunkPos;

import java.util.List;

public record ChunkNotesPayload(ChunkPos chunk, boolean isWholeChunk, List<NoteGroup> noted, List<Integer> forgotten) implements CustomPacketPayload {
    public static final Type<ChunkNotesPayload> TYPE = new Type<>(Constants.id("chunk_notes"));
    public static final StreamCodec<ByteBuf, ChunkNotesPayload> STREAM_CODEC = StreamCodec.composite(
            ChunkPos.STREAM_CODEC, ChunkNotesPayload::chunk,
            ByteBufCodecs.BOOL, ChunkNotesPayload::isWholeChunk,
            NoteGroup.STREAM_CODEC.apply(ByteBufCodecs.list()), ChunkNotesPayload::noted,
            ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), ChunkNotesPayload::forgotten,
            ChunkNotesPayload::new
    );

    @Override
    public Type<ChunkNotesPayload> type() {
        return TYPE;
    }
}
