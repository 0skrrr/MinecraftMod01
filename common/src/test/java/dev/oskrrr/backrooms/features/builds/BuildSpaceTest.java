package dev.oskrrr.backrooms.features.builds;

import dev.oskrrr.backrooms.features.hallways.HallwayGrid;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BuildSpaceTest {
    private static final int OVERWORLD = 0;
    private static final int LAYER = 1;
    private static final int FENCE_DISTANCE = 20;
    private static final BlockPos COW = new BlockPos(4, HallwayGrid.floorY(6) + 3, 4);

    private final WorldBuilds builds = new WorldBuilds(List.of());
    private final BuildSpace space = new BuildSpace(builds, LAYER);

    private void place(BlockPos pos) {
        builds.change(OVERWORLD, index -> index.markPlaced(pos));
    }

    @Test
    void mobsBesideABlockBelongToTheBuild() {
        place(COW.east(2));
        assertTrue(space.contains(COW));
    }

    @Test
    void wildMobsDoNot() {
        place(COW.east(FENCE_DISTANCE));
        assertFalse(space.contains(COW));
    }

    @Test
    void mobsInTheMiddleOfAWidePenBelongToTheBuild() {
        place(COW.east(FENCE_DISTANCE));
        place(COW.west(FENCE_DISTANCE).above());
        place(COW.north(FENCE_DISTANCE).below());
        assertFalse(space.contains(COW));
        place(COW.south(FENCE_DISTANCE));
        assertTrue(space.contains(COW));
    }

    @Test
    void everyChunkAWidePenCanReachIsSearched() {
        ChunkPos middle = ChunkPos.containing(COW);
        assertFalse(space.isNear(middle));
        place(new BlockPos(-BuildSpace.FARTHEST_FENCE, COW.getY(), COW.getZ()));
        assertTrue(space.isNear(middle));
    }
}
