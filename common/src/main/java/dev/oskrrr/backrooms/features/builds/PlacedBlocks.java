package dev.oskrrr.backrooms.features.builds;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;

import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

public final class PlacedBlocks {
    public static final int FORMAT_VERSION = 1;
    private static final int LOCAL_MASK = 15;
    private static final int Z_SHIFT = 4;
    private static final int Y_SHIFT = 8;

    private volatile int[] packedPositions = new int[0];
    private volatile OccupiedSpots spots = OccupiedSpots.of(packedPositions);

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

    public int size() {
        return packedPositions.length;
    }

    List<BlockPos> positionsIn(ChunkPos chunk) {
        return Arrays.stream(packedPositions)
                .mapToObj(packed -> unpack(chunk, packed))
                .toList();
    }

    OccupiedSpots spots() {
        int[] positions = packedPositions;
        OccupiedSpots known = spots;
        if (known.source() != positions) {
            known = OccupiedSpots.of(positions);
            spots = known;
        }
        return known;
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

    static int localX(int packed) {
        return packed & LOCAL_MASK;
    }

    static int y(int packed) {
        return packed >> Y_SHIFT;
    }

    static int localZ(int packed) {
        return (packed >> Z_SHIFT) & LOCAL_MASK;
    }

    public static int pack(BlockPos pos) {
        return pack(pos.getX(), pos.getY(), pos.getZ());
    }

    public static BlockPos unpack(ChunkPos chunk, int packed) {
        return chunk.getBlockAt(localX(packed), y(packed), localZ(packed));
    }

    private static int pack(int x, int y, int z) {
        return (y << Y_SHIFT) | ((z & LOCAL_MASK) << Z_SHIFT) | (x & LOCAL_MASK);
    }
}
