package dev.oskrrr.backrooms.features.rifts;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.stream.IntStream;

public record RiftSeam(BlockPos origin, Direction face, Direction.Axis along, int length) {
    public static final int MIN_LENGTH = 1;
    public static final int MAX_LENGTH = 10;
    public static final double WIDTH = 2.0 / 16.0;

    private static final double WALL_REACH = 0.05;
    private static final double FLOOR_TOLERANCE = 1.0E-4;

    public static final Codec<RiftSeam> CODEC = RecordCodecBuilder.<RiftSeam>create(instance -> instance.group(
            BlockPos.CODEC.fieldOf("origin").forGetter(RiftSeam::origin),
            Direction.CODEC.fieldOf("face").forGetter(RiftSeam::face),
            Direction.Axis.CODEC.fieldOf("along").forGetter(RiftSeam::along),
            Codec.intRange(MIN_LENGTH, MAX_LENGTH).fieldOf("length").forGetter(RiftSeam::length)
    ).apply(instance, RiftSeam::new)).validate(RiftSeam::validate);

    public static final StreamCodec<ByteBuf, RiftSeam> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, RiftSeam::origin,
            Direction.STREAM_CODEC, RiftSeam::face,
            ByteBufCodecs.idMapper(id -> Direction.Axis.VALUES[id], Direction.Axis::ordinal), RiftSeam::along,
            ByteBufCodecs.VAR_INT, RiftSeam::length,
            RiftSeam::new
    );

    public static RiftSeam onFloor(BlockPos openBlock, Direction.Axis along, int length) {
        return new RiftSeam(openBlock, Direction.UP, along, length);
    }

    public static RiftSeam onWall(BlockPos openBlock, Direction face, int length) {
        return new RiftSeam(isPositive(face) ? openBlock : openBlock.relative(face.getOpposite()), face, Direction.Axis.Y, length);
    }

    public RiftSeam withLength(int newLength) {
        return new RiftSeam(origin, face, along, newLength);
    }

    public RiftSeam startingOneBlockEarlier() {
        return new RiftSeam(origin.relative(along, -1), face, along, length);
    }

    public boolean isHorizontal() {
        return face == Direction.UP;
    }

    public Direction.Axis across() {
        return switch (along) {
            case X -> face.getAxis() == Direction.Axis.Y ? Direction.Axis.Z : Direction.Axis.Y;
            case Y -> face.getAxis() == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X;
            case Z -> face.getAxis() == Direction.Axis.Y ? Direction.Axis.X : Direction.Axis.Y;
        };
    }

    public AABB strip() {
        Vec3 start = Vec3.atLowerCornerOf(origin);
        Vec3 halfWidth = unit(across()).scale(WIDTH / 2);
        return new AABB(start.subtract(halfWidth), start.add(halfWidth).add(unit(along).scale(length)));
    }

    public double distanceTo(Vec3 position) {
        return Math.sqrt(strip().distanceToSqr(position));
    }

    public BlockPos firstOpenBlock() {
        return isPositive(face) ? origin : origin.relative(face);
    }

    public List<BlockPos> openBlocks() {
        return blocksBeside(isPositive(face) ? 0 : -1);
    }

    public List<BlockPos> supportingBlocks() {
        return blocksBeside(isPositive(face) ? -1 : 0);
    }

    public List<Vec3> viewPoints(double distanceFromSurface) {
        Vec3 start = Vec3.atLowerCornerOf(origin).add(face.getUnitVec3().scale(distanceFromSurface));
        return IntStream.rangeClosed(0, length)
                .mapToObj(step -> start.add(unit(along).scale(step)))
                .toList();
    }

    public boolean isEnteredBy(AABB bodyBefore, Vec3 movement) {
        return isHorizontal() ? isFallenInto(bodyBefore, movement) : isWalkedInto(bodyBefore, movement);
    }

    private boolean isFallenInto(AABB bodyBefore, Vec3 movement) {
        double surface = origin.getY();
        double heightAbove = bodyBefore.minY - surface;
        boolean startsAbove = heightAbove > FLOOR_TOLERANCE;
        boolean reachesSurface = heightAbove + movement.y <= FLOOR_TOLERANCE;
        if (!startsAbove || !reachesSurface) {
            return false;
        }
        double progressAtSurface = Math.min(1.0, heightAbove / -movement.y);
        AABB bodyAtSurface = bodyBefore.move(movement.scale(progressAtSurface));
        AABB strip = strip();
        return bodyAtSurface.minX < strip.maxX && bodyAtSurface.maxX > strip.minX
                && bodyAtSurface.minZ < strip.maxZ && bodyAtSurface.maxZ > strip.minZ;
    }

    private boolean isWalkedInto(AABB bodyBefore, Vec3 movement) {
        Vec3 reach = unit(face.getAxis()).scale(WALL_REACH);
        AABB touchZone = strip()
                .inflate(reach.x, reach.y, reach.z)
                .inflate(bodyBefore.getXsize() / 2, bodyBefore.getYsize() / 2, bodyBefore.getZsize() / 2);
        Vec3 from = bodyBefore.getCenter();
        Vec3 to = from.add(movement);
        return touchZone.contains(to) || touchZone.clip(from, to).isPresent();
    }

    private List<BlockPos> blocksBeside(int depth) {
        BlockPos upperSide = origin.relative(face.getAxis(), depth);
        BlockPos lowerSide = upperSide.relative(across(), -1);
        return IntStream.range(0, length)
                .boxed()
                .flatMap(step -> List.of(lowerSide.relative(along, step), upperSide.relative(along, step)).stream())
                .toList();
    }

    private static DataResult<RiftSeam> validate(RiftSeam seam) {
        boolean floor = seam.face == Direction.UP && seam.along.isHorizontal();
        boolean wall = seam.face.getAxis().isHorizontal() && seam.along == Direction.Axis.Y;
        return floor || wall
                ? DataResult.success(seam)
                : DataResult.error(() -> "A rift cannot run along " + seam.along + " on a " + seam.face + " face");
    }

    private static boolean isPositive(Direction direction) {
        return direction.getAxisDirection() == Direction.AxisDirection.POSITIVE;
    }

    private static Vec3 unit(Direction.Axis axis) {
        return axis.getPositive().getUnitVec3();
    }
}
