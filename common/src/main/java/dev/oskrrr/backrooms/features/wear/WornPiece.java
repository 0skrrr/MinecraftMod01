package dev.oskrrr.backrooms.features.wear;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

import java.util.Collection;
import java.util.List;

public record WornPiece(List<BlockPos> order, WornGrid blocks) {
    public static WornPiece of(Collection<StructureBlockInfo> original) {
        return withMargin(original, 0);
    }

    static WornPiece withMargin(Collection<StructureBlockInfo> original, int margin) {
        List<BlockPos> order = original.stream().map(StructureBlockInfo::pos).toList();
        WornGrid blocks = WornGrid.covering(order, margin);
        original.forEach(block -> blocks.set(block.pos(), new WornBlock(block.pos(), block.state(), block.nbt())));
        return new WornPiece(order, blocks);
    }
}
