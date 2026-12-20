package dev.oskrrr.backrooms.features.builds;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.oskrrr.backrooms.features.hallways.HallwayGrid;

import java.util.BitSet;
import java.util.stream.IntStream;
import java.util.stream.LongStream;

public record ChunkRecord(PlacedBlocks placed, BitSet halls) {
    private static final int CELLS_PER_SIDE = 2;

    private static final Codec<PlacedBlocks> PLACED_CODEC = Codec.INT_STREAM
            .xmap(saved -> PlacedBlocks.load(saved.toArray()), blocks -> IntStream.of(blocks.save()));
    private static final Codec<BitSet> HALLS_CODEC = Codec.LONG_STREAM
            .xmap(saved -> BitSet.valueOf(saved.toArray()), halls -> LongStream.of(halls.toLongArray()));

    static final Codec<ChunkRecord> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            PLACED_CODEC.fieldOf("placed").forGetter(ChunkRecord::placed),
            HALLS_CODEC.fieldOf("halls").forGetter(ChunkRecord::halls)
    ).apply(instance, ChunkRecord::new));

    static ChunkRecord empty() {
        return new ChunkRecord(new PlacedBlocks(), new BitSet());
    }

    public boolean isHall(int cellX, int storey, int cellZ) {
        return storey >= 0 && storey < HallwayGrid.STOREYS && halls.get(hallBit(cellX, storey, cellZ));
    }

    public static int hallBit(int cellX, int storey, int cellZ) {
        int withinX = Math.floorMod(cellX, CELLS_PER_SIDE);
        int withinZ = Math.floorMod(cellZ, CELLS_PER_SIDE);
        return (storey * CELLS_PER_SIDE + withinX) * CELLS_PER_SIDE + withinZ;
    }
}
