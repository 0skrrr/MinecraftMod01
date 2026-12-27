package dev.oskrrr.backrooms.features.wear;

import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

final class Turning {
    private static final Rotation[] TURNS = {Rotation.CLOCKWISE_90, Rotation.CLOCKWISE_180, Rotation.COUNTERCLOCKWISE_90};

    private Turning() {
    }

    static BlockState turn(BlockState state, RandomSource random) {
        Rotation rotation = TURNS[random.nextInt(TURNS.length)];
        boolean isTurnedOver = random.nextBoolean();
        Direction.Axis axis = Direction.Axis.VALUES[random.nextInt(Direction.Axis.VALUES.length)];
        BlockState turned = state.rotate(rotation);
        if (turned.hasProperty(BlockStateProperties.AXIS)) {
            return turned.setValue(BlockStateProperties.AXIS, axis);
        }
        return isTurnedOver ? turnOver(turned) : turned;
    }

    private static BlockState turnOver(BlockState state) {
        if (state.hasProperty(BlockStateProperties.HALF)) {
            return state.setValue(BlockStateProperties.HALF, state.getValue(BlockStateProperties.HALF) == Half.TOP ? Half.BOTTOM : Half.TOP);
        }
        if (state.hasProperty(BlockStateProperties.SLAB_TYPE)) {
            return switch (state.getValue(BlockStateProperties.SLAB_TYPE)) {
                case TOP -> state.setValue(BlockStateProperties.SLAB_TYPE, SlabType.BOTTOM);
                case BOTTOM -> state.setValue(BlockStateProperties.SLAB_TYPE, SlabType.TOP);
                case DOUBLE -> state;
            };
        }
        return state;
    }
}
