package dev.oskrrr.backrooms.features.wear;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import org.joml.Matrix3f;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.Optional;

public record Crookedness(Matrix3f shape) {
    private static final float MIDDLE = 0.5F;
    private static final double LARGEST_TILT = 45.0;
    private static final int LAYER_WITH_LARGEST_TILT = 300;
    private static final double LARGEST_SIZE = 2.0;
    private static final double LARGEST_SOLID_SIZE = 1.5;

    public static Optional<Crookedness> at(Wear wear, BlockPos pos, boolean mustFillItsPlace) {
        if (!wear.happens(WearKind.CROOKED, pos.asLong())) {
            return Optional.empty();
        }
        RandomSource random = wear.randomAt(WearKind.CROOKED, pos.asLong());
        double depth = Math.min(1.0, (double) wear.toLayer() / LAYER_WITH_LARGEST_TILT);
        Matrix3f tilt = tilt(random, depth);
        double size = mustFillItsPlace
                ? sizeThatFillsABlock(tilt) * Math.pow(LARGEST_SOLID_SIZE, random.nextDouble() * depth)
                : Math.pow(LARGEST_SIZE, (random.nextDouble() * 2.0 - 1.0) * depth);
        return Optional.of(new Crookedness(tilt.scale((float) size)));
    }

    public Vector3f bend(Vector3fc corner) {
        return shape.transform(new Vector3f(corner).sub(MIDDLE, MIDDLE, MIDDLE)).add(MIDDLE, MIDDLE, MIDDLE);
    }

    private static Matrix3f tilt(RandomSource random, double depth) {
        Vector3f axis = new Vector3f((float) random.nextGaussian(), (float) random.nextGaussian(), (float) random.nextGaussian());
        double angle = random.nextDouble() * random.nextDouble() * LARGEST_TILT * depth;
        return axis.lengthSquared() < Mth.EPSILON ? new Matrix3f() : new Matrix3f().rotation((float) Math.toRadians(angle), axis.normalize());
    }

    private static double sizeThatFillsABlock(Matrix3f tilt) {
        double largest = 0.0;
        for (int column = 0; column < 3; column++) {
            Vector3f direction = tilt.getColumn(column, new Vector3f());
            largest = Math.max(largest, Math.abs(direction.x) + Math.abs(direction.y) + Math.abs(direction.z));
        }
        return largest;
    }
}
