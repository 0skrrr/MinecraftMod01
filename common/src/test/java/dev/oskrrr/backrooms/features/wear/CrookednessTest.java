package dev.oskrrr.backrooms.features.wear;

import net.minecraft.core.BlockPos;
import org.joml.Matrix3f;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CrookednessTest {
    private static final Iterable<BlockPos> CHUNK = BlockPos.betweenClosed(0, 0, 0, 15, 15, 15);

    private static List<Crookedness> crookedIn(int layer, boolean mustFillItsPlace) {
        Wear wear = new Wear(12345, 0, layer);
        return StreamSupport.stream(CHUNK.spliterator(), false)
                .map(pos -> Crookedness.at(wear, pos, mustFillItsPlace))
                .flatMap(Optional::stream)
                .toList();
    }

    @Test
    void crookedBlocksAreRareAtFirstAndCommonDeepDown() {
        assertTrue(crookedIn(1, false).size() < 20);
        assertTrue(crookedIn(300, false).size() > 800);
        assertEquals(0, crookedIn(0, false).size());
    }

    @Test
    void solidBlocksLeaveNoHoleInTheWall() {
        for (Crookedness crooked : crookedIn(300, true)) {
            Matrix3f back = new Matrix3f(crooked.shape()).invert();
            for (BlockPos corner : BlockPos.betweenClosed(0, 0, 0, 1, 1, 1)) {
                Vector3f inside = back.transform(new Vector3f(corner.getX() - 0.5F, corner.getY() - 0.5F, corner.getZ() - 0.5F));
                assertTrue(inside.absolute().get(inside.maxComponent()) <= 0.5001F);
            }
        }
    }

    @Test
    void looseBlocksAreBetweenHalfAndDoubleSize() {
        List<Double> sizes = crookedIn(300, false).stream().map(crooked -> Math.cbrt(crooked.shape().determinant())).toList();
        assertTrue(sizes.stream().allMatch(size -> size > 0.49 && size < 2.01));
        assertTrue(sizes.stream().anyMatch(size -> size < 0.7) && sizes.stream().anyMatch(size -> size > 1.5));
    }
}
