package dev.oskrrr.backrooms.features.wear;

import it.unimi.dsi.fastutil.HashCommon;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.SingleThreadedRandomSource;

public record Wear(long seed, int fromLayer, int toLayer) {
    private static final double LAYERS_TO_FLATTEN_LAND = 100.0;
    private static final double LAYERS_TO_FLATTEN_BUILDINGS = 300.0;
    private static final int LAYERS_PER_SLID_BLOCK = 40;
    private static final int FARTHEST_SLIDE = 8;
    private static final int UNUSED_BITS = 11;
    private static final double ROLL_STEP = 0x1.0p-53;

    public double landHeightKept() {
        return Math.exp(-layers() / LAYERS_TO_FLATTEN_LAND);
    }

    public double buildingHeightKept() {
        return Math.exp(-layers() / LAYERS_TO_FLATTEN_BUILDINGS);
    }

    public Vec3i slideOf(BlockPos building) {
        if (!happens(WearKind.SLIDE, building.asLong())) {
            return Vec3i.ZERO;
        }
        RandomSource random = randomAt(WearKind.SLIDE, building.asLong());
        int farthest = Math.min(FARTHEST_SLIDE, 1 + layers() / LAYERS_PER_SLID_BLOCK);
        return new Vec3i(between(farthest, random), 0, between(farthest, random));
    }

    boolean happens(WearKind kind, long pos) {
        double roll = (hashAt(kind, pos) >>> UNUSED_BITS) * ROLL_STEP;
        return roll >= kind.chanceAfter(fromLayer) && roll < kind.chanceAfter(toLayer);
    }

    RandomSource randomAt(WearKind kind, long pos) {
        return new SingleThreadedRandomSource(hashAt(kind, pos));
    }

    private long hashAt(WearKind kind, long pos) {
        return HashCommon.murmurHash3(HashCommon.murmurHash3(seed + kind.ordinal()) + pos);
    }

    static int between(int farthest, RandomSource random) {
        return random.nextInt(2 * farthest + 1) - farthest;
    }

    private int layers() {
        return toLayer - fromLayer;
    }
}
