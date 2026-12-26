package dev.oskrrr.backrooms.features.builds;

import dev.oskrrr.backrooms.features.wear.BlockWear;
import dev.oskrrr.backrooms.features.wear.WornBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public record FoundBuild(List<StructureBlockInfo> blocks, Map<BlockPos, BlockPos> origins, List<CompoundTag> mobs) {
    static final FoundBuild NONE = new FoundBuild(List.of(), Map.of(), List.of());

    static FoundBuild of(BlockWear worn, List<CompoundTag> mobs) {
        Map<BlockPos, BlockPos> origins = new HashMap<>();
        for (Map.Entry<BlockPos, WornBlock> block : worn.blocks().entrySet()) {
            origins.put(block.getKey(), block.getValue().origin());
        }
        return new FoundBuild(worn.placed(), origins, mobs);
    }

    public List<BlockPos> positions() {
        return List.copyOf(origins.keySet());
    }
}
