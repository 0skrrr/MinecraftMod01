package dev.oskrrr.backrooms.features.builds;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

import java.util.List;

public record CopiedBuild(List<StructureBlockInfo> blocks) {
    public static final CopiedBuild NONE = new CopiedBuild(List.of());

    public static CopiedBuild in(ChunkAccess chunk, ChunkRecord record, HolderLookup.Provider registries) {
        return new CopiedBuild(record.placed().positionsIn(chunk.getPos()).stream()
                .map(pos -> new StructureBlockInfo(pos, chunk.getBlockState(pos), chunk.getBlockEntityNbtForSaving(pos, registries)))
                .toList());
    }

    public void restore(ChunkAccess chunk) {
        for (StructureBlockInfo block : blocks) {
            BlockPos pos = block.pos();
            CompoundTag blockEntity = block.nbt();
            chunk.removeBlockEntity(pos);
            chunk.setBlockState(pos, block.state(), Block.UPDATE_NONE);
            if (blockEntity != null) {
                chunk.setBlockEntityNbt(blockEntity);
            }
        }
    }
}
