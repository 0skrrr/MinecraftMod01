package dev.oskrrr.backrooms.features.hallways;

import com.google.common.collect.Maps;
import dev.oskrrr.backrooms.features.wear.WornPiece;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class PieceBlocks {
    private static final WornPiece NOTHING = WornPiece.of(List.of());
    public static final PieceBlocks EMPTY = new PieceBlocks(Map.of());

    private final Map<Vec3i, List<StructureBlockInfo>> blocksByCell;
    private final Map<Vec3i, WornPiece> piecesByCell;

    private PieceBlocks(Map<Vec3i, List<StructureBlockInfo>> blocksByCell) {
        this.blocksByCell = blocksByCell;
        this.piecesByCell = Map.copyOf(Maps.transformValues(blocksByCell, WornPiece::of));
    }

    public static PieceBlocks arrange(List<StructureBlockInfo> blocks, Vec3i size, Orientation orientation, Vec3i offset) {
        Map<Vec3i, List<StructureBlockInfo>> blocksByCell = new HashMap<>();
        for (StructureBlockInfo block : blocks) {
            if (isPlaced(block.state())) {
                CellPos turned = orientation.apply(block.pos().getX(), block.pos().getZ(), size.getX(), size.getZ());
                BlockPos pos = new BlockPos(turned.x(), block.pos().getY(), turned.z()).offset(offset);
                blocksByCell.computeIfAbsent(cellOf(pos), _ -> new ArrayList<>())
                        .add(new StructureBlockInfo(withinCell(pos), orientation.apply(block.state()), block.nbt()));
            }
        }
        return new PieceBlocks(blocksByCell);
    }

    public List<StructureBlockInfo> inCell(int x, int storey, int z) {
        return blocksByCell.getOrDefault(new Vec3i(x, storey, z), List.of());
    }

    WornPiece pieceIn(int x, int storey, int z) {
        return piecesByCell.getOrDefault(new Vec3i(x, storey, z), NOTHING);
    }

    private static boolean isPlaced(BlockState state) {
        return !state.isAir() && !state.is(Blocks.STRUCTURE_BLOCK) && !state.is(Blocks.STRUCTURE_VOID);
    }

    private static Vec3i cellOf(BlockPos pos) {
        return new Vec3i(
                HallwayGrid.cellAt(pos.getX()),
                Math.floorDiv(pos.getY(), HallwayGrid.STOREY_HEIGHT),
                HallwayGrid.cellAt(pos.getZ()));
    }

    private static BlockPos withinCell(BlockPos pos) {
        return new BlockPos(
                Math.floorMod(pos.getX(), HallwayGrid.CELL_SIZE),
                Math.floorMod(pos.getY(), HallwayGrid.STOREY_HEIGHT),
                Math.floorMod(pos.getZ(), HallwayGrid.CELL_SIZE));
    }
}
