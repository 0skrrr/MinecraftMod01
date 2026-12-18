package dev.oskrrr.backrooms.features.builds;

import java.util.Arrays;
import java.util.stream.IntStream;

public final class PlacedBlocks {
    public static final int FORMAT_VERSION = 1;
    private static final int LOCAL_MASK = 15;
    private static final int Z_SHIFT = 4;
    private static final int Y_SHIFT = 8;

    private int[] packedPositions = new int[0];

    public boolean isPlaced(int x, int y, int z) {
        return Arrays.binarySearch(packedPositions, pack(x, y, z)) >= 0;
    }

    public void markPlaced(int x, int y, int z) {
        int packed = pack(x, y, z);
        int index = Arrays.binarySearch(packedPositions, packed);
        if (index >= 0) {
            return;
        }
        int insertAt = -index - 1;
        int[] grown = new int[packedPositions.length + 1];
        System.arraycopy(packedPositions, 0, grown, 0, insertAt);
        grown[insertAt] = packed;
        System.arraycopy(packedPositions, insertAt, grown, insertAt + 1, packedPositions.length - insertAt);
        packedPositions = grown;
    }

    public void markRemoved(int x, int y, int z) {
        int index = Arrays.binarySearch(packedPositions, pack(x, y, z));
        if (index < 0) {
            return;
        }
        int[] shrunk = new int[packedPositions.length - 1];
        System.arraycopy(packedPositions, 0, shrunk, 0, index);
        System.arraycopy(packedPositions, index + 1, shrunk, index, shrunk.length - index);
        packedPositions = shrunk;
    }

    public void moved(int fromX, int fromY, int fromZ, int toX, int toY, int toZ) {
        if (!isPlaced(fromX, fromY, fromZ)) {
            return;
        }
        markRemoved(fromX, fromY, fromZ);
        markPlaced(toX, toY, toZ);
    }

    public int size() {
        return packedPositions.length;
    }

    public int[] save() {
        return IntStream.concat(IntStream.of(FORMAT_VERSION), Arrays.stream(packedPositions)).toArray();
    }

    public static PlacedBlocks load(int[] saved) {
        PlacedBlocks blocks = new PlacedBlocks();
        if (saved.length == 0 || saved[0] != FORMAT_VERSION) {
            return blocks;
        }
        int[] positions = Arrays.copyOfRange(saved, 1, saved.length);
        Arrays.sort(positions);
        blocks.packedPositions = Arrays.stream(positions).distinct().toArray();
        return blocks;
    }

    private static int pack(int x, int y, int z) {
        return (y << Y_SHIFT) | ((z & LOCAL_MASK) << Z_SHIFT) | (x & LOCAL_MASK);
    }
}
