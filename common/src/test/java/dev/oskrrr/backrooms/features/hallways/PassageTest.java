package dev.oskrrr.backrooms.features.hallways;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PassageTest {
    private static final long SEED = 4242L;
    private static final int REGIONS = 12;
    private static final double LOWER_STOREY = 1.0;
    private static final double UPPER_STOREY = HallwayGrid.STOREY_HEIGHT + 1.0;

    @BeforeAll
    static void startMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static List<Spot> spots() {
        List<Spot> spots = new ArrayList<>();
        for (int x = -REGIONS; x < REGIONS; x++) {
            for (int z = -REGIONS; z < REGIONS; z++) {
                for (int storey = 0; storey < HallwayGrid.STOREYS - 1; storey += 3) {
                    spots.add(new Spot(x, storey, z));
                }
            }
        }
        return spots;
    }

    private static double at(Passage passage, double height) {
        return HallwayGrid.floorY(passage.lowerStorey()) + height;
    }

    @Test
    void everyWayDownLeadsToItsOtherEndInTheSamePlace() {
        for (int layer : new int[]{1, 2, 7, 31, 300}) {
            for (Spot spot : spots()) {
                Passage start = spot.in(layer);
                if (start.kind() == PassageKind.STAIRS_DOWN || start.kind() == PassageKind.DROP) {
                    Passage end = spot.in(start.destinationLayer());
                    assertEquals(start.kind() == PassageKind.DROP ? PassageKind.LANDING : PassageKind.STAIRS_UP, end.kind());
                    assertEquals(start.pose(), end.pose());
                }
            }
        }
    }

    @Test
    void everyStaircaseUpLeadsBackToTheLayerAbove() {
        for (Spot spot : spots()) {
            Passage passage = spot.in(31);
            if (passage.kind() == PassageKind.STAIRS_UP) {
                assertEquals(30, passage.destinationLayer());
                assertEquals(PassageKind.STAIRS_DOWN, spot.in(30).kind());
            }
        }
    }

    @Test
    void everyLandingHasADropAboveIt() {
        for (Spot spot : spots()) {
            if (spot.in(31).kind() == PassageKind.LANDING) {
                boolean hasDrop = false;
                for (int skipped = Passage.MIN_DROP; skipped <= Passage.MAX_DROP; skipped++) {
                    Passage above = spot.in(31 - skipped);
                    hasDrop |= above.kind() == PassageKind.DROP && above.destinationLayer() == 31;
                }
                assertTrue(hasDrop, spot::toString);
            }
        }
    }

    @Test
    void layerOneLeadsUpToTheOverworldAndNothingFallsFromThere() {
        List<Passage> passages = spots().stream().map(spot -> spot.in(1)).toList();
        List<Passage> up = passages.stream().filter(passage -> passage.kind() == PassageKind.STAIRS_UP).toList();
        assertFalse(up.isEmpty());
        assertTrue(up.stream().allMatch(passage -> passage.destinationLayer() == 0));
        assertTrue(passages.stream().noneMatch(passage -> passage.kind() == PassageKind.LANDING));
    }

    @Test
    void theDeepestLayersNeverLeadPastTheLastNumber() {
        for (int layer = Integer.MAX_VALUE - 6; layer > 0; layer++) {
            for (Spot spot : spots()) {
                assertTrue(spot.in(layer).destinationLayer() >= layer - 1);
            }
        }
    }

    @Test
    void everyLayerHasEveryKindOfPassage() {
        for (int layer : new int[]{6, 31, 300}) {
            List<PassageKind> kinds = spots().stream().map(spot -> spot.in(layer).kind()).toList();
            for (PassageKind kind : PassageKind.values()) {
                assertTrue(kinds.contains(kind), kind + " in layer " + layer);
            }
        }
    }

    @Test
    void passagesMoveOnlyTheRightWay() {
        for (Spot spot : spots()) {
            Passage passage = spot.in(31);
            boolean goesDown = passage.kind() == PassageKind.STAIRS_DOWN || passage.kind() == PassageKind.DROP;
            assertEquals(goesDown, passage.leadsAwayFrom(at(passage, LOWER_STOREY)));
            assertEquals(passage.kind() == PassageKind.STAIRS_UP, passage.leadsAwayFrom(at(passage, UPPER_STOREY)));
        }
    }

    @Test
    void arrivingNeverSendsYouStraightBackEvenWhenJumping() {
        double jump = 1.25;
        double justBelowTheSwitch = 11.49;
        for (Spot spot : spots()) {
            Passage down = spot.in(31);
            if (down.kind() == PassageKind.STAIRS_DOWN) {
                assertTrue(down.leadsAwayFrom(at(down, justBelowTheSwitch)));
                assertFalse(spot.in(32).leadsAwayFrom(at(down, justBelowTheSwitch + jump)));
            }
        }
    }

    @Test
    void passagesOfNeighbouringStoreysNeverOverlap() {
        for (RoomShape shape : List.of(RoomShape.LONG_WITH_SIDE_DOOR, RoomShape.LONG_WITH_END_DOOR)) {
            for (PassagePose even : PassagePose.allFor(0, shape)) {
                for (PassagePose odd : PassagePose.allFor(1, shape)) {
                    assertTrue(Collections.disjoint(even.footprint().cells(), odd.footprint().cells()));
                    assertNotEquals(even.upperDoor().outside(), odd.lowerDoor().outside());
                }
            }
        }
    }

    private record Spot(int regionX, int lowerStorey, int regionZ) {
        Passage in(int layer) {
            return Passage.plan(SEED, layer, regionX, lowerStorey, regionZ);
        }
    }
}
