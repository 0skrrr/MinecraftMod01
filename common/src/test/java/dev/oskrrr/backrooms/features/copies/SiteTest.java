package dev.oskrrr.backrooms.features.copies;

import dev.oskrrr.backrooms.features.hallways.HallwayGrid;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SiteTest {
    private static final int GROUND = 70;
    private static final BoundingBox HOUSE = new BoundingBox(100, GROUND, 100, 120, GROUND + 12, 115);

    @BeforeAll
    static void startMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static Site village() {
        return new Site(TestStructures.start(TerrainAdjustment.BEARD_THIN, HOUSE), TestStructures.flat(GROUND));
    }

    @Test
    void theHallLeavesRoomAroundTheStructure() {
        Site site = village();
        int storey = site.entranceStorey();
        assertTrue(site.isHall(HallwayGrid.cellAt(HOUSE.minX() - 16), storey, HallwayGrid.cellAt(HOUSE.minZ())));
        assertTrue(site.isHall(HallwayGrid.cellAt(HOUSE.maxX() + 16), storey, HallwayGrid.cellAt(HOUSE.maxZ() + 16)));
        assertFalse(site.isHall(HallwayGrid.cellAt(HOUSE.maxX() + 24), storey, HallwayGrid.cellAt(HOUSE.maxZ())));
    }

    @Test
    void theEntranceIsTheFloorClosestToTheGroundAndTheHallIsTallEnough() {
        Site site = village();
        assertTrue(Math.abs(HallwayGrid.floorY(site.entranceStorey()) - GROUND) <= HallwayGrid.STOREY_HEIGHT / 2);
        assertTrue(HallwayGrid.floorY(site.highestStorey()) + HallwayGrid.ROOM_HEIGHT > HOUSE.maxY());
    }

    @Test
    void theGroundMeetsTheHallwaysAtTheWallsAndTheStructureInTheMiddle() {
        Site site = village();
        int wallX = HallwayGrid.firstBlockOf(HallwayGrid.cellAt(HOUSE.minX() - 16));
        assertEquals(HallwayGrid.floorY(site.entranceStorey()), site.groundY(wallX, HOUSE.minZ()));
        assertEquals(GROUND - 1, site.groundY(HOUSE.minX() + 5, HOUSE.minZ() + 5));
    }

    @Test
    void sealedStructuresTakeTheCellsTheyStandInAndMakeNoHall() {
        BoundingBox room = new BoundingBox(0, -30, 0, 30, -20, 30);
        Site site = new Site(TestStructures.start(TerrainAdjustment.BURY, room), TestStructures.flat(GROUND));
        int storey = HallwayGrid.storeyAt(-25);
        assertTrue(site.isSealed(0, storey, 0));
        assertTrue(site.isSealed(HallwayGrid.cellAt(30), storey, HallwayGrid.cellAt(30)));
        assertFalse(site.isSealed(HallwayGrid.cellAt(40), storey, 0));
        assertFalse(site.isHall(0, storey, 0));
    }

    @Test
    void aTempleThatSettlesKeepsTheLowestLandUnderIt() {
        BoundingBox temple = new BoundingBox(200, GROUND, 200, 220, GROUND + 14, 220);
        int dipY = GROUND - 15;
        Terrain dipInTheCorner = new Terrain() {
            @Override
            public int surfaceY(int x, int z) {
                return groundY(x, z);
            }

            @Override
            public int groundY(int x, int z) {
                return x == temple.minX() && z == temple.minZ() ? dipY : GROUND;
            }
        };
        Site site = new Site(TestStructures.start(StructureType.DESERT_PYRAMID, TerrainAdjustment.NONE, temple), dipInTheCorner);
        assertEquals(dipY, site.groundY(temple.minX(), temple.minZ()));
    }

    @Test
    void theSameStructureAlwaysGivesTheSameGround() {
        Site first = village();
        Site second = village();
        for (int x = HOUSE.minX() - 30; x < HOUSE.maxX() + 30; x += 3) {
            assertEquals(first.groundY(x, HOUSE.minZ() - 7), second.groundY(x, HOUSE.minZ() - 7));
        }
    }
}
