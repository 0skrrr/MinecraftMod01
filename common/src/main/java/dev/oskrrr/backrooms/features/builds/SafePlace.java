package dev.oskrrr.backrooms.features.builds;

import dev.oskrrr.backrooms.features.hallways.HallwayGrid;
import dev.oskrrr.backrooms.shared.game.WorldFacts;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.Optional;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.Stream;

record SafePlace(CollisionGetter world, ChunkPos chunk, double width, double height, boolean needsWater, boolean isFireproof, boolean floats) {
    private static final double TOUCHING = 1.0E-4;
    private static final double MIDDLE_OF_BLOCK = 0.5;

    Optional<Vec3> nearestTo(Vec3 wanted) {
        return columnsAround(wanted)
                .flatMap(column -> heightsFrom(wanted.y).mapToObj(y -> new Vec3(column.x, y, column.z)))
                .filter(this::isSafe)
                .findFirst();
    }

    private Stream<Vec3> columnsAround(Vec3 wanted) {
        Stream<Vec3> others = IntStream.range(0, SectionPos.SECTION_SIZE * SectionPos.SECTION_SIZE)
                .mapToObj(index -> new Vec3(
                        chunk.getMinBlockX() + index % SectionPos.SECTION_SIZE + MIDDLE_OF_BLOCK, wanted.y,
                        chunk.getMinBlockZ() + index / SectionPos.SECTION_SIZE + MIDDLE_OF_BLOCK))
                .sorted(Comparator.comparingDouble(wanted::distanceToSqr));
        return Stream.concat(Stream.of(wanted), others);
    }

    private static DoubleStream heightsFrom(double wantedY) {
        int storey = Math.clamp(HallwayGrid.storeyAt(wantedY), 0, HallwayGrid.STOREYS - 1);
        int floor = HallwayGrid.floorY(storey);
        int start = Mth.floor(wantedY);
        DoubleStream below = IntStream.iterate(start, y -> y >= floor, y -> y - 1).asDoubleStream();
        DoubleStream above = IntStream.range(start + 3, floor + HallwayGrid.STOREY_HEIGHT).asDoubleStream();
        return DoubleStream.concat(DoubleStream.of(wantedY, start + 1, start + 2), DoubleStream.concat(below, above));
    }

    private boolean isSafe(Vec3 feet) {
        AABB body = AABB.ofSize(feet.add(0.0, height / 2.0, 0.0), width, height, width).deflate(TOUCHING);
        if (!world.noBlockCollision(null, body)) {
            return false;
        }
        Fluid fluid = WorldFacts.sourceOf(world.getFluidState(BlockPos.containing(feet)).getType());
        if (needsWater) {
            return fluid == Fluids.WATER;
        }
        boolean isInLava = fluid == Fluids.LAVA && !isFireproof;
        return !isInLava && (floats || !world.noBlockCollision(null, body.move(0.0, -1.0, 0.0)));
    }
}
