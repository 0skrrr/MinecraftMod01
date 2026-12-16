package dev.oskrrr.backrooms.features.hallways;

import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;

public enum CellPiece {
    CORRIDOR_FLOOR("corridor_floor", Rotation.NONE, new Vec3i(1, 0, 1)),
    CORNER("indoors_wall_2", Rotation.NONE, new Vec3i(0, 0, -7)),
    WEST_WALL("indoors_wall_2", Rotation.NONE, new Vec3i(0, 0, 1)),
    WEST_DOOR("indoors_door_2", Rotation.NONE, new Vec3i(0, 0, 1)),
    WEST_ARCH("carpet_west_2", Rotation.NONE, new Vec3i(0, 0, 0)),
    NORTH_WALL("indoors_wall_2", Rotation.CLOCKWISE_90, new Vec3i(0, 0, 0)),
    NORTH_DOOR("indoors_door_2", Rotation.CLOCKWISE_90, new Vec3i(0, 0, 0)),
    NORTH_ARCH("carpet_south_2", Rotation.NONE, new Vec3i(0, 0, -2)),
    CARPET_TO_NORTH("carpet_north", Rotation.NONE, new Vec3i(2, 1, 1)),
    CARPET_TO_EAST("carpet_east", Rotation.NONE, new Vec3i(6, 1, 2)),
    CARPET_TO_SOUTH("carpet_south_2", Rotation.NONE, new Vec3i(0, 0, 6));

    private final String piece;
    private final Orientation orientation;
    private final Vec3i offset;

    CellPiece(String piece, Rotation rotation, Vec3i offset) {
        this.piece = piece;
        this.orientation = new Orientation(rotation, Mirror.NONE);
        this.offset = offset;
    }

    public String piece() {
        return piece;
    }

    public Orientation orientation() {
        return orientation;
    }

    public Vec3i offset() {
        return offset;
    }
}
