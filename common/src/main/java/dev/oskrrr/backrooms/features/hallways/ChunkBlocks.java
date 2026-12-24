package dev.oskrrr.backrooms.features.hallways;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

import java.util.List;
import java.util.stream.Stream;

final class ChunkBlocks {
    private static final String BLOCK_ENTITY_CREATED_ON_LOAD = "DUMMY";

    private final ChunkAccess chunk;
    private final SectionBlocks[] sections;

    ChunkBlocks(ChunkAccess chunk) {
        this.chunk = chunk;
        this.sections = Stream.generate(SectionBlocks::new).limit(chunk.getSectionsCount()).toArray(SectionBlocks[]::new);
    }

    void set(BlockPos pos, BlockState state) {
        sections[chunk.getSectionIndex(pos.getY())].set(
                SectionPos.sectionRelative(pos.getX()),
                SectionPos.sectionRelative(pos.getY()),
                SectionPos.sectionRelative(pos.getZ()),
                state);
    }

    BlockState get(BlockPos pos) {
        return sections[chunk.getSectionIndex(pos.getY())].get(
                SectionPos.sectionRelative(pos.getX()),
                SectionPos.sectionRelative(pos.getY()),
                SectionPos.sectionRelative(pos.getZ()));
    }

    void place(List<StructureBlockInfo> blocks, BlockPos origin) {
        for (StructureBlockInfo block : blocks) {
            BlockPos pos = origin.offset(block.pos());
            set(pos, block.state());
            if (block.state().hasBlockEntity()) {
                chunk.setBlockEntityNbt(blockEntityAt(pos, block.nbt()));
            }
        }
    }

    void putIntoChunk() {
        LevelChunkSection[] chunkSections = chunk.getSections();
        for (int index = 0; index < chunkSections.length; index++) {
            chunkSections[index] = new LevelChunkSection(sections[index].pack(), chunkSections[index].getBiomes());
        }
    }

    private static CompoundTag blockEntityAt(BlockPos pos, CompoundTag content) {
        CompoundTag blockEntity = content == null ? new CompoundTag() : content.copy();
        if (!blockEntity.contains("id")) {
            blockEntity.putString("id", BLOCK_ENTITY_CREATED_ON_LOAD);
        }
        blockEntity.putInt("x", pos.getX());
        blockEntity.putInt("y", pos.getY());
        blockEntity.putInt("z", pos.getZ());
        return blockEntity;
    }
}
