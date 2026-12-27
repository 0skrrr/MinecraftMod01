package dev.oskrrr.backrooms.features.wear;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.DiodeBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.List;

final class Support {
    private static final List<Class<?>> FIRM_BUT_ATTACHED = List.of(
            CarpetBlock.class, DiodeBlock.class, DoorBlock.class, LadderBlock.class, LanternBlock.class, VegetationBlock.class);
    private static final List<Class<?>> STANDING = List.of(DiodeBlock.class, DoorBlock.class, VegetationBlock.class);

    private Support() {
    }

    static boolean isNeededBy(BlockState state) {
        if (state.isSolidRender() || state.isAir()) {
            return false;
        }
        return state.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).isEmpty()
                || FIRM_BUT_ATTACHED.stream().anyMatch(type -> type.isInstance(state.getBlock()));
    }

    static boolean isOnAWall(BlockState state) {
        return state.hasProperty(BlockStateProperties.HORIZONTAL_FACING) && isNeededBy(state) && !isStanding(state);
    }

    static boolean isGivenFrom(Direction side, BlockState state) {
        return isNeededBy(state) && side == sideOf(state);
    }

    private static boolean isStanding(BlockState state) {
        return STANDING.stream().anyMatch(type -> type.isInstance(state.getBlock()));
    }

    private static Direction sideOf(BlockState state) {
        if (isOnAWall(state)) {
            return state.getValue(BlockStateProperties.HORIZONTAL_FACING).getOpposite();
        }
        return state.getValueOrElse(BlockStateProperties.HANGING, false) ? Direction.UP : Direction.DOWN;
    }
}
