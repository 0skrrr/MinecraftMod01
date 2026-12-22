package dev.oskrrr.backrooms.features.hallways;

import dev.oskrrr.backrooms.features.copies.OverworldGround;
import dev.oskrrr.backrooms.features.copies.Site;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockState;

final class HallBuilder {
    private static final int OPENING_CENTRE = 4;
    private static final int FIRST_INSIDE = 1;
    private static final int LAST_IN_CELL = HallwayGrid.CELL_SIZE - 1;
    private static final int NO_WALL = HallwayGrid.STOREY_HEIGHT;

    private final ChunkBlocks blocks;
    private final HallwayMap map;
    private final OverworldGround ground;

    HallBuilder(ChunkBlocks blocks, HallwayMap map, OverworldGround ground) {
        this.blocks = blocks;
        this.map = map;
        this.ground = ground;
    }

    void build(Site site, int cellX, int storey, int cellZ) {
        BlockPos origin = HallwayGrid.originOf(cellX, storey, cellZ);
        boolean isTopStorey = storey == site.highestStorey();
        for (BlockPos column : columns()) {
            int groundY = site.groundY(origin.getX() + column.getX(), origin.getZ() + column.getZ());
            int wallFrom = wallStartsAt(column, cellX, storey, cellZ);
            for (int height = 0; height < HallwayGrid.STOREY_HEIGHT; height++) {
                BlockPos pos = origin.offset(column.getX(), height, column.getZ());
                boolean isCeiling = isTopStorey && height >= HallwayGrid.ROOM_HEIGHT;
                if (isCeiling || height >= wallFrom) {
                    blocks.set(pos, Blocks.DARK_OAK_PLANKS.defaultBlockState());
                } else if (pos.getY() <= groundY) {
                    blocks.set(pos, ground(pos, groundY));
                }
            }
        }
    }

    void buildRoom(int cellX, int storey, int cellZ, boolean hasOpenGap) {
        BlockPos origin = HallwayGrid.originOf(cellX, storey, cellZ);
        boolean isClosedWest = map.boundary(cellX, storey, cellZ, Direction.WEST) != Boundary.NONE;
        boolean isClosedNorth = map.boundary(cellX, storey, cellZ, Direction.NORTH) != Boundary.NONE;
        for (BlockPos pos : BlockPos.betweenClosed(0, 0, 0, LAST_IN_CELL, HallwayGrid.STOREY_HEIGHT - 1, LAST_IN_CELL)) {
            boolean isWall = (pos.getX() == 0 && isClosedWest) || (pos.getZ() == 0 && isClosedNorth);
            boolean isFloor = pos.getY() == 0;
            boolean isCeiling = pos.getY() >= HallwayGrid.ROOM_HEIGHT && (isWall || !hasOpenGap);
            if (isFloor || isCeiling) {
                blocks.set(origin.offset(pos), Blocks.DARK_OAK_PLANKS.defaultBlockState());
            }
        }
    }

    void openGapBelow(Site site, int cellX, int storey, int cellZ) {
        BlockPos origin = HallwayGrid.originOf(cellX, storey, cellZ);
        for (BlockPos column : columns()) {
            int groundY = site.groundY(origin.getX() + column.getX(), origin.getZ() + column.getZ());
            if (wallStartsAt(column, cellX, storey, cellZ) == NO_WALL) {
                for (int depth = 1; depth <= HallwayGrid.GAP_HEIGHT; depth++) {
                    BlockPos pos = origin.offset(column.getX(), -depth, column.getZ());
                    blocks.set(pos, pos.getY() <= groundY ? ground(pos, groundY) : Blocks.AIR.defaultBlockState());
                }
            }
        }
    }

    void addLadders(Site site, int cellX, int storey, int cellZ) {
        if (storey <= site.entranceStorey()) {
            return;
        }
        for (Direction side : Direction.Plane.HORIZONTAL) {
            Boundary boundary = map.boundary(cellX, storey, cellZ, side);
            if (boundary == Boundary.DOOR || boundary == Boundary.ARCH) {
                addLadder(site, HallwayGrid.originOf(cellX, storey, cellZ).offset(besideOpening(side)), side);
            }
        }
    }

    private void addLadder(Site site, BlockPos top, Direction side) {
        BlockState ladder = Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, side.getOpposite());
        int groundY = site.groundY(top.getX(), top.getZ());
        if (groundY >= top.getY()) {
            return;
        }
        blocks.set(top.above(), Blocks.AIR.defaultBlockState());
        for (int y = top.getY(); y > groundY; y--) {
            blocks.set(top.atY(y), ladder);
        }
    }

    private int wallStartsAt(BlockPos column, int cellX, int storey, int cellZ) {
        boolean isWestEdge = column.getX() == 0 && !isOpenHall(cellX - 1, storey, cellZ);
        boolean isNorthEdge = column.getZ() == 0 && !isOpenHall(cellX, storey, cellZ - 1);
        if (isWestEdge || isNorthEdge) {
            return HallwayGrid.ROOM_HEIGHT;
        }
        boolean isLoneCorner = column.getX() == 0 && column.getZ() == 0 && !isOpenHall(cellX - 1, storey, cellZ - 1);
        return isLoneCorner ? 0 : NO_WALL;
    }

    private boolean isOpenHall(int cellX, int storey, int cellZ) {
        return map.useOf(cellX, storey, cellZ) == CellUse.HALL;
    }

    private static BlockPos besideOpening(Direction side) {
        return switch (side) {
            case WEST -> new BlockPos(FIRST_INSIDE, 0, OPENING_CENTRE);
            case EAST -> new BlockPos(LAST_IN_CELL, 0, OPENING_CENTRE);
            case NORTH -> new BlockPos(OPENING_CENTRE, 0, FIRST_INSIDE);
            default -> new BlockPos(OPENING_CENTRE, 0, LAST_IN_CELL);
        };
    }

    private BlockState ground(BlockPos pos, int groundY) {
        return ground.coverAt(pos.getX(), groundY, pos.getZ()).stateAt(pos.getY(), groundY);
    }

    private static Iterable<BlockPos> columns() {
        return BlockPos.betweenClosed(0, 0, 0, LAST_IN_CELL, 0, LAST_IN_CELL);
    }
}
