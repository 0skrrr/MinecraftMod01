package dev.oskrrr.backrooms.features.builds;

import dev.oskrrr.backrooms.features.layers.Layers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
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
import java.util.function.Consumer;

public final class PlacementTracker {
    private PlacementTracker() {
    }

    public static boolean isPlaced(Level level, BlockPos pos) {
        return level instanceof ServerLevel serverLevel && isTracked(level)
                && WorldBuilds.of(serverLevel.getServer()).isPlaced(Layers.numberOf(serverLevel), pos);
    }

    public static void onPlaced(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!canStayPlaced(state)) {
            return;
        }
        change(level, index -> {
            index.markPlaced(pos);
            otherHalf(pos, state).ifPresent(index::markPlaced);
        });
    }

    public static void onFireLit(UseOnContext context, BlockPos pos, boolean isLit) {
        boolean isFire = context.getLevel().getBlockState(pos).getBlock() instanceof BaseFireBlock;
        if (isLit && isFire && context.getPlayer() != null) {
            onPlaced(context.getLevel(), pos);
        }
    }

    public static void onChanged(Level level, BlockGetter chunk, BlockPos pos, BlockState newState) {
        boolean mayRemove = !canStayPlaced(newState) || isFluidOrFire(newState);
        if (mayRemove && removesPlacedBlock(chunk.getBlockState(pos), newState) && isPlaced(level, pos)) {
            change(level, index -> index.markRemoved(pos));
        }
    }

    public static void onPushed(Level level, List<BlockPos> placed, Direction direction) {
        if (!placed.isEmpty()) {
            change(level, index -> index.move(placed, direction));
        }
    }

    private static void change(Level level, Consumer<PlacedBlocksIndex> change) {
        if (level instanceof ServerLevel serverLevel && isTracked(level)) {
            WorldBuilds.of(serverLevel.getServer()).change(Layers.numberOf(serverLevel), change);
        }
    }

    private static boolean isTracked(Level level) {
        return level.dimension() == Level.OVERWORLD || Layers.isLayer(level.dimension());
    }

    static boolean canStayPlaced(BlockState state) {
        return !state.isAir() && !isFlowingFluid(state);
    }

    static boolean removesPlacedBlock(BlockState oldState, BlockState newState) {
        if (!canStayPlaced(newState)) {
            return true;
        }
        return isFluidOrFire(newState) && !oldState.is(newState.getBlock());
    }

    private static boolean isFlowingFluid(BlockState state) {
        return state.getBlock() instanceof LiquidBlock && !state.getFluidState().isSource();
    }

    public static boolean isFluidOrFire(BlockState state) {
        return state.getBlock() instanceof LiquidBlock || state.getBlock() instanceof BaseFireBlock;
    }

    public static Optional<BlockPos> otherHalf(BlockPos pos, BlockState state) {
        if (state.getOptionalValue(BlockStateProperties.DOUBLE_BLOCK_HALF).filter(DoubleBlockHalf.LOWER::equals).isPresent()) {
            return Optional.of(pos.above());
        }
        if (state.getOptionalValue(BlockStateProperties.BED_PART).filter(BedPart.FOOT::equals).isPresent()) {
            return Optional.of(pos.relative(state.getValue(BedBlock.FACING)));
        }
        return Optional.empty();
    }
}
