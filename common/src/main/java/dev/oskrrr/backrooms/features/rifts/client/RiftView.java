package dev.oskrrr.backrooms.features.rifts.client;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

final class RiftView {
    static final double WALL_DEPTH = 3.0;
    private static final double MAX_STRETCH = 64.0;
    private static final double MIN_FACING = 1.0E-4;

    private RiftView() {
    }

    static Vec2 textureAt(Vec3 surfacePoint, Vec3 camera, Direction face, Direction.Axis along, Direction.Axis across) {
        Vec3 sight = surfacePoint.subtract(camera);
        Vec3 normal = face.getUnitVec3();
        double towardsSurface = Math.max(-sight.dot(normal), MIN_FACING);
        double stretch = Math.min(1.0 + WALL_DEPTH / towardsSurface, MAX_STRETCH);
        Vec3 wallPoint = camera.add(sight.scale(stretch));
        return new Vec2((float) wallPoint.get(along), (float) wallPoint.get(across));
    }
}
