package dev.oskrrr.backrooms.features.hallways;

import dev.oskrrr.backrooms.Constants;
import dev.oskrrr.backrooms.mixin.hallways.StructureTemplateAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class PieceLibrary {
    private static final String MANSION_FOLDER = "woodland_mansion/";
    private static final Vec3i ROOM_OFFSET = new Vec3i(1, 0, 1);

    private final StructureTemplateManager templates;
    private final Map<CellPiece, PieceBlocks> cellPieces = new ConcurrentHashMap<>();
    private final Map<RoomKey, PieceBlocks> rooms = new ConcurrentHashMap<>();

    public PieceLibrary(StructureTemplateManager templates) {
        this.templates = templates;
    }

    public PieceBlocks get(CellPiece piece) {
        return cellPieces.computeIfAbsent(piece, this::loadCellPiece);
    }

    public PieceBlocks get(Room room) {
        return rooms.computeIfAbsent(new RoomKey(room.piece(), room.footprint().orientation()), this::loadRoom);
    }

    private PieceBlocks loadCellPiece(CellPiece piece) {
        return loadTemplate(piece.piece())
                .map(template -> PieceBlocks.arrange(blocksOf(template), template.getSize(), piece.orientation(), piece.offset()))
                .orElse(PieceBlocks.EMPTY);
    }

    private PieceBlocks loadRoom(RoomKey key) {
        return switch (key.piece()) {
            case DropShaft.ENTRANCE -> PieceBlocks.arrange(DropShaft.entrance(), DropShaft.SIZE, key.orientation(), ROOM_OFFSET);
            case DropShaft.LANDING -> PieceBlocks.arrange(DropShaft.landing(), DropShaft.SIZE, key.orientation(), ROOM_OFFSET);
            case Staircase.FROM_NORTH -> PieceBlocks.arrange(Staircase.fromNorth(), Staircase.SIZE, key.orientation(), ROOM_OFFSET);
            case Staircase.FROM_SOUTH -> PieceBlocks.arrange(Staircase.fromSouth(), Staircase.SIZE, key.orientation(), ROOM_OFFSET);
            default -> loadTemplate(key.piece())
                    .map(template -> PieceBlocks.arrange(withLoweredCeiling(template), template.getSize(), key.orientation(), ROOM_OFFSET))
                    .orElse(PieceBlocks.EMPTY);
        };
    }

    private Optional<StructureTemplate> loadTemplate(String piece) {
        Identifier id = Identifier.withDefaultNamespace(MANSION_FOLDER + piece);
        Optional<StructureTemplate> template = templates.get(id);
        if (template.isEmpty()) {
            Constants.LOG.error("The hallways are missing the structure piece {}", id);
        }
        return template;
    }

    private static List<StructureBlockInfo> blocksOf(StructureTemplate template) {
        return ((StructureTemplateAccessor) template).backrooms$palettes().getFirst().blocks();
    }

    private static List<StructureBlockInfo> withLoweredCeiling(StructureTemplate template) {
        List<StructureBlockInfo> blocks = new ArrayList<>(blocksOf(template));
        Vec3i size = template.getSize();
        if (size.getY() < HallwayGrid.ROOM_HEIGHT) {
            BlockPos.betweenClosedStream(0, size.getY(), 0, size.getX() - 1, HallwayGrid.ROOM_HEIGHT - 1, size.getZ() - 1)
                    .map(pos -> new StructureBlockInfo(pos.immutable(), Blocks.DARK_OAK_PLANKS.defaultBlockState(), null))
                    .forEach(blocks::add);
        }
        return blocks;
    }

    private record RoomKey(String piece, Orientation orientation) {
    }
}
