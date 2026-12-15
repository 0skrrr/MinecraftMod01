package dev.oskrrr.backrooms.features.layers;

import dev.oskrrr.backrooms.Constants;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

import java.util.Optional;

public final class Layers {
    public static final int FIRST_LAYER = 1;

    private static final ResourceKey<Level> VOID = ResourceKey.create(Registries.DIMENSION, Constants.id("void"));

    private Layers() {
    }

    public static boolean isLayer(ResourceKey<Level> dimension) {
        return dimension == VOID;
    }

    public static Optional<ServerLevel> find(MinecraftServer server, int layer) {
        return Optional.ofNullable(server.getLevel(VOID));
    }
}
