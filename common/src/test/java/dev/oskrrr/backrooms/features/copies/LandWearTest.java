package dev.oskrrr.backrooms.features.copies;

import dev.oskrrr.backrooms.features.hallways.HallwayGrid;
import dev.oskrrr.backrooms.features.wear.Wear;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LandWearTest {
    private static final int VALLEY = 70;
    private static final int HILL = 90;
    private static final BoundingBox LOW_HOUSE = new BoundingBox(0, VALLEY + 1, 0, 8, VALLEY + 8, 8);
    private static final BoundingBox HIGH_HOUSE = new BoundingBox(60, HILL + 1, 0, 68, HILL + 8, 8);
    private static final Terrain HILLSIDE = new Terrain() {
        @Override
        public int surfaceY(int x, int z) {
            return groundY(x, z);
        }

        @Override
        public int groundY(int x, int z) {
            return Math.clamp(VALLEY + x / 3, VALLEY, HILL);
        }
    };

    @BeforeAll
    static void startMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static LandWear layer(int layer) {
        return new LandWear(HILLSIDE, new Wear(12345, 0, layer));
    }

    private static StructureStart village(int layer) {
        return layer(layer).moved(TestStructures.start(TerrainAdjustment.BEARD_THIN, LOW_HOUSE, HIGH_HOUSE));
    }

    private static int stepBetweenHouses(int layer) {
        StructureStart village = village(layer);
        return village.getPieces().getLast().getBoundingBox().minY() - village.getPieces().getFirst().getBoundingBox().minY();
    }

    @Test
    void housesOnAHillComeCloserToThoseInTheValley() {
        assertTrue(stepBetweenHouses(1) >= HILL - VALLEY - 1);
        assertTrue(stepBetweenHouses(100) < 9);
        assertEquals(0, stepBetweenHouses(1000));
    }

    @Test
    void theLandOfAVeryDeepVillageIsOneFlatPlain() {
        StructureStart village = village(1000);
        Site site = new Site(village, layer(1000).under(village));
        int floor = HallwayGrid.floorY(site.entranceStorey());
        assertTrue(IntStream.range(-16, 84).allMatch(x -> Math.abs(site.groundY(x, 4) - floor) <= 1));
    }

    @Test
    void theGroundStillMeetsEveryHouse() {
        for (int layer : new int[]{1, 30, 100, 300}) {
            StructureStart village = village(layer);
            Site site = new Site(village, layer(layer).under(village));
            for (var house : village.getPieces()) {
                BoundingBox box = house.getBoundingBox();
                assertEquals(box.minY() - 1, site.groundY(box.getCenter().getX(), box.getCenter().getZ()));
            }
        }
    }

    @Test
    void structuresThatHangTogetherStayInOnePiece() {
        StructureStart monument = TestStructures.start(TerrainAdjustment.NONE, LOW_HOUSE, HIGH_HOUSE);
        assertSame(monument, layer(300).moved(monument));
    }
}
