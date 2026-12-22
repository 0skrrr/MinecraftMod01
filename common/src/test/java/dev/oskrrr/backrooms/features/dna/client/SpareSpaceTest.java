package dev.oskrrr.backrooms.features.dna.client;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpareSpaceTest {
    private static final int SIDE = 48;

    @Test
    void fillsTheWholeSpaceWithEqualSprites() {
        SpareSpace space = new SpareSpace(100, 200, SIDE * 4, SIDE * 4);
        List<SpareSpace.Spot> spots = new ArrayList<>();
        for (int sprite = 0; sprite < 16; sprite++) {
            spots.add(space.take(SIDE, SIDE).orElseThrow());
        }
        assertEquals(16, spots.stream().distinct().count());
        assertEquals(new SpareSpace.Spot(100, 200), spots.getFirst());
        assertEquals(new SpareSpace.Spot(100 + SIDE * 3, 200 + SIDE * 3), spots.getLast());
        assertEquals(Optional.empty(), space.take(SIDE, SIDE));
    }

    @Test
    void spritesOfDifferentSizesDontOverlap() {
        SpareSpace space = new SpareSpace(0, 0, 160, 160);
        List<Area> areas = new ArrayList<>();
        int[] sides = {48, 64, 48, 32, 64, 48, 32};
        for (int side : sides) {
            space.take(side, side).ifPresent(spot -> areas.add(new Area(spot.x(), spot.y(), side)));
        }
        assertTrue(areas.size() > 4);
        for (Area area : areas) {
            assertTrue(area.x + area.side <= 160 && area.y + area.side <= 160);
            assertTrue(areas.stream().noneMatch(other -> other != area && area.overlaps(other)));
        }
    }

    @Test
    void refusesSpritesThatAreTooLarge() {
        assertEquals(Optional.empty(), new SpareSpace(0, 0, 64, 64).take(65, 16));
        assertEquals(Optional.empty(), new SpareSpace(0, 0, 64, 64).take(16, 65));
    }

    @Test
    void hasRoomAgainOnceEmptied() {
        SpareSpace space = new SpareSpace(10, 20, SIDE, SIDE);
        space.take(SIDE, SIDE);
        assertEquals(Optional.of(new SpareSpace.Spot(10, 20)), space.emptied().take(SIDE, SIDE));
    }

    private record Area(int x, int y, int side) {
        private boolean overlaps(Area other) {
            return x < other.x + other.side && other.x < x + side && y < other.y + other.side && other.y < y + side;
        }
    }
}
