package dev.oskrrr.backrooms.features.hallways;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

import java.util.List;
import java.util.stream.Stream;

final class HallwayBuilder {
    private static final int CELLS_PER_CHUNK = SectionPos.SECTION_SIZE / HallwayGrid.CELL_SIZE;
    private static final String BLOCK_ENTITY_CREATED_ON_LOAD = "DUMMY";

    private final ChunkAccess chunk;
    private final PieceLibrary pieces;
    private final SectionBlocks[] sections;

    HallwayBuilder(ChunkAccess chunk, PieceLibrary pieces) {
        this.chunk = chunk;
        this.pieces = pieces;
        this.sections = Stream.generate(SectionBlocks::new).limit(chunk.getSectionsCount()).toArray(SectionBlocks[]::new);
    }

    void build(HallwayPlans plans) {
        fillSlab(chunk.getMinY(), HallwayGrid.floorY(0) - 1, chunk.getMinY());
        fillSlab(HallwayGrid.floorY(HallwayGrid.STOREYS), chunk.getMaxY(), chunk.getMaxY());
        for (int x = 0; x < CELLS_PER_CHUNK; x++) {
            for (int z = 0; z < CELLS_PER_CHUNK; z++) {
                int cellX = HallwayGrid.cellAt(chunk.getPos().getMinBlockX()) + x;
                int cellZ = HallwayGrid.cellAt(chunk.getPos().getMinBlockZ()) + z;
                buildColumn(plans.storeysAt(cellX, cellZ), cellX, cellZ);
            }
        }
        putSectionsIntoChunk();
    }

    private void putSectionsIntoChunk() {
        LevelChunkSection[] chunkSections = chunk.getSections();
        for (int index = 0; index < chunkSections.length; index++) {
            chunkSections[index] = new LevelChunkSection(sections[index].pack(), chunkSections[index].getBiomes());
        }
    }

    private void fillSlab(int minY, int maxY, int unbreakableY) {
        BlockPos min = new BlockPos(chunk.getPos().getMinBlockX(), minY, chunk.getPos().getMinBlockZ());
        BlockPos max = new BlockPos(chunk.getPos().getMaxBlockX(), maxY, chunk.getPos().getMaxBlockZ());
        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            setBlock(pos, (pos.getY() == unbreakableY ? Blocks.BEDROCK : Blocks.DARK_OAK_PLANKS).defaultBlockState());
        }
    }

    private void buildColumn(StoreyPlan[] storeys, int cellX, int cellZ) {
        CellPos cell = new CellPos(HallwayGrid.withinRegion(cellX), HallwayGrid.withinRegion(cellZ));
        for (int storey = 0; storey < storeys.length; storey++) {
            BlockPos origin = new BlockPos(HallwayGrid.firstBlockOf(cellX), HallwayGrid.floorY(storey), HallwayGrid.firstBlockOf(cellZ));
            fillGap(storeys[storey], cell, origin);
            buildCell(storeys[storey], cell, origin);
        }
    }

    private void fillGap(StoreyPlan plan, CellPos cell, BlockPos origin) {
        boolean isOpen = !plan.isCorridor(cell) && plan.roomAt(cell).isOpenAbove();
        int firstOpenX = plan.boundary(cell, Direction.WEST) == Boundary.NONE ? 0 : 1;
        int firstOpenZ = plan.boundary(cell, Direction.NORTH) == Boundary.NONE ? 0 : 1;
        int lastInCell = HallwayGrid.CELL_SIZE - 1;
        for (BlockPos pos : BlockPos.betweenClosed(0, HallwayGrid.ROOM_HEIGHT, 0, lastInCell, HallwayGrid.STOREY_HEIGHT - 1, lastInCell)) {
            if (!isOpen || pos.getX() < firstOpenX || pos.getZ() < firstOpenZ) {
                setBlock(origin.offset(pos), Blocks.DARK_OAK_PLANKS.defaultBlockState());
            }
        }
    }

    private void buildCell(StoreyPlan plan, CellPos cell, BlockPos origin) {
        if (plan.isCorridor(cell)) {
            buildCorridor(plan, cell, origin);
        } else {
            Room room = plan.roomAt(cell);
            CellPos offset = cell.minus(room.footprint().corner());
            place(pieces.get(room).inCell(offset.x(), room.storeyInPiece(), offset.z()), origin);
        }
        buildBoundary(plan.boundary(cell, Direction.WEST), origin, CellPiece.WEST_WALL, CellPiece.WEST_DOOR, CellPiece.WEST_ARCH);
        buildBoundary(plan.boundary(cell, Direction.NORTH), origin, CellPiece.NORTH_WALL, CellPiece.NORTH_DOOR, CellPiece.NORTH_ARCH);
    }

    private void buildCorridor(StoreyPlan plan, CellPos cell, BlockPos origin) {
        place(CellPiece.CORRIDOR_FLOOR, origin);
        if (plan.boundary(cell, Direction.NORTH) == Boundary.ARCH) {
            place(CellPiece.CARPET_TO_NORTH, origin);
        }
        if (plan.boundary(cell, Direction.EAST) == Boundary.ARCH) {
            place(CellPiece.CARPET_TO_EAST, origin);
        }
        if (plan.boundary(cell, Direction.SOUTH) == Boundary.ARCH) {
            place(CellPiece.CARPET_TO_SOUTH, origin);
        }
    }

    private void buildBoundary(Boundary boundary, BlockPos origin, CellPiece wall, CellPiece door, CellPiece arch) {
        switch (boundary) {
            case WALL -> place(wall, origin);
            case DOOR -> place(door, origin);
            case ARCH -> place(arch, origin);
            case NONE -> {
                return;
            }
        }
        place(CellPiece.CORNER, origin);
    }

    private void place(CellPiece piece, BlockPos origin) {
        place(pieces.get(piece).inCell(0, 0, 0), origin);
    }

    private void place(List<StructureBlockInfo> blocks, BlockPos origin) {
        for (StructureBlockInfo block : blocks) {
            BlockPos pos = origin.offset(block.pos());
            setBlock(pos, block.state());
            if (block.state().hasBlockEntity()) {
                chunk.setBlockEntityNbt(blockEntityAt(pos, block.nbt()));
            }
        }
    }

    private void setBlock(BlockPos pos, BlockState state) {
        sections[chunk.getSectionIndex(pos.getY())].set(
                SectionPos.sectionRelative(pos.getX()),
                SectionPos.sectionRelative(pos.getY()),
                SectionPos.sectionRelative(pos.getZ()),
                state);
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
