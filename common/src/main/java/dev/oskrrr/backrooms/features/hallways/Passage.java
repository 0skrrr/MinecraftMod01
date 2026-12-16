package dev.oskrrr.backrooms.features.hallways;

import dev.oskrrr.backrooms.features.layers.Layers;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;

public record Passage(PassageKind kind, int destinationLayer, PassagePose pose, int lowerStorey) {
    static final int MIN_DROP = 2;
    static final int MAX_DROP = 5;

    private static final int SOURCE_CYCLE = 8;
    private static final int DROP_PERCENT = 35;
    private static final int PERCENT = 100;
    private static final double GOES_DOWN_BELOW = 5.5;
    private static final double GOES_UP_ABOVE = 7.0;

    public static Passage plan(long seed, int layer, int regionX, int lowerStorey, int regionZ) {
        int cycle = HallwayRandom.PASSAGE_SOURCE.at(seed, 0, regionX, lowerStorey, regionZ).nextInt(SOURCE_CYCLE);
        int layersBelowSource = Math.floorMod(layer - cycle, SOURCE_CYCLE);
        int source = layer - layersBelowSource;
        boolean canStartAtSource = source >= Layers.OVERWORLD && source <= Integer.MAX_VALUE - MAX_DROP;
        if (canStartAtSource && layersBelowSource <= MAX_DROP) {
            Passage passage = planFrom(seed, source, layersBelowSource, regionX, lowerStorey, regionZ);
            if (passage != null) {
                return passage;
            }
        }
        RandomSource random = HallwayRandom.PASSAGE.at(seed, layer, regionX, lowerStorey, regionZ);
        return new Passage(PassageKind.STAIRS_WITHIN_LAYER, layer, pickStairs(random, lowerStorey), lowerStorey);
    }

    public boolean leadsAwayFrom(double y) {
        double height = y - HallwayGrid.floorY(lowerStorey);
        return switch (kind) {
            case STAIRS_DOWN, DROP -> height < GOES_DOWN_BELOW;
            case STAIRS_UP -> height > GOES_UP_ABOVE;
            case STAIRS_WITHIN_LAYER, LANDING -> false;
        };
    }

    public Room roomOn(int storey) {
        return new Room(piece(), pose.footprint(), storey - lowerStorey);
    }

    private String piece() {
        if (kind.isShaft()) {
            return kind == PassageKind.DROP ? DropShaft.ENTRANCE : DropShaft.LANDING;
        }
        return pose.footprint().shape() == RoomShape.LONG_WITH_SIDE_DOOR ? "1x2_c_stairs" : "1x2_d_stairs";
    }

    private static Passage planFrom(long seed, int source, int layersBelowSource, int regionX, int lowerStorey, int regionZ) {
        RandomSource random = HallwayRandom.PASSAGE.at(seed, source, regionX, lowerStorey, regionZ);
        boolean isDrop = source != Layers.OVERWORLD && random.nextInt(PERCENT) < DROP_PERCENT;
        int length = isDrop ? random.nextIntBetweenInclusive(MIN_DROP, MAX_DROP) : 1;
        boolean isSource = layersBelowSource == 0;
        if (!isSource && layersBelowSource != length) {
            return null;
        }
        if (isDrop) {
            PassagePose pose = Util.getRandom(PassagePose.allFor(lowerStorey, RoomShape.LONG_WITH_END_DOOR), random);
            return new Passage(isSource ? PassageKind.DROP : PassageKind.LANDING, source + length, pose, lowerStorey);
        }
        PassagePose pose = pickStairs(random, lowerStorey);
        return isSource
                ? new Passage(PassageKind.STAIRS_DOWN, source + 1, pose, lowerStorey)
                : new Passage(PassageKind.STAIRS_UP, source, pose, lowerStorey);
    }

    private static PassagePose pickStairs(RandomSource random, int lowerStorey) {
        RoomShape shape = random.nextBoolean() ? RoomShape.LONG_WITH_SIDE_DOOR : RoomShape.LONG_WITH_END_DOOR;
        return Util.getRandom(PassagePose.allFor(lowerStorey, shape), random);
    }
}
