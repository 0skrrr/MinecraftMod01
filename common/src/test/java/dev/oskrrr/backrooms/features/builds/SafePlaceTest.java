package dev.oskrrr.backrooms.features.builds;

import dev.oskrrr.backrooms.features.hallways.HallwayGrid;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SafePlaceTest {
    private static final int FLOOR = HallwayGrid.floorY(5);
    private static final double WIDTH = 0.9;
    private static final double HEIGHT = 1.4;

    private final FakeWorld world = new FakeWorld();
    private final Vec3 wanted = new Vec3(8.3, FLOOR + 18, 8.7);

    @BeforeAll
    static void startMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private Optional<Vec3> placeFor(double width, double height, boolean needsWater, boolean floats) {
        return new SafePlace(world, new ChunkPos(0, 0), width, height, needsWater, false, floats).nearestTo(wanted);
    }

    private void fill(int fromY, int toY, Block block) {
        BlockPos.betweenClosed(0, fromY, 0, 15, toY, 15).forEach(pos -> world.blocks.put(pos.immutable(), block.defaultBlockState()));
    }

    @Test
    void staysWhereThereIsAFloor() {
        fill(FLOOR + 17, FLOOR + 17, Blocks.OAK_PLANKS);
        assertEquals(Optional.of(wanted), placeFor(WIDTH, HEIGHT, false, false));
    }

    @Test
    void isSetDownWhereTheGroundIsMissing() {
        fill(FLOOR - 1, FLOOR - 1, Blocks.OAK_PLANKS);
        assertEquals(Optional.of(new Vec3(wanted.x, FLOOR, wanted.z)), placeFor(WIDTH, HEIGHT, false, false));
    }

    @Test
    void feetInsideTheFloorAreLiftedOut() {
        fill(FLOOR - 1, FLOOR - 1, Blocks.OAK_PLANKS);
        fill(FLOOR + 18, FLOOR + 18, Blocks.OAK_PLANKS);
        assertEquals(Optional.of(new Vec3(wanted.x, FLOOR + 19, wanted.z)), placeFor(WIDTH, HEIGHT, false, false));
    }

    @Test
    void isTakenOutOfTheCeiling() {
        fill(FLOOR - 1, FLOOR - 1, Blocks.OAK_PLANKS);
        fill(FLOOR + 11, FLOOR + 20, Blocks.OAK_PLANKS);
        assertEquals(Optional.of(new Vec3(wanted.x, FLOOR, wanted.z)), placeFor(WIDTH, HEIGHT, false, false));
    }

    @Test
    void aCopyThatGrewLooksForARoomThatFits() {
        fill(FLOOR - 1, FLOOR - 1, Blocks.OAK_PLANKS);
        fill(FLOOR + 17, FLOOR + 17, Blocks.OAK_PLANKS);
        fill(FLOOR + 20, FLOOR + 20, Blocks.OAK_PLANKS);
        assertEquals(FLOOR, placeFor(WIDTH, 2 * HEIGHT + 1, false, false).orElseThrow().y);
    }

    @Test
    void avoidsLava() {
        fill(FLOOR - 1, FLOOR - 1, Blocks.OAK_PLANKS);
        fill(FLOOR, FLOOR, Blocks.LAVA);
        BlockPos island = new BlockPos(2, FLOOR, 2);
        world.blocks.put(island, Blocks.STONE.defaultBlockState());
        assertEquals(Optional.of(Vec3.atBottomCenterOf(island.above())), placeFor(WIDTH, HEIGHT, false, false));
    }

    @Test
    void swimmersNeedWater() {
        fill(FLOOR - 1, FLOOR - 1, Blocks.OAK_PLANKS);
        assertEquals(Optional.empty(), placeFor(WIDTH, HEIGHT, true, false));
        world.blocks.put(BlockPos.containing(wanted), Blocks.WATER.defaultBlockState());
        assertEquals(Optional.of(wanted), placeFor(WIDTH, HEIGHT, true, false));
    }

    @Test
    void floatingMobsNeedNoFloor() {
        assertEquals(Optional.of(wanted), placeFor(WIDTH, HEIGHT, false, true));
    }

    @Test
    void nobodyIsPutIntoSolidMaterial() {
        fill(FLOOR - 1, FLOOR + 21, Blocks.OAK_PLANKS);
        assertEquals(Optional.empty(), placeFor(WIDTH, HEIGHT, false, false));
    }

    private static final class FakeWorld implements CollisionGetter {
        private final Map<BlockPos, BlockState> blocks = new HashMap<>();
        private final WorldBorder border = new WorldBorder();

        @Override
        public WorldBorder getWorldBorder() {
            return border;
        }

        @Override
        public BlockGetter getChunkForCollisions(int chunkX, int chunkZ) {
            return this;
        }

        @Override
        public List<VoxelShape> getEntityCollisions(@Nullable Entity source, AABB box) {
            return List.of();
        }

        @Override
        public @Nullable BlockEntity getBlockEntity(BlockPos pos) {
            return null;
        }

        @Override
        public BlockState getBlockState(BlockPos pos) {
            return blocks.getOrDefault(pos, Blocks.AIR.defaultBlockState());
        }

        @Override
        public FluidState getFluidState(BlockPos pos) {
            return getBlockState(pos).getFluidState();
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
