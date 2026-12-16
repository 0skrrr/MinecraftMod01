package dev.oskrrr.backrooms.features.hallways;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.io.InputStream;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MansionPiecesTest {
    private static final int WALL = 1;
    private static final int CELL_MIDDLE = 3;

    @BeforeAll
    static void startMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static CompoundTag read(String piece) throws IOException {
        try (InputStream file = StructureTemplate.class.getResourceAsStream("/data/minecraft/structure/woodland_mansion/" + piece + ".nbt")) {
            assertNotNull(file, piece);
            return NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap());
        }
    }

    private static StructureTemplate load(String piece) throws IOException {
        StructureTemplate template = new StructureTemplate();
        template.load(BuiltInRegistries.BLOCK, read(piece));
        return template;
    }

    private static BlockState blockAt(CompoundTag piece, BlockPos pos) {
        ListTag palette = piece.getListOrEmpty("palette");
        return piece.getListOrEmpty("blocks").compoundStream()
                .filter(block -> positionOf(block).equals(pos))
                .map(block -> NbtUtils.readBlockState(BuiltInRegistries.BLOCK, palette.getCompoundOrEmpty(block.getIntOr("state", 0))))
                .findFirst()
                .orElseThrow();
    }

    private static BlockPos positionOf(CompoundTag block) {
        ListTag pos = block.getListOrEmpty("pos");
        return new BlockPos(pos.getIntOr(0, 0), pos.getIntOr(1, 0), pos.getIntOr(2, 0));
    }

    private static boolean contains(StructureTemplate template, Block block) {
        return !template.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), block).isEmpty();
    }

    @ParameterizedTest
    @EnumSource(RoomShape.class)
    void everyRoomPieceExistsFitsItsCellsAndIsHarmless(RoomShape shape) throws IOException {
        Set<Block> harmful = Set.of(Blocks.LAVA, Blocks.TNT, Blocks.SPAWNER, Blocks.DIAMOND_BLOCK, Blocks.INFESTED_COBBLESTONE);
        for (String piece : shape.pieces()) {
            StructureTemplate template = load(piece);
            assertEquals(shape.width() * HallwayGrid.CELL_SIZE - WALL, template.getSize().getX(), piece);
            assertEquals(shape.depth() * HallwayGrid.CELL_SIZE - WALL, template.getSize().getZ(), piece);
            assertTrue(template.getSize().getY() <= HallwayGrid.STOREY_HEIGHT, piece);
            for (Block block : harmful) {
                assertTrue(!contains(template, block), () -> piece + " contains " + block);
            }
        }
    }

    @ParameterizedTest
    @EnumSource(RoomShape.class)
    void everyRoomIsOpenBehindItsDoor(RoomShape shape) throws IOException {
        BlockPos doorstep = new BlockPos(shape.door().cell().x(), 0, shape.door().cell().z()).multiply(HallwayGrid.CELL_SIZE)
                .offset(CELL_MIDDLE, 0, CELL_MIDDLE)
                .relative(shape.door().side(), CELL_MIDDLE);
        for (String piece : shape.pieces()) {
            CompoundTag content = read(piece);
            assertFalse(blockAt(content, doorstep.above()).blocksMotion(), piece);
            assertFalse(blockAt(content, doorstep.above(2)).blocksMotion(), piece);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"1x2_c_stairs", "1x2_d_stairs"})
    void staircasesAreExactlyTwoStoreysTall(String piece) throws IOException {
        assertEquals(new Vec3i(7, 2 * HallwayGrid.STOREY_HEIGHT, 15), load(piece).getSize());
    }

    @ParameterizedTest
    @EnumSource(CellPiece.class)
    void everyWallAndFloorPieceExists(CellPiece piece) throws IOException {
        assertTrue(load(piece.piece()).getSize().getY() <= HallwayGrid.STOREY_HEIGHT);
    }

    @Test
    void orientationsMatchHowMinecraftTurnsStructures() {
        int width = 7;
        int depth = 15;
        for (Orientation orientation : Orientation.ALL) {
            BlockPos origin = StructureTemplate.getZeroPositionWithTransform(BlockPos.ZERO, orientation.mirror(), orientation.rotation(), width, depth);
            for (BlockPos pos : BlockPos.betweenClosed(0, 0, 0, width - 1, 0, depth - 1)) {
                BlockPos expected = origin.offset(StructureTemplate.transform(pos, orientation.mirror(), orientation.rotation(), BlockPos.ZERO));
                assertEquals(new CellPos(expected.getX(), expected.getZ()), orientation.apply(pos.getX(), pos.getZ(), width, depth), orientation::toString);
            }
        }
    }

    @Test
    void turningARoomTurnsItsDoorAndItsBlocksTogether() {
        BlockState stairs = Blocks.OAK_STAIRS.defaultBlockState();
        Direction facing = stairs.getValue(StairBlock.FACING);
        for (Orientation orientation : Orientation.ALL) {
            assertEquals(orientation.apply(facing), orientation.apply(stairs).getValue(StairBlock.FACING));
        }
    }
}
