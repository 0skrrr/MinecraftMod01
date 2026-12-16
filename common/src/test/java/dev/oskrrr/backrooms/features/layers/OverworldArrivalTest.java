package dev.oskrrr.backrooms.features.layers;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.Bootstrap;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.TagLoader;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OverworldArrivalTest {
    private static final int GROUND_Y = 63;
    private static final BlockPos EXIT = new BlockPos(100, 20, -40);

    @BeforeAll
    static void startMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        bindTags(BuiltInRegistries.BLOCK, Map.of());
        bindTags(BuiltInRegistries.FLUID, Map.of(FluidTags.WATER, List.of(BuiltInRegistries.FLUID.wrapAsHolder(Fluids.WATER))));
    }

    private static <T> void bindTags(Registry<T> registry, Map<TagKey<T>, List<Holder<T>>> tags) {
        registry.prepareTagReload(new TagLoader.LoadResult<>(registry.key(), tags)).apply();
    }

    private static Optional<Vec3> arriveOn(Function<BlockPos, Block> groundAt) {
        return OverworldArrival.nearestSafeSpot(new FlatWorld(groundAt), column -> column.atY(GROUND_Y + 1), EXIT);
    }

    private static Function<BlockPos, Block> poolOf(Block danger, int radius) {
        return pos -> distanceFromExit(pos.getX(), pos.getZ()) <= radius ? danger : Blocks.GRASS_BLOCK;
    }

    private static int distanceFromExit(int x, int z) {
        return Math.max(Math.abs(x - EXIT.getX()), Math.abs(z - EXIT.getZ()));
    }

    @Test
    void safeGroundIsUsedExactlyWhereThePlayerComesUp() {
        assertEquals(Optional.of(Vec3.atBottomCenterOf(EXIT.atY(GROUND_Y + 1))), arriveOn(_ -> Blocks.GRASS_BLOCK));
    }

    @Test
    void dangerousGroundMovesThePlayerToItsEdge() {
        for (Block danger : List.of(Blocks.LAVA, Blocks.MAGMA_BLOCK, Blocks.CACTUS, Blocks.AIR)) {
            Vec3 arrival = arriveOn(poolOf(danger, 3)).orElseThrow();
            BlockPos ground = BlockPos.containing(arrival).below();
            assertEquals(4, distanceFromExit(ground.getX(), ground.getZ()), danger::toString);
            assertEquals(GROUND_Y, ground.getY());
        }
    }

    @Test
    void waterIsSafeEnoughToArriveOn() {
        assertEquals(Optional.of(Vec3.atBottomCenterOf(EXIT.atY(GROUND_Y + 1))), arriveOn(_ -> Blocks.WATER));
    }

    @Test
    void groundLowerThanAFullBlockIsStoodOnDirectly() {
        assertEquals(GROUND_Y + 0.5, arriveOn(_ -> Blocks.OAK_SLAB).orElseThrow().y);
    }

    @Test
    void nothingIsFoundWhereThereIsOnlyDanger() {
        assertTrue(arriveOn(_ -> Blocks.LAVA).isEmpty());
        assertTrue(arriveOn(_ -> Blocks.AIR).isEmpty());
        assertTrue(arriveOn(poolOf(Blocks.LAVA, OverworldArrival.SEARCH_RADIUS)).isEmpty());
        assertTrue(arriveOn(poolOf(Blocks.LAVA, OverworldArrival.SEARCH_RADIUS - 1)).isPresent());
    }

    private record FlatWorld(Function<BlockPos, Block> groundAt) implements CollisionGetter {
        @Override
        public BlockState getBlockState(BlockPos pos) {
            return (pos.getY() == GROUND_Y ? groundAt.apply(pos) : Blocks.AIR).defaultBlockState();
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
        public WorldBorder getWorldBorder() {
            return new WorldBorder();
        }

        @Override
        public BlockGetter getChunkForCollisions(int chunkX, int chunkZ) {
            return this;
        }

        @Override
        public List<VoxelShape> getEntityCollisions(Entity source, AABB area) {
            return List.of();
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
