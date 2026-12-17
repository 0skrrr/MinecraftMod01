package dev.oskrrr.backrooms.features.hallways;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StaircaseTest {
    private static final int MIDDLE = 3;
    private static final BlockPos LOWER_NORTH = new BlockPos(MIDDLE, 1, MIDDLE);
    private static final BlockPos LOWER_SOUTH = new BlockPos(MIDDLE, 1, HallwayGrid.CELL_SIZE + MIDDLE);

    @BeforeAll
    static void startMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void leadsFromTheLowerDoorsToTheUpperDoorsAndBack() {
        assertConnected(Staircase.fromNorth(), LOWER_NORTH, LOWER_SOUTH.above(HallwayGrid.STOREY_HEIGHT));
        assertConnected(Staircase.fromSouth(), LOWER_SOUTH, LOWER_NORTH.above(HallwayGrid.STOREY_HEIGHT));
    }

    @Test
    void bothDirectionsAreMirrorImages() {
        Set<BlockPos> mirrored = new HashSet<>();
        solidBlocks(Staircase.fromNorth()).forEach(pos -> mirrored.add(new BlockPos(pos.getX(), pos.getY(), Staircase.SIZE.getZ() - 1 - pos.getZ())));
        assertEquals(solidBlocks(Staircase.fromSouth()), mirrored);
    }

    private static void assertConnected(List<StructureBlockInfo> staircase, BlockPos bottom, BlockPos top) {
        Set<BlockPos> solid = solidBlocks(staircase);
        assertTrue(walkFrom(bottom, solid).contains(top));
        assertTrue(walkFrom(top, solid).contains(bottom));
    }

    private static Set<BlockPos> solidBlocks(List<StructureBlockInfo> staircase) {
        Map<BlockPos, BlockState> blocks = new HashMap<>();
        staircase.forEach(block -> blocks.put(block.pos(), block.state()));
        Set<BlockPos> solid = new HashSet<>();
        blocks.forEach((pos, state) -> {
            if (state.blocksMotion()) {
                solid.add(pos);
            }
        });
        return solid;
    }

    private static Set<BlockPos> walkFrom(BlockPos start, Set<BlockPos> solid) {
        Set<BlockPos> reached = new HashSet<>(Set.of(start));
        ArrayDeque<BlockPos> queue = new ArrayDeque<>(reached);
        while (!queue.isEmpty()) {
            BlockPos here = queue.remove();
            for (Direction side : Direction.Plane.HORIZONTAL) {
                for (int climb = -1; climb <= 1; climb++) {
                    BlockPos next = here.relative(side).above(climb);
                    if (canStep(here, next, solid) && reached.add(next)) {
                        queue.add(next);
                    }
                }
            }
        }
        return reached;
    }

    private static boolean canStep(BlockPos from, BlockPos to, Set<BlockPos> solid) {
        BlockPos higher = from.getY() > to.getY() ? from : to;
        boolean hasHeadroom = !solid.contains(from.atY(higher.getY() + 1)) && !solid.contains(to.atY(higher.getY() + 1));
        return isInside(to) && solid.contains(to.below()) && !solid.contains(to) && hasHeadroom;
    }

    private static boolean isInside(BlockPos pos) {
        return pos.getX() >= 0 && pos.getX() < Staircase.SIZE.getX() && pos.getZ() >= 0 && pos.getZ() < Staircase.SIZE.getZ();
    }
}
