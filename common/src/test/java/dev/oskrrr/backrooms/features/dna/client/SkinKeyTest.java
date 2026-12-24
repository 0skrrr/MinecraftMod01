package dev.oskrrr.backrooms.features.dna.client;

import com.google.gson.JsonPrimitive;
import com.mojang.serialization.JsonOps;
import dev.oskrrr.backrooms.features.dna.Version;
import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotEquals;

class SkinKeyTest {
    private static Identifier paintedId(String version) {
        Version read = Version.CODEC.parse(JsonOps.INSTANCE, new JsonPrimitive(version)).getOrThrow();
        return new SkinKey(Identifier.withDefaultNamespace("textures/entity/pig.png"), new Paint(read, 1L, null)).paintedId();
    }

    @Test
    void everyKindOfVersionHasItsOwnPath() {
        assertNotEquals(paintedId("1-3,5"), paintedId("1-3"));
        assertNotEquals(paintedId("(1:5000*1-3|5000*vanilla)"), paintedId("(1:5000*1-3|5000*1-4)"));
    }
}
