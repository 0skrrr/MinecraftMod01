package dev.oskrrr.backrooms.features.rifts;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RiftSiteFinderTest {
    private static final int ATTEMPTS = 50;
    private static final int GROUND = 63;
    private static final int CLIFF_DISTANCE = 5;
    private static final BlockPos SPOT = new BlockPos(0, GROUND + 4, 0);

    @BeforeAll
    static void startMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void openFieldUnderTheSkyGetsAFloorRift() {
        List<Optional<RiftSeam>> found = attemptsIn(world(pos -> pos.getY() <= GROUND, Blocks.AIR));

        assertTrue(found.stream().allMatch(seam -> seam.filter(RiftSeam::isHorizontal).isPresent()));
        assertTrue(found.stream().allMatch(seam -> seam.orElseThrow().origin().getY() == GROUND + 1));
    }

    @Test
    void seaFloorGetsARift() {
        List<Optional<RiftSeam>> found = attemptsIn(world(pos -> pos.getY() <= GROUND, Blocks.WATER));

        assertTrue(found.stream().allMatch(Optional::isPresent));
    }

    @ParameterizedTest
    @EnumSource(names = {"NORTH", "SOUTH", "WEST", "EAST"})
    void cliffOnAnySideGetsAWallRiftWithoutAFloor(Direction towardsCliff) {
        List<Optional<RiftSeam>> found = attemptsIn(world(pos -> isInCliff(pos, towardsCliff), Blocks.AIR));

        assertTrue(found.stream().allMatch(seam -> seam.isPresent() && seam.get().face() == towardsCliff.getOpposite()));
    }

    @Test
    void floorAndWallAreBothUsedWhereBothFit() {
        List<Optional<RiftSeam>> found = attemptsIn(
                world(pos -> pos.getY() <= GROUND || isInCliff(pos, Direction.EAST), Blocks.AIR));

        assertTrue(found.stream().anyMatch(seam -> seam.orElseThrow().isHorizontal()));
        assertTrue(found.stream().anyMatch(seam -> !seam.orElseThrow().isHorizontal()));
    }

    @Test
    void emptySkyAndSolidRockGetNothing() {
        List<Optional<RiftSeam>> nothing = IntStream.range(0, ATTEMPTS).mapToObj(_ -> Optional.<RiftSeam>empty()).toList();

        assertEquals(nothing, attemptsIn(world(_ -> false, Blocks.AIR)));
        assertEquals(nothing, attemptsIn(world(_ -> true, Blocks.AIR)));
    }

    private static boolean isInCliff(BlockPos pos, Direction towardsCliff) {
        return pos.get(towardsCliff.getAxis()) * towardsCliff.getAxisDirection().getStep() >= CLIFF_DISTANCE;
    }

    private static List<Optional<RiftSeam>> attemptsIn(BlockGetter world) {
        return IntStream.range(0, ATTEMPTS)
                .mapToObj(seed -> RiftSiteFinder.fitNear(world, SPOT, RandomSource.create(seed)))
                .toList();
    }

    private static BlockGetter world(Predicate<BlockPos> isSolid, Block openBlock) {
        return new SketchedWorld(pos -> (isSolid.test(pos) ? Blocks.STONE : openBlock).defaultBlockState());
    }

    private record SketchedWorld(Function<BlockPos, BlockState> blocks) implements BlockGetter {
        @Override
        public BlockState getBlockState(BlockPos pos) {
            return blocks.apply(pos);
        }

        @Override
        public FluidState getFluidState(BlockPos pos) {
            return getBlockState(pos).getFluidState();
        }

        @Override
        public BlockEntity getBlockEntity(BlockPos pos) {
            return null;
        }

        @Override
        public int getHeight() {
            return 384;
        }

        @Override
        public int getMinY() {
            return -64;
        }
    }
}
