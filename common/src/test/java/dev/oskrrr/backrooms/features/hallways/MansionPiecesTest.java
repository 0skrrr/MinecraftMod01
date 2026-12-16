package dev.oskrrr.backrooms.features.hallways;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MansionPiecesTest {
    private static final int WALL = 1;

    @BeforeAll
    static void startMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static StructureTemplate load(String piece) throws IOException {
        try (InputStream file = StructureTemplate.class.getResourceAsStream("/data/minecraft/structure/woodland_mansion/" + piece + ".nbt")) {
            assertNotNull(file, piece);
            CompoundTag content = NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap());
            StructureTemplate template = new StructureTemplate();
            template.load(BuiltInRegistries.BLOCK, content);
            return template;
        }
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
