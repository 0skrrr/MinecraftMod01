package dev.oskrrr.backrooms.features.builds;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import java.util.List;
import java.util.Optional;

public final class PlacementTracker {
    private PlacementTracker() {
    }

    public static boolean isPlaced(Level level, BlockPos pos) {
        return level instanceof ServerLevel serverLevel
                && PlacedBlocksData.in(serverLevel).filter(index -> index.isPlaced(pos)).isPresent();
    }

    public static void onPlaced(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!(level instanceof ServerLevel serverLevel) || leavesNothingPlaced(state)) {
            return;
        }
        PlacedBlocksData.change(serverLevel, index -> {
            index.markPlaced(pos);
            otherHalf(pos, state).ifPresent(index::markPlaced);
        });
    }

    public static void onChanged(Level level, BlockPos pos, BlockState newState) {
        if (leavesNothingPlaced(newState) && isPlaced(level, pos)) {
            PlacedBlocksData.change((ServerLevel) level, index -> index.markRemoved(pos));
        }
    }

    public static void onPushed(Level level, List<BlockPos> placed, Direction direction) {
        if (level instanceof ServerLevel serverLevel && !placed.isEmpty()) {
            PlacedBlocksData.change(serverLevel, index -> index.move(placed, direction));
        }
    }

    static boolean leavesNothingPlaced(BlockState state) {
        return state.isAir() || state.getBlock() instanceof LiquidBlock || state.getBlock() instanceof BaseFireBlock;
    }

    static Optional<BlockPos> otherHalf(BlockPos pos, BlockState state) {
        if (state.getOptionalValue(BlockStateProperties.DOUBLE_BLOCK_HALF).filter(DoubleBlockHalf.LOWER::equals).isPresent()) {
            return Optional.of(pos.above());
        }
        if (state.getOptionalValue(BlockStateProperties.BED_PART).filter(BedPart.FOOT::equals).isPresent()) {
            return Optional.of(pos.relative(state.getValue(BedBlock.FACING)));
        }
        return Optional.empty();
    }
}
