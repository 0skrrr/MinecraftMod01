package dev.oskrrr.backrooms.features.rifts;

import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RiftMomentumTest {
    @Test
    void restoresSpeedThatTheFloorCutShort() {
        assertEquals(new Vec3(0.1, -1.5, 0), RiftMomentum.beforeImpact(new Vec3(0.1, -1.5, 0), new Vec3(0.1, -0.3, 0)));
    }

    @Test
    void keepsTheNewestSpeedWhileAccelerating() {
        assertEquals(new Vec3(0, -1.6, 0), RiftMomentum.beforeImpact(new Vec3(0, -1.5, 0), new Vec3(0, -1.6, 0)));
    }

    @Test
    void ignoresMovementInTheOppositeDirection() {
        assertEquals(new Vec3(0, -0.1, 0), RiftMomentum.beforeImpact(new Vec3(0, 0.4, 0), new Vec3(0, -0.1, 0)));
    }
}
