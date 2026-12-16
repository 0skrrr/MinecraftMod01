package dev.oskrrr.backrooms.features.hallways;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public record Orientation(Rotation rotation, Mirror mirror) {
    public static final Orientation UNCHANGED = new Orientation(Rotation.NONE, Mirror.NONE);
    public static final List<Orientation> ALL = Arrays.stream(Rotation.values())
            .flatMap(rotation -> Stream.of(Mirror.NONE, Mirror.LEFT_RIGHT).map(mirror -> new Orientation(rotation, mirror)))
            .toList();

    public CellPos apply(int x, int z, int width, int depth) {
        int mirroredZ = mirror == Mirror.LEFT_RIGHT ? depth - 1 - z : z;
        return switch (rotation) {
            case NONE -> new CellPos(x, mirroredZ);
            case CLOCKWISE_90 -> new CellPos(depth - 1 - mirroredZ, x);
            case CLOCKWISE_180 -> new CellPos(width - 1 - x, depth - 1 - mirroredZ);
            case COUNTERCLOCKWISE_90 -> new CellPos(mirroredZ, width - 1 - x);
        };
    }

    public Direction apply(Direction direction) {
        return rotation.rotate(mirror.mirror(direction));
    }

    public BlockState apply(BlockState state) {
        return state.mirror(mirror).rotate(rotation);
    }
}
