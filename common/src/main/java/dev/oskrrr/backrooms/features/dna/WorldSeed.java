package dev.oskrrr.backrooms.features.dna;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.BiomeManager;

public final class WorldSeed {
    private static volatile long receivedSeed;

    private WorldSeed() {
    }

    public static long hashedSeedOf(Level level) {
        return level instanceof ServerLevel serverLevel ? BiomeManager.obfuscateSeed(serverLevel.getSeed()) : receivedSeed;
    }

    public static void receive(WorldSeedPayload payload) {
        receivedSeed = payload.hashedSeed();
    }
}
