package dev.oskrrr.backrooms.features.rifts;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EnclosureTest {
    private static final int OPEN = Enclosure.SEARCH_LIMIT;

    @Test
    void mineshaftCorridorIsTight() {
        assertTrue(new Enclosure(2, OPEN, OPEN, 1, 1).isTight());
    }

    @Test
    void basementIsTight() {
        assertTrue(new Enclosure(3, 2, 4, 3, 3).isTight());
    }

    @Test
    void openFieldUnderATreeIsNotTight() {
        assertFalse(new Enclosure(3, OPEN, OPEN, OPEN, OPEN).isTight());
    }

    @Test
    void ravineWithoutACeilingIsNotTight() {
        assertFalse(new Enclosure(OPEN, OPEN, OPEN, 2, 2).isTight());
    }
}
