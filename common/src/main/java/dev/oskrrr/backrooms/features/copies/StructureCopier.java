package dev.oskrrr.backrooms.features.copies;

import dev.oskrrr.backrooms.Constants;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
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

public final class StructureCopier {
    private static final TagKey<Structure> NOT_COPIED = TagKey.create(Registries.STRUCTURE, Constants.id("not_copied"));
    private static final int REFERENCE_DISTANCE = 8;

    private final ChunkGenerator overworldGenerator;
    private final ChunkGeneratorStructureState overworldStructures;

    public StructureCopier(ServerLevel overworld) {
        this.overworldGenerator = overworld.getChunkSource().getGenerator();
        this.overworldStructures = overworld.getChunkSource().getGeneratorState();
    }

    public void createStarts(RegistryAccess registries, StructureManager structures, ChunkAccess chunk, StructureTemplateManager templates) {
        overworldGenerator.createStructures(registries, overworldStructures, structures, chunk, templates, Level.OVERWORLD);
        Registry<Structure> registry = registries.lookupOrThrow(Registries.STRUCTURE);
        Map<Structure, StructureStart> copied = new HashMap<>(chunk.getAllStarts());
        if (copied.keySet().removeIf(structure -> registry.wrapAsHolder(structure).is(NOT_COPIED))) {
            chunk.setAllStarts(copied);
        }
    }

    public void createReferences(WorldGenLevel level, StructureManager structures, ChunkAccess chunk) {
        ChunkPos pos = chunk.getPos();
        ChunkPos.rangeClosed(pos, REFERENCE_DISTANCE).forEach(source ->
                level.getChunk(source.x(), source.z()).getAllStarts().values().stream()
                        .filter(start -> start.isValid() && Site.mayReach(start, pos))
                        .forEach(start -> structures.addReferenceForStructure(SectionPos.bottomOf(chunk), start.getStructure(), source.pack(), chunk)));
    }
}
