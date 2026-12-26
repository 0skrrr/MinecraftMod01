package dev.oskrrr.backrooms.features.copies;

import net.minecraft.core.HolderSet;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class TestStructures {
    private TestStructures() {
    }

    public static StructureStart start(TerrainAdjustment adjustment, BoundingBox... pieces) {
        return start(StructureType.JIGSAW, adjustment, pieces);
    }

    public static StructureStart start(StructureType<?> type, TerrainAdjustment adjustment, BoundingBox... pieces) {
        Structure structure = new FixedStructure(type, adjustment);
        List<StructurePiece> built = Arrays.stream(pieces).map(Piece::new).map(StructurePiece.class::cast).toList();
        BlockPos centre = pieces[0].getCenter();
        return new StructureStart(structure, ChunkPos.containing(centre), 0, new PiecesContainer(built));
    }

    public static Terrain flat(int y) {
        return new Terrain() {
            @Override
            public int surfaceY(int x, int z) {
                return y;
            }

            @Override
            public int groundY(int x, int z) {
                return y;
            }
        };
    }

    private static final class FixedStructure extends Structure {
        private final StructureType<?> type;

        FixedStructure(StructureType<?> type, TerrainAdjustment adjustment) {
            super(new StructureSettings(HolderSet.empty(), Map.of(), GenerationStep.Decoration.SURFACE_STRUCTURES, adjustment));
            this.type = type;
        }

        @Override
        protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
            return Optional.empty();
        }

        @Override
        public StructureType<?> type() {
            return type;
        }
    }

    private static final class Piece extends StructurePiece {
        Piece(BoundingBox box) {
            super(StructurePieceType.JIGSAW, 0, new BoundingBox(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ()));
        }

        @Override
        protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        }

        @Override
        public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator, RandomSource random, BoundingBox chunkBB, ChunkPos chunkPos, BlockPos referencePos) {
        }
    }
}
