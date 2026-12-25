package dev.oskrrr.backrooms.features.layers;

import dev.oskrrr.backrooms.Constants;
import dev.oskrrr.backrooms.features.hallways.HallwayGenerator;
import dev.oskrrr.backrooms.mixin.layers.MinecraftServerAccessor;
import dev.oskrrr.backrooms.mixin.layers.ServerLevelAccessor;
import dev.oskrrr.backrooms.shared.game.ServerGame;
import dev.oskrrr.backrooms.shared.services.Services;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.TicketStorage;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.storage.DerivedLevelData;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

final class LayerLoader {
    private static final ResourceKey<DimensionType> LAYER_TYPE = ResourceKey.create(Registries.DIMENSION_TYPE, Constants.id("void"));
    private static final ResourceKey<Biome> LAYER_BIOME = ResourceKey.create(Registries.BIOME, Constants.id("void"));
    private static final int IDLE_TICKS_BEFORE_UNLOAD = 100;

    private LayerLoader() {
    }

    static ServerLevel load(MinecraftServer server, int layer) {
        ServerLevel level = create(server, layer);
        level.noSave = server.overworld().noSave;
        level.getWorldBorder().setAbsoluteMaxSize(server.getAbsoluteMaxWorldSize());
        server.getPlayerList().addWorldborderListener(level);
        level.setSpawnSettings(level.isSpawningMonsters());

        ((MinecraftServerAccessor) server).backrooms$levels().put(level.dimension(), level);
        Services.LEVEL_EVENTS.afterLoad(server, level);
        Optional.ofNullable(level.getDataStorage().get(TicketStorage.TYPE)).ifPresent(TicketStorage::activateAllDeactivatedTickets);
        return level;
    }

    static boolean canUnload(ServerLevel level) {
        return level.players().isEmpty()
                && ((ServerLevelAccessor) level).backrooms$emptyTime() > IDLE_TICKS_BEFORE_UNLOAD
                && !level.noSave
                && !level.getChunkSource().chunkMap.hasWork();
    }

    static void unload(MinecraftServer server, ServerLevel level) {
        level.save(null, true, false);
        Services.LEVEL_EVENTS.beforeUnload(server, level);
        ((MinecraftServerAccessor) server).backrooms$levels().remove(level.dimension());
        Services.LEVEL_EVENTS.afterUnload(server);
        try {
            level.close();
        } catch (IOException exception) {
            Constants.LOG.error("Could not close {}", level.dimension().identifier(), exception);
        }
    }

    private static ServerLevel create(MinecraftServer server, int layer) {
        MinecraftServerAccessor internals = (MinecraftServerAccessor) server;
        long seed = server.getWorldGenSettings().options().seed();
        boolean isDebugWorld = false;
        boolean advancesWorldTime = false;
        HallwayGenerator generator = hallwayGenerator(server, layer);
        ServerLevel level = new ServerLevel(
                server,
                internals.backrooms$executor(),
                internals.backrooms$storageSource(),
                new DerivedLevelData(server.getWorldData(), server.getWorldData().overworldData()),
                LayerKeys.of(layer),
                new LevelStem(server.registryAccess().getOrThrow(LAYER_TYPE), generator),
                isDebugWorld,
                BiomeManager.obfuscateSeed(seed),
                List.of(),
                advancesWorldTime
        );
        generator.startGeneratingFor(level);
        return level;
    }

    private static HallwayGenerator hallwayGenerator(MinecraftServer server, int layer) {
        Holder<Biome> biome = server.registryAccess().getOrThrow(LAYER_BIOME);
        return new HallwayGenerator(biome, ServerGame.templatesOf(server), server.overworld(), layer);
    }
}
