package dev.oskrrr.backrooms.features.builds;

import dev.oskrrr.backrooms.features.layers.LayerKeys;
import dev.oskrrr.backrooms.features.layers.Layers;
import dev.oskrrr.backrooms.mixin.builds.ChunkMapAccessor;
import dev.oskrrr.backrooms.mixin.builds.EntitySectionManagerAccessor;
import dev.oskrrr.backrooms.mixin.builds.EntityStorageAccessor;
import dev.oskrrr.backrooms.mixin.layers.MinecraftServerAccessor;
import dev.oskrrr.backrooms.mixin.layers.ServerLevelAccessor;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;
import net.minecraft.world.level.chunk.storage.SimpleRegionStorage;
import net.minecraft.world.level.entity.EntitySection;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import net.minecraft.world.level.storage.LevelStorageSource.LevelStorageAccess;
import net.minecraft.world.level.storage.TagValueOutput;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

record SourceWorld(ServerLevel layer, int number) {
    private static final int UNKNOWN_DATA_VERSION = -1;
    private static final String SAVED_ENTITIES = "Entities";

    Optional<SerializableChunkData> chunkAt(ChunkPos chunk) {
        ServerLevel source = level();
        if (source == null) {
            return readUnloaded(SavedPart.BLOCKS, chunk).map(this::parse);
        }
        ChunkMap chunks = source.getChunkSource().chunkMap;
        return findInMemory((ChunkMapAccessor) chunks, chunk)
                .map(loaded -> SerializableChunkData.copyOf(source, loaded))
                .or(() -> readFrom(chunks, chunk).map(this::parse));
    }

    List<CompoundTag> entitiesIn(ChunkPos chunk) {
        ServerLevel source = level();
        if (source == null) {
            return savedEntities(readUnloaded(SavedPart.ENTITIES, chunk)).toList();
        }
        PersistentEntitySectionManager<Entity> manager = ((ServerLevelAccessor) source).backrooms$entityManager();
        EntitySectionManagerAccessor<Entity> internals = entityInternals(manager);
        List<CompoundTag> loaded = internals.backrooms$sections().getExistingSectionsInChunk(chunk.pack())
                .flatMap(EntitySection::getEntities)
                .filter(Entity::shouldBeSaved)
                .flatMap(entity -> save(entity).stream())
                .toList();
        if (manager.areEntitiesLoaded(chunk.pack())) {
            return loaded;
        }
        SimpleRegionStorage storage = ((EntityStorageAccessor) internals.backrooms$storage()).backrooms$regions();
        return Stream.concat(loaded.stream(), savedEntities(readFrom(storage, chunk))).toList();
    }

    private @Nullable ServerLevel level() {
        return layer.getServer().getLevel(dimension());
    }

    private ResourceKey<Level> dimension() {
        return number == Layers.OVERWORLD ? Level.OVERWORLD : LayerKeys.of(number);
    }

    private SerializableChunkData parse(CompoundTag tag) {
        return SerializableChunkData.parse(layer, layer.palettedContainerFactory(), tag);
    }

    private Optional<CompoundTag> readUnloaded(SavedPart part, ChunkPos chunk) {
        MinecraftServer server = layer.getServer();
        LevelStorageAccess world = ((MinecraftServerAccessor) server).backrooms$storageSource();
        RegionStorageInfo info = new RegionStorageInfo(world.getLevelId(), dimension(), part.name);
        try (SimpleRegionStorage storage = new SimpleRegionStorage(
                info, world.getDimensionPath(dimension()).resolve(part.folder), server.getFixerUpper(), server.forceSynchronousWrites(), part.type)) {
            return readFrom(storage, chunk);
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    private static Optional<ChunkAccess> findInMemory(ChunkMapAccessor chunks, ChunkPos chunk) {
        ChunkHolder visible = chunks.backrooms$visibleChunks().get(chunk.pack());
        ChunkHolder holder = visible != null ? visible : chunks.backrooms$unloadingChunks().get(chunk.pack());
        return Optional.ofNullable(holder)
                .map(ChunkHolder::getLatestChunk)
                .map(loaded -> loaded instanceof ImposterProtoChunk imposter ? imposter.getWrapped() : loaded);
    }

    private static Optional<CompoundTag> readFrom(SimpleRegionStorage storage, ChunkPos chunk) {
        return storage.read(chunk).join().map(tag -> storage.upgradeChunkTag(tag, UNKNOWN_DATA_VERSION));
    }

    private static Stream<CompoundTag> savedEntities(Optional<CompoundTag> chunk) {
        return chunk.stream().flatMap(tag -> tag.getListOrEmpty(SAVED_ENTITIES).compoundStream());
    }

    private static Optional<CompoundTag> save(Entity entity) {
        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, entity.registryAccess());
        return entity.save(output) ? Optional.of(output.buildResult()) : Optional.empty();
    }

    @SuppressWarnings("unchecked")
    private static EntitySectionManagerAccessor<Entity> entityInternals(PersistentEntitySectionManager<Entity> manager) {
        return (EntitySectionManagerAccessor<Entity>) manager;
    }

    private enum SavedPart {
        BLOCKS("chunk", "region", DataFixTypes.CHUNK),
        ENTITIES("entities", "entities", DataFixTypes.ENTITY_CHUNK);

        private final String name;
        private final String folder;
        private final DataFixTypes type;

        SavedPart(String name, String folder, DataFixTypes type) {
            this.name = name;
            this.folder = folder;
            this.type = type;
        }
    }
}
