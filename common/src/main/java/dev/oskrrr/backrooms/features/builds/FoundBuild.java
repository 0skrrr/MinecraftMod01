package dev.oskrrr.backrooms.features.builds;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

import java.util.List;

public record FoundBuild(List<StructureBlockInfo> blocks, List<CompoundTag> mobs) {
    public List<BlockPos> positions() {
        return blocks.stream().map(StructureBlockInfo::pos).toList();
    }
}
