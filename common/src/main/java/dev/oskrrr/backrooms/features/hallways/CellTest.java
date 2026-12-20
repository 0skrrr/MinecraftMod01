package dev.oskrrr.backrooms.features.hallways;

@FunctionalInterface
interface CellTest {
    boolean matches(int cellX, int storey, int cellZ);
}
