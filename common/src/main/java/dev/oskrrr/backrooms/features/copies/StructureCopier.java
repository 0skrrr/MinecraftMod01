package dev.oskrrr.backrooms.features.copies;

import dev.oskrrr.backrooms.Constants;
import dev.oskrrr.backrooms.shared.game.WorldFacts;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public final class StructureCopier {
    private static final TagKey<Structure> NOT_COPIED = TagKey.create(Registries.STRUCTURE, Constants.id("not_copied"));
    private static final int REFERENCE_DISTANCE = 8;

    private final RegistryAccess registries;
    private final ChunkGenerator overworldGenerator;
    private final ChunkGeneratorStructureState overworldStructures;
    private final LandWear land;

    public StructureCopier(ServerLevel overworld, LandWear land) {
        this.registries = overworld.registryAccess();
        this.overworldGenerator = overworld.getChunkSource().getGenerator();
        this.overworldStructures = overworld.getChunkSource().getGeneratorState();
        this.land = land;
    }

    public CompletableFuture<ChunkAccess> createStarts(StructureManager structures, ChunkAccess chunk, StructureTemplateManager templates) {
        return OverworldStructures.create(overworldGenerator, overworldStructures, registries, structures, chunk, templates).thenApply(this::changed);
    }

    private ChunkAccess changed(ChunkAccess chunk) {
        Registry<Structure> registry = registries.lookupOrThrow(Registries.STRUCTURE);
        Map<Structure, StructureStart> copied = new HashMap<>(chunk.getAllStarts());
        copied.keySet().removeIf(structure -> registry.wrapAsHolder(structure).is(NOT_COPIED));
        copied.replaceAll((_, start) -> land.moved(start));
        chunk.setAllStarts(copied);
        return chunk;
    }

    public void createReferences(WorldGenLevel level, ChunkAccess chunk) {
        ChunkPos pos = chunk.getPos();
        ChunkPos.rangeClosed(pos, REFERENCE_DISTANCE).forEach(source ->
                level.getChunk(source.x(), source.z()).getAllStarts().values().stream()
                        .filter(start -> WorldFacts.isBuilt(start) && Site.mayReach(start, pos))
                        .forEach(start -> chunk.addReferenceForStructure(start.getStructure(), source.pack())));
    }
}
