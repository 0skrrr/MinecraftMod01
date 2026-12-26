package dev.oskrrr.backrooms.shared.game;

import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.CommonColors;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.ServerLevelData;

import java.util.List;
import java.util.concurrent.Executor;

public final class WorldFacts {
    private static final boolean ADVANCES_WORLD_TIME = false;

    private WorldFacts() {
    }

    public static Fluid sourceOf(Fluid fluid) {
        return fluid;
    }

    public static boolean isBuilt(StructureStart start) {
        return !start.getPieces().isEmpty();
    }

    public static int colourOf(DyeColor dye) {
        return CommonColors.TEXTURE_TINT_COLORS.pick(dye);
    }

    public static ServerLevel createLevel(
            MinecraftServer server, Executor executor, LevelStorageSource.LevelStorageAccess storage, ServerLevelData data, ResourceKey<Level> key, LevelStem stem) {
        return new ServerLevel(server, executor, storage, data, key, stem, List.of(), ADVANCES_WORLD_TIME);
    }
}
