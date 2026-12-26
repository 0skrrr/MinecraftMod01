package dev.oskrrr.backrooms.features.rifts;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import dev.oskrrr.backrooms.features.layers.Layers;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RiftTest {
    private static final RiftSeam CAVE_FLOOR = RiftSeam.onFloor(new BlockPos(12, 17, 8), Direction.Axis.X, 3);
    private static final RiftSeam HALL_WALL = RiftSeam.onWall(new BlockPos(14, 5, 8), Direction.EAST, 2);
    private static final int LAYER = 7;

    @BeforeAll
    static void startMinecraftRegistries() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void wayBackLeadsToTheLayerAndSeamItCameFrom() {
        Rift wayBack = new Rift(CAVE_FLOOR, LAYER).wayBackFrom(HALL_WALL, Layers.OVERWORLD);

        assertEquals(HALL_WALL, wayBack.seam());
        assertEquals(Layers.OVERWORLD, wayBack.targetLayer());
        assertEquals(Optional.of(CAVE_FLOOR), wayBack.otherEnd());
        assertTrue(wayBack.isWayBack());
    }

    @Test
    void wayBackToTheOverworldSurvivesSaving() {
        Rift wayBack = new Rift(CAVE_FLOOR, LAYER).wayBackFrom(HALL_WALL, Layers.OVERWORLD);

        JsonElement saved = Rift.CODEC.encodeStart(JsonOps.INSTANCE, wayBack).getOrThrow();

        assertEquals(wayBack, Rift.CODEC.parse(JsonOps.INSTANCE, saved).getOrThrow());
    }

    @Test
    void readsRiftsSavedBeforeTheyHadAnotherEnd() {
        JsonElement saved = JsonParser.parseString("""
                {"seam": {"origin": [12, 17, 8], "face": "up", "along": "x", "length": 3}, "target_layer": 7}
                """);

        Rift rift = Rift.CODEC.parse(JsonOps.INSTANCE, saved).getOrThrow();

        assertEquals(new Rift(CAVE_FLOOR, LAYER), rift);
        assertFalse(rift.isWayBack());
    }
}
