package dev.oskrrr.backrooms.features.hallways;

import dev.oskrrr.backrooms.shared.game.VanillaThings;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

import java.util.List;

final class DropShaft {
    static final String ENTRANCE = "drop_entrance";
    static final String LANDING = "drop_landing";
    static final Vec3i SIZE = new Vec3i(7, HallwayGrid.STOREY_HEIGHT + HallwayGrid.ROOM_HEIGHT, 15);

    private static final int EAST_EDGE = SIZE.getX() - 1;
    private static final int SOUTH_EDGE = SIZE.getZ() - 1;
    private static final int SHAFT_NORTH = 9;
    private static final int SHAFT_SOUTH = 13;
    private static final int UPPER_FLOOR = HallwayGrid.STOREY_HEIGHT;
    private static final int TORCH_HEIGHT = 4;
    private static final int TORCH_Z = 6;

    private DropShaft() {
    }

    static List<StructureBlockInfo> entrance() {
        return BlockPos.betweenClosedStream(BlockPos.ZERO, BlockPos.ZERO.offset(SIZE).offset(-1, -1, -1))
                .map(pos -> new StructureBlockInfo(pos.immutable(), entranceBlock(pos), null))
                .toList();
    }

    static List<StructureBlockInfo> landing() {
        return BlockPos.betweenClosedStream(BlockPos.ZERO, BlockPos.ZERO.offset(SIZE).offset(-1, -1, -1))
                .map(pos -> new StructureBlockInfo(pos.immutable(), landingBlock(pos), null))
                .toList();
    }

    private static BlockState entranceBlock(BlockPos pos) {
        if (isInShaft(pos)) {
            return pos.getY() == 0 ? VanillaThings.BLACK_CONCRETE.defaultBlockState() : Blocks.AIR.defaultBlockState();
        }
        if (pos.getY() < UPPER_FLOOR) {
            return Blocks.DARK_OAK_PLANKS.defaultBlockState();
        }
        if (pos.getY() == UPPER_FLOOR) {
            return Blocks.BIRCH_PLANKS.defaultBlockState();
        }
        return pos.getY() == UPPER_FLOOR + 1 && pos.getZ() >= SHAFT_NORTH ? railing(pos) : torchOrAir(pos, UPPER_FLOOR);
    }

    private static BlockState landingBlock(BlockPos pos) {
        if (pos.getY() == 0) {
            return Blocks.BIRCH_PLANKS.defaultBlockState();
        }
        if (pos.getY() < HallwayGrid.ROOM_HEIGHT) {
            return pos.getY() == 1 && isInShaft(pos) ? VanillaThings.RED_CARPET.defaultBlockState() : torchOrAir(pos, 0);
        }
        if (isInShaft(pos)) {
            return pos.getY() == SIZE.getY() - 1 ? VanillaThings.BLACK_CONCRETE.defaultBlockState() : Blocks.AIR.defaultBlockState();
        }
        return pos.getY() == UPPER_FLOOR ? Blocks.BIRCH_PLANKS.defaultBlockState() : Blocks.DARK_OAK_PLANKS.defaultBlockState();
    }

    private static boolean isInShaft(BlockPos pos) {
        return pos.getX() > 0 && pos.getX() < EAST_EDGE && pos.getZ() >= SHAFT_NORTH && pos.getZ() <= SHAFT_SOUTH;
    }

    private static BlockState railing(BlockPos pos) {
        boolean isOnSide = pos.getX() == 0 || pos.getX() == EAST_EDGE;
        boolean isOnEnd = pos.getZ() == SOUTH_EDGE;
        return Blocks.DARK_OAK_FENCE.defaultBlockState()
                .setValue(FenceBlock.NORTH, isOnSide)
                .setValue(FenceBlock.SOUTH, isOnSide && !isOnEnd)
                .setValue(FenceBlock.WEST, isOnEnd && pos.getX() > 0)
                .setValue(FenceBlock.EAST, isOnEnd && pos.getX() < EAST_EDGE);
    }

    private static BlockState torchOrAir(BlockPos pos, int floor) {
        boolean isTorchSpot = pos.getY() == floor + TORCH_HEIGHT && pos.getZ() == TORCH_Z;
        if (isTorchSpot && pos.getX() == 0) {
            return Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, Direction.EAST);
        }
        if (isTorchSpot && pos.getX() == EAST_EDGE) {
            return Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, Direction.WEST);
        }
        return Blocks.AIR.defaultBlockState();
    }
}
