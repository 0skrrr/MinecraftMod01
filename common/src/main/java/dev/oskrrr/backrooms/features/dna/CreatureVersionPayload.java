package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.Constants;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record CreatureVersionPayload(int creature, Version version) implements CustomPacketPayload {
    public static final Type<CreatureVersionPayload> TYPE = new Type<>(Constants.id("creature_version"));
    public static final StreamCodec<ByteBuf, CreatureVersionPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, CreatureVersionPayload::creature,
            ByteBufCodecs.fromCodec(Version.NOTE_CODEC, NbtAccounter::defaultQuota), CreatureVersionPayload::version,
            CreatureVersionPayload::new
    );

    @Override
    public Type<CreatureVersionPayload> type() {
        return TYPE;
    }
}
