package dev.oskrrr.backrooms.features.copies;

import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

import java.util.concurrent.CompletableFuture;

final class OverworldStructures {
    private OverworldStructures() {
    }

    static CompletableFuture<ChunkAccess> create(
            ChunkGenerator generator, ChunkGeneratorStructureState state, RegistryAccess registries,
            StructureManager structures, ChunkAccess chunk, StructureTemplateManager templates) {
        generator.createStructures(registries, state, structures, chunk, templates, Level.OVERWORLD);
        return CompletableFuture.completedFuture(chunk);
    }
}
