package dev.oskrrr.backrooms.features.layers;

import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

public final class Layers {
    public static final int OVERWORLD = 0;
    public static final int FIRST_LAYER = 1;

    private static final int TICKS_BETWEEN_UNLOAD_CHECKS = 20;

    private Layers() {
    }

    public static boolean isLayer(ResourceKey<Level> dimension) {
        return LayerKeys.numberOf(dimension).isPresent();
    }

    public static int numberOf(ServerLevel level) {
        return LayerKeys.numberOf(level.dimension()).orElse(OVERWORLD);
    }

    public static ServerLevel getOrLoad(MinecraftServer server, int layer) {
        if (layer == OVERWORLD) {
            return server.overworld();
        }
        ServerLevel loaded = server.getLevel(LayerKeys.of(layer));
        return loaded != null ? loaded : LayerLoader.load(server, layer);
    }

    public static void loadIfLayer(MinecraftServer server, ResourceKey<Level> dimension) {
        LayerKeys.numberOf(dimension).ifPresent(layer -> getOrLoad(server, layer));
    }

    public static void tick(MinecraftServer server) {
        if (server.getTickCount() % TICKS_BETWEEN_UNLOAD_CHECKS != 0) {
            return;
        }
        List<ServerLevel> abandoned = new ArrayList<>();
        for (ServerLevel level : server.getAllLevels()) {
            if (isLayer(level.dimension()) && LayerLoader.canUnload(level)) {
                abandoned.add(level);
            }
        }
        abandoned.forEach(level -> LayerLoader.unload(server, level));
    }
}
