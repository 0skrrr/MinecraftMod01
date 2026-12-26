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

    public double landHeightKept() {
        return Math.exp(-layers() / LAYERS_TO_FLATTEN_LAND);
    }

    public double buildingHeightKept() {
        return Math.exp(-layers() / LAYERS_TO_FLATTEN_BUILDINGS);
    }

    public Vec3i slideOf(BlockPos building) {
        RandomSource random = randomAt(WearKind.SLIDE, building);
        if (!happens(WearKind.SLIDE, random)) {
            return Vec3i.ZERO;
        }
        int farthest = Math.min(FARTHEST_SLIDE, 1 + layers() / LAYERS_PER_SLID_BLOCK);
        return new Vec3i(between(farthest, random), 0, between(farthest, random));
    }

    boolean happens(WearKind kind, RandomSource random) {
        double roll = random.nextDouble();
        return roll >= kind.chanceAfter(fromLayer) && roll < kind.chanceAfter(toLayer);
    }

    RandomSource randomAt(WearKind kind, BlockPos pos) {
        long hash = HashCommon.murmurHash3(seed + kind.ordinal());
        return new SingleThreadedRandomSource(HashCommon.murmurHash3(hash + pos.asLong()));
    }

    static int between(int farthest, RandomSource random) {
        return (int) Math.round((random.nextDouble() * 2.0 - 1.0) * farthest);
    }

    private int layers() {
        return toLayer - fromLayer;
    }
}
