package dev.oskrrr.backrooms.features.dna;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CreatureVersionPayloadTest {
    private static final int CREATURE = 4321;

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 300})
    void versionsSurviveTheTrip(int layer) {
        CreatureVersionPayload sent = new CreatureVersionPayload(CREATURE, Version.ordinary(layer));
        ByteBuf buffer = Unpooled.buffer();
        CreatureVersionPayload.STREAM_CODEC.encode(buffer, sent);
        assertEquals(sent, CreatureVersionPayload.STREAM_CODEC.decode(buffer));
    }
}
