package dev.oskrrr.backrooms.features.rifts;

import net.minecraft.world.phys.Vec3;

public final class RiftMomentum {
    private RiftMomentum() {
    }

    public static Vec3 beforeImpact(Vec3 previousMovement, Vec3 impactMovement) {
        return new Vec3(
                stronger(previousMovement.x, impactMovement.x),
                stronger(previousMovement.y, impactMovement.y),
                stronger(previousMovement.z, impactMovement.z)
        );
    }

    private static double stronger(double previous, double impact) {
        boolean wasCutShort = previous * impact >= 0 && Math.abs(previous) > Math.abs(impact);
        return wasCutShort ? previous : impact;
    }
}
