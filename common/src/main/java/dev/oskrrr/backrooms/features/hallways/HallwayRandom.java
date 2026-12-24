package dev.oskrrr.backrooms.features.hallways;

import it.unimi.dsi.fastutil.HashCommon;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.SingleThreadedRandomSource;

enum HallwayRandom {
    STOREY,
    CROSSING_WEST,
    CROSSING_NORTH,
    PASSAGE_SOURCE,
    PASSAGE,
    INVENTION,
    INVENTED_CREATURE;

    RandomSource at(long seed, int layer, int x, int storey, int z) {
        long hash = HashCommon.murmurHash3(seed + ordinal());
        for (int coordinate : new int[]{layer, x, storey, z}) {
            hash = HashCommon.murmurHash3(hash + coordinate);
        }
        return new SingleThreadedRandomSource(hash);
    }
}
