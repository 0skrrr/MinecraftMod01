package dev.oskrrr.backrooms.features.layers;

import dev.oskrrr.backrooms.Constants;
import dev.oskrrr.backrooms.mixin.layers.MinecraftServerAccessor;
import dev.oskrrr.backrooms.mixin.layers.ServerLevelAccessor;
import dev.oskrrr.backrooms.shared.services.Services;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.TicketStorage;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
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
        boolean isDebugWorld = false;
        boolean advancesWorldTime = false;
        return new ServerLevel(
                server,
                internals.backrooms$executor(),
                internals.backrooms$storageSource(),
                new DerivedLevelData(server.getWorldData(), server.getWorldData().overworldData()),
                LayerKeys.of(layer),
                emptyStem(server),
                isDebugWorld,
                BiomeManager.obfuscateSeed(server.getWorldGenSettings().options().seed()),
                List.of(),
                advancesWorldTime
        );
    }

    private static LevelStem emptyStem(MinecraftServer server) {
        Holder<DimensionType> type = server.registryAccess().getOrThrow(LAYER_TYPE);
        Holder<Biome> biome = server.registryAccess().getOrThrow(LAYER_BIOME);
        FlatLevelGeneratorSettings nothing = new FlatLevelGeneratorSettings(Optional.of(HolderSet.empty()), biome, List.of());
        return new LevelStem(type, new FlatLevelSource(nothing));
    }
}
