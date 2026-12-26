package dev.oskrrr.backrooms.features.dna;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WorldSeedPayloadTest {
    @ParameterizedTest
    @ValueSource(longs = {0L, -1L, Long.MIN_VALUE, Long.MAX_VALUE})
    void arrivesUnchanged(long hashedSeed) {
        WorldSeedPayload sent = new WorldSeedPayload(hashedSeed);
        ByteBuf buffer = Unpooled.buffer();
        WorldSeedPayload.STREAM_CODEC.encode(buffer, sent);
        assertEquals(sent, WorldSeedPayload.STREAM_CODEC.decode(buffer));
    }
}
