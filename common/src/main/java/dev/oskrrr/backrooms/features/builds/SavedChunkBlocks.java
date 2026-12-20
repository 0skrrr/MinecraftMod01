package dev.oskrrr.backrooms.features.builds;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

final class SavedChunkBlocks {
    private final Map<Integer, LevelChunkSection> sections = new HashMap<>();
    private final Map<BlockPos, CompoundTag> blockEntities = new HashMap<>();

    SavedChunkBlocks(SerializableChunkData chunk) {
        chunk.sectionData().stream()
                .filter(section -> section.chunkSection() != null)
                .forEach(section -> sections.put(section.y(), section.chunkSection()));
        chunk.blockEntities().forEach(tag -> blockEntities.put(BlockEntity.getPosFromTag(chunk.chunkPos(), tag), tag));
    }

    BlockState stateAt(BlockPos pos) {
        LevelChunkSection section = sections.get(SectionPos.blockToSectionCoord(pos.getY()));
        return section == null ? Blocks.AIR.defaultBlockState() : section.getBlockState(
                SectionPos.sectionRelative(pos.getX()), SectionPos.sectionRelative(pos.getY()), SectionPos.sectionRelative(pos.getZ()));
    }

    @Nullable CompoundTag blockEntityAt(BlockPos pos) {
        return blockEntities.get(pos);
    }
}
