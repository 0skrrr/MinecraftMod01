package dev.oskrrr.backrooms.features.minds;

import net.minecraft.world.level.pathfinder.PathType;

import java.util.List;
import java.util.Set;

public enum Terrain {
    WALLS(List.of(Attitude.AVOIDS), PathType.BLOCKED, PathType.FENCE, PathType.LEAVES),
    DOORS(List.of(Attitude.OPENS, Attitude.REFUSES),
            PathType.WALKABLE_DOOR, PathType.DOOR_OPEN, PathType.DOOR_WOOD_CLOSED, PathType.DOOR_IRON_CLOSED),
    WATER(List.of(Attitude.AVOIDS, Attitude.REFUSES), PathType.WATER, PathType.WATER_BORDER),
    LAVA(List.of(Attitude.AVOIDS, Attitude.REFUSES), PathType.LAVA),
    FIRE(List.of(Attitude.AVOIDS, Attitude.REFUSES), PathType.FIRE, PathType.FIRE_IN_NEIGHBOR),
    THORNS(List.of(Attitude.AVOIDS, Attitude.REFUSES), PathType.DAMAGING, PathType.DAMAGING_IN_NEIGHBOR),
    SNOW(List.of(Attitude.AVOIDS, Attitude.REFUSES), PathType.POWDER_SNOW, PathType.ON_TOP_OF_POWDER_SNOW);

    private final List<Attitude> library;
    private final Set<PathType> pathTypes;

    Terrain(List<Attitude> library, PathType... pathTypes) {
        this.library = library;
        this.pathTypes = Set.of(pathTypes);
    }

    public List<Attitude> library() {
        return library;
    }

    Set<PathType> pathTypes() {
        return pathTypes;
    }
}
