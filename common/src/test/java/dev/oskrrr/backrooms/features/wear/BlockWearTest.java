package dev.oskrrr.backrooms.features.wear;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BlockWearTest {
    private static final long SEED = 12345;
    private static final int GROUND = 63;

    @BeforeAll
    static void startMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static Wear layer(int layer) {
        return new Wear(SEED, 0, layer);
    }

    private static StructureBlockInfo block(int x, int height, int z, Block block) {
        return new StructureBlockInfo(new BlockPos(x, GROUND + height, z), block.defaultBlockState(), null);
    }

    private static List<StructureBlockInfo> cube() {
        List<StructureBlockInfo> cube = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(0, 1, 0, 15, 20, 15)) {
            cube.add(block(pos.getX(), pos.getY(), pos.getZ(), pos.getY() % 2 == 0 ? Blocks.OAK_LOG : Blocks.STONE_BRICKS));
        }
        return cube;
    }

    private static int heightAt(int layer) {
        return BlockWear.of(layer(layer), cube()).flatten(_ -> GROUND).blocks().keySet().stream()
                .max(Comparator.comparingInt(BlockPos::getY)).orElseThrow().getY() - GROUND;
    }

    private static long changedAt(int layer) {
        Map<BlockPos, BlockState> before = cube().stream().collect(Collectors.toMap(StructureBlockInfo::pos, StructureBlockInfo::state));
        Map<BlockPos, WornBlock> after = BlockWear.of(layer(layer), cube()).drift((_, _) -> true).spread().turn().blocks();
        return before.entrySet().stream().filter(entry -> after.get(entry.getKey()) == null || after.get(entry.getKey()).state() != entry.getValue()).count();
    }

    @Test
    void buildingsGetLowerWithEveryLayerButKeepTheirFirstRow() {
        assertEquals(20, heightAt(1));
        assertTrue(heightAt(100) < 17 && heightAt(100) > 12);
        assertTrue(heightAt(300) < 10 && heightAt(300) > 5);
        assertEquals(1, heightAt(5000));
    }

    @Test
    void whatIsInTheGroundStaysThere() {
        List<StructureBlockInfo> cellar = List.of(block(3, -5, 3, Blocks.BRICKS), block(3, 0, 3, Blocks.BRICKS));
        assertEquals(cellar.stream().map(StructureBlockInfo::pos).collect(Collectors.toSet()),
                BlockWear.of(layer(900), cellar).flatten(_ -> GROUND).blocks().keySet());
    }

    @Test
    void aChestIsNotCrushedByTheBlocksAroundIt() {
        CompoundTag loot = new CompoundTag();
        loot.putString("id", "minecraft:chest");
        loot.putInt("y", GROUND + 2);
        StructureBlockInfo chest = new StructureBlockInfo(new BlockPos(3, GROUND + 2, 3), Blocks.CHEST.defaultBlockState(), loot);
        List<StructureBlockInfo> column = List.of(block(3, 1, 3, Blocks.OAK_PLANKS), chest, block(3, 3, 3, Blocks.OAK_PLANKS));
        List<StructureBlockInfo> placed = BlockWear.of(layer(5000), column).flatten(_ -> GROUND).placed();
        assertEquals(1, placed.size());
        assertTrue(placed.getFirst().state().is(Blocks.CHEST));
        assertEquals(GROUND + 1, placed.getFirst().nbt().getIntOr("y", 0));
    }

    @Test
    void aDoorWithoutItsOtherHalfDisappears() {
        BlockState lower = Blocks.OAK_DOOR.defaultBlockState();
        List<StructureBlockInfo> door = List.of(
                new StructureBlockInfo(new BlockPos(3, GROUND + 1, 3), lower, null),
                new StructureBlockInfo(new BlockPos(3, GROUND + 2, 3), lower.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER), null));
        assertEquals(2, BlockWear.of(layer(1), door).flatten(_ -> GROUND).blocks().size());
        assertEquals(0, BlockWear.of(layer(5000), door).flatten(_ -> GROUND).blocks().size());
    }

    @Test
    void changesAreRareAtFirstAndCommonDeepDown() {
        int all = cube().size();
        assertTrue(changedAt(1) < all * 0.02);
        assertTrue(changedAt(100) > all * 0.1);
        assertTrue(changedAt(300) > changedAt(100) * 1.5);
    }

    @Test
    void blocksStayInTheirChunk() {
        BlockWear worn = BlockWear.of(layer(1000), cube()).drift((_, _) -> true);
        assertEquals(cube().size(), worn.blocks().size());
        assertTrue(worn.blocks().keySet().stream().allMatch(pos -> ChunkPos.containing(pos).equals(ChunkPos.containing(BlockPos.ZERO))));
        assertNotEquals(0, worn.blocks().entrySet().stream().filter(entry -> !entry.getKey().equals(entry.getValue().origin())).count());
    }

    @Test
    void whatNeedsSupportKeepsIt() {
        List<StructureBlockInfo> field = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(0, 1, 0, 15, 3, 15)) {
            field.add(block(pos.getX(), pos.getY(), pos.getZ(), List.of(Blocks.STONE, Blocks.FARMLAND, Blocks.WHEAT).get(pos.getY() - 1)));
        }
        Map<BlockPos, WornBlock> after = BlockWear.of(layer(1000), field).drift((_, _) -> true).spread().turn().blocks();
        for (BlockPos pos : BlockPos.betweenClosed(0, GROUND + 2, 0, 15, GROUND + 2, 15)) {
            assertTrue(after.get(pos).state().is(Blocks.FARMLAND));
            assertTrue(after.get(pos.above()).state().is(Blocks.WHEAT));
        }
    }

    @Test
    void aStemStaysOnItsFieldAndKeepsPointingAtItsFruit() {
        BlockState stem = Blocks.ATTACHED_MELON_STEM.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST);
        List<StructureBlockInfo> field = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(0, 0, 0, 15, 0, 15)) {
            boolean isStem = pos.getX() % 2 == 0;
            field.add(block(pos.getX(), 1, pos.getZ(), isStem ? Blocks.FARMLAND : Blocks.DIRT));
            field.add(isStem
                    ? new StructureBlockInfo(new BlockPos(pos.getX(), GROUND + 2, pos.getZ()), stem, null)
                    : block(pos.getX(), 2, pos.getZ(), Blocks.MELON));
        }
        Map<BlockPos, WornBlock> after = BlockWear.of(layer(1000), field).drift((_, _) -> true).spread().turn().blocks();
        for (BlockPos pos : BlockPos.betweenClosed(0, GROUND + 1, 0, 15, GROUND + 1, 15)) {
            if (pos.getX() % 2 == 0) {
                assertTrue(after.get(pos).state().is(Blocks.FARMLAND));
                assertEquals(stem, after.get(pos.above()).state());
            }
        }
    }

    @Test
    void aTorchStaysOnItsWall() {
        BlockState torch = Blocks.WALL_TORCH.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH);
        assertTrue(Support.isGivenFrom(Direction.NORTH, torch));
        assertFalse(Support.isGivenFrom(Direction.DOWN, torch));
        List<StructureBlockInfo> wall = List.of(block(3, 3, 3, Blocks.STONE), new StructureBlockInfo(new BlockPos(3, GROUND + 3, 4), torch, null));
        assertEquals(torch, BlockWear.of(layer(5000), wall).drift((_, _) -> true).turn().blocks().get(new BlockPos(3, GROUND + 3, 4)).state());
    }

    @Test
    void aCopyOfACopyOnlyAddsTheChangesOfTheNewLayers() {
        Wear direct = layer(300);
        Wear first = layer(200);
        Wear second = new Wear(SEED, 200, 300);
        assertEquals(direct.buildingHeightKept(), first.buildingHeightKept() * second.buildingHeightKept(), 1.0E-9);
        for (BlockPos pos : BlockPos.betweenClosed(0, 0, 0, 15, 15, 15)) {
            boolean changesOnTheWay = first.happens(WearKind.TURN, pos.asLong())
                    || second.happens(WearKind.TURN, pos.asLong());
            assertEquals(direct.happens(WearKind.TURN, pos.asLong()), changesOnTheWay);
        }
    }
}
