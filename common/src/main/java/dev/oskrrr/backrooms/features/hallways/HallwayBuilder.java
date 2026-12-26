package dev.oskrrr.backrooms.features.hallways;

import dev.oskrrr.backrooms.features.builds.CopiedMobs;
import dev.oskrrr.backrooms.features.copies.OverworldGround;
import dev.oskrrr.backrooms.features.copies.Site;
import dev.oskrrr.backrooms.features.wear.BlockWear;
import dev.oskrrr.backrooms.features.wear.Wear;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

import java.util.List;

final class HallwayBuilder {
    private static final int CELLS_PER_CHUNK = SectionPos.SECTION_SIZE / HallwayGrid.CELL_SIZE;
    private static final int LAST_IN_CELL = HallwayGrid.CELL_SIZE - 1;

    private final ChunkAccess chunk;
    private final PieceLibrary pieces;
    private final HallwayMap map;
    private final ChunkBlocks blocks;
    private final HallBuilder halls;
    private final CellTest openGaps;
    private final HallwayFinds finds;
    private final Wear wear;

    HallwayBuilder(ChunkAccess chunk, PieceLibrary pieces, HallwayMap map, OverworldGround ground, CellTest openGaps, HallwayFinds finds, Wear wear) {
        this.chunk = chunk;
        this.pieces = pieces;
        this.map = map;
        this.blocks = new ChunkBlocks(chunk);
        this.halls = new HallBuilder(blocks, map, ground);
        this.openGaps = openGaps;
        this.finds = finds;
        this.wear = wear;
    }

    void build(List<StructureBlockInfo> copiedBlocks) {
        fillSlab(chunk.getMinY(), HallwayGrid.floorY(0) - 1, chunk.getMinY());
        fillSlab(HallwayGrid.floorY(HallwayGrid.STOREYS), chunk.getMaxY(), chunk.getMaxY());
        for (int x = 0; x < CELLS_PER_CHUNK; x++) {
            for (int z = 0; z < CELLS_PER_CHUNK; z++) {
                int cellX = HallwayGrid.cellAt(chunk.getPos().getMinBlockX()) + x;
                int cellZ = HallwayGrid.cellAt(chunk.getPos().getMinBlockZ()) + z;
                for (int storey = 0; storey < HallwayGrid.STOREYS; storey++) {
                    buildCell(cellX, storey, cellZ);
                }
            }
        }
        blocks.place(copiedBlocks, BlockPos.ZERO);
        blocks.putIntoChunk();
    }

    private void fillSlab(int minY, int maxY, int unbreakableY) {
        BlockPos min = new BlockPos(chunk.getPos().getMinBlockX(), minY, chunk.getPos().getMinBlockZ());
        BlockPos max = new BlockPos(chunk.getPos().getMaxBlockX(), maxY, chunk.getPos().getMaxBlockZ());
        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            blocks.set(pos, (pos.getY() == unbreakableY ? Blocks.BEDROCK : Blocks.DARK_OAK_PLANKS).defaultBlockState());
        }
    }

    private void buildCell(int cellX, int storey, int cellZ) {
        BlockPos origin = HallwayGrid.originOf(cellX, storey, cellZ);
        CellUse use = map.useOf(cellX, storey, cellZ);
        switch (use) {
            case HALLWAY -> buildHallway(cellX, storey, cellZ, origin);
            case HALL -> buildHall(cellX, storey, cellZ);
            case SOLID -> fillWithPlanks(origin, 0);
        }
        buildBoundary(map.boundary(cellX, storey, cellZ, Direction.WEST), origin, CellPiece.WEST_WALL, CellPiece.WEST_DOOR, CellPiece.WEST_ARCH);
        buildBoundary(map.boundary(cellX, storey, cellZ, Direction.NORTH), origin, CellPiece.NORTH_WALL, CellPiece.NORTH_DOOR, CellPiece.NORTH_ARCH);
        if (use == CellUse.HALL) {
            map.hallAt(cellX, storey, cellZ).ifPresent(site -> halls.addLadders(site, cellX, storey, cellZ));
        }
        if (use == CellUse.HALLWAY && hasQuietCorners(cellX, storey, cellZ)) {
            finds.in(cellX, storey, cellZ).filter(find -> isFree(origin.offset(find.pos()))).ifPresent(find -> blocks.place(List.of(find), origin));
            finds.creatureIn(cellX, storey, cellZ).ifPresent(creature -> CopiedMobs.addTo(chunk, List.of(creature)));
        }
    }

    private boolean hasQuietCorners(int cellX, int storey, int cellZ) {
        StoreyPlan plan = map.planAt(cellX, storey, cellZ);
        CellPos cell = HallwayMap.withinRegion(cellX, cellZ);
        return plan.isCorridor(cell) || RoomShape.isOrdinary(plan.roomAt(cell).piece());
    }

    private boolean isFree(BlockPos pos) {
        return blocks.get(pos).isAir() && blocks.get(pos.below()).isSolidRender();
    }

    private void buildHall(int cellX, int storey, int cellZ) {
        map.hallAt(cellX, storey, cellZ).ifPresentOrElse(
                site -> buildSiteHall(site, cellX, storey, cellZ),
                () -> halls.buildRoom(cellX, storey, cellZ, openGaps.matches(cellX, storey, cellZ)));
    }

    private void buildSiteHall(Site site, int cellX, int storey, int cellZ) {
        halls.build(site, cellX, storey, cellZ);
        if (storey > 0 && !site.isHall(cellX, storey - 1, cellZ)) {
            halls.openGapBelow(site, cellX, storey, cellZ);
        }
    }

    private void buildHallway(int cellX, int storey, int cellZ, BlockPos origin) {
        StoreyPlan plan = map.planAt(cellX, storey, cellZ);
        CellPos cell = HallwayMap.withinRegion(cellX, cellZ);
        fillGap(plan, cell, origin);
        if (plan.isCorridor(cell)) {
            buildCorridor(cellX, storey, cellZ, origin);
        } else {
            Room room = plan.roomAt(cell);
            CellPos offset = cell.minus(room.footprint().corner());
            List<StructureBlockInfo> piece = pieces.get(room).inCell(offset.x(), room.storeyInPiece(), offset.z());
            if (RoomShape.isOrdinary(room.piece())) {
                placeWorn(piece, origin);
            } else {
                blocks.place(piece, origin);
            }
        }
    }

    private void fillGap(StoreyPlan plan, CellPos cell, BlockPos origin) {
        boolean isOpen = !plan.isCorridor(cell) && plan.roomAt(cell).isOpenAbove();
        if (!isOpen) {
            fillWithPlanks(origin, HallwayGrid.ROOM_HEIGHT);
            return;
        }
        int firstOpenX = plan.boundary(cell, Direction.WEST) == Boundary.NONE ? 0 : 1;
        int firstOpenZ = plan.boundary(cell, Direction.NORTH) == Boundary.NONE ? 0 : 1;
        for (BlockPos pos : BlockPos.betweenClosed(0, HallwayGrid.ROOM_HEIGHT, 0, LAST_IN_CELL, HallwayGrid.STOREY_HEIGHT - 1, LAST_IN_CELL)) {
            if (pos.getX() < firstOpenX || pos.getZ() < firstOpenZ) {
                blocks.set(origin.offset(pos), Blocks.DARK_OAK_PLANKS.defaultBlockState());
            }
        }
    }

    private void fillWithPlanks(BlockPos origin, int fromHeight) {
        for (BlockPos pos : BlockPos.betweenClosed(0, fromHeight, 0, LAST_IN_CELL, HallwayGrid.STOREY_HEIGHT - 1, LAST_IN_CELL)) {
            blocks.set(origin.offset(pos), Blocks.DARK_OAK_PLANKS.defaultBlockState());
        }
    }

    private void buildCorridor(int cellX, int storey, int cellZ, BlockPos origin) {
        place(CellPiece.CORRIDOR_FLOOR, origin);
        if (map.boundary(cellX, storey, cellZ, Direction.NORTH) == Boundary.ARCH) {
            place(CellPiece.CARPET_TO_NORTH, origin);
        }
        if (map.boundary(cellX, storey, cellZ, Direction.EAST) == Boundary.ARCH) {
            place(CellPiece.CARPET_TO_EAST, origin);
        }
        if (map.boundary(cellX, storey, cellZ, Direction.SOUTH) == Boundary.ARCH) {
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
        placeWorn(pieces.get(piece).inCell(0, 0, 0), origin);
    }

    private void placeWorn(List<StructureBlockInfo> piece, BlockPos origin) {
        List<StructureBlockInfo> moved = piece.stream().map(block -> new StructureBlockInfo(origin.offset(block.pos()), block.state(), block.nbt())).toList();
        blocks.place(BlockWear.of(wear, moved).drift((_, _) -> false).spread().turn().placed(), BlockPos.ZERO);
    }
}
