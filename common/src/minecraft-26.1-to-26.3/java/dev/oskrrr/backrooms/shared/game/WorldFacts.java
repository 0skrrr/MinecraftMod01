package dev.oskrrr.backrooms.shared.game;

import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.ServerLevelData;

import java.util.List;
import java.util.concurrent.Executor;

public final class WorldFacts {
    private static final boolean IS_DEBUG_WORLD = false;
    private static final boolean ADVANCES_WORLD_TIME = false;

    private WorldFacts() {
    }

    public static Fluid sourceOf(Fluid fluid) {
        return fluid instanceof FlowingFluid flowing ? flowing.getSource() : fluid;
    }

    public static boolean isBuilt(StructureStart start) {
        return start.isValid();
    }

    public static int colourOf(DyeColor dye) {
        return dye.getTextureDiffuseColor();
    }

    public static ServerLevel createLevel(
            MinecraftServer server, Executor executor, LevelStorageSource.LevelStorageAccess storage, ServerLevelData data, ResourceKey<Level> key, LevelStem stem) {
        long seed = BiomeManager.obfuscateSeed(server.getWorldGenSettings().options().seed());
        return new ServerLevel(server, executor, storage, data, key, stem, IS_DEBUG_WORLD, seed, List.of(), ADVANCES_WORLD_TIME);
    }
}
