package dev.oskrrr.backrooms.features.rifts;

public record Enclosure(int up, int north, int south, int west, int east) {
    public static final int SEARCH_LIMIT = 10;

    private static final int MAX_CEILING_DISTANCE = 6;
    private static final int MAX_CORRIDOR_WIDTH = 9;

    public boolean isTight() {
        boolean isNarrow = north + south <= MAX_CORRIDOR_WIDTH || west + east <= MAX_CORRIDOR_WIDTH;
        return up <= MAX_CEILING_DISTANCE && isNarrow;
    }
}
