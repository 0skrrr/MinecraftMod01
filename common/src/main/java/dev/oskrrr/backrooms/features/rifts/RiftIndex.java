package dev.oskrrr.backrooms.features.rifts;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.UnaryOperator;
import java.util.stream.IntStream;
import java.util.stream.LongStream;

public final class RiftIndex {
    private static final double TOUCH_MARGIN = 1.0;

    private final List<Rift> rifts = new ArrayList<>();
    private final Long2ObjectMap<List<Rift>> byOriginChunk = new Long2ObjectOpenHashMap<>();
    private final Long2ObjectMap<List<Rift>> byTouchableChunk = new Long2ObjectOpenHashMap<>();

    public void add(Rift rift) {
        rifts.add(rift);
        put(byOriginChunk, ChunkPos.pack(rift.seam().origin()), rift);
        touchableChunks(rift).forEach(chunk -> put(byTouchableChunk, chunk, rift));
    }

    public void replace(Rift current, Rift updated) {
        UnaryOperator<Rift> update = rift -> rift.equals(current) ? updated : rift;
        rifts.replaceAll(update);
        byOriginChunk.get(ChunkPos.pack(current.seam().origin())).replaceAll(update);
        touchableChunks(current).forEach(chunk -> byTouchableChunk.get(chunk).replaceAll(update));
    }

    public List<Rift> all() {
        return Collections.unmodifiableList(rifts);
    }

    public List<Rift> startingIn(long chunk) {
        return byOriginChunk.getOrDefault(chunk, List.of());
    }

    public List<Rift> touchableAlong(AABB sweptSpace) {
        return chunksAround(sweptSpace)
                .mapToObj(chunk -> byTouchableChunk.getOrDefault(chunk, List.of()))
                .flatMap(List::stream)
                .distinct()
                .toList();
    }

    public boolean hasRiftWithin(BlockPos center, int chunkRadius) {
        ChunkPos middle = ChunkPos.containing(center);
        for (int x = middle.x() - chunkRadius; x <= middle.x() + chunkRadius; x++) {
            for (int z = middle.z() - chunkRadius; z <= middle.z() + chunkRadius; z++) {
                if (byOriginChunk.containsKey(ChunkPos.pack(x, z))) {
                    return true;
                }
            }
        }
        return false;
    }

    public Optional<Rift> closestTo(Vec3 position) {
        return rifts.stream().min(Comparator.comparingDouble(rift -> rift.seam().distanceTo(position)));
    }

    private static LongStream chunksAround(AABB space) {
        int minX = SectionPos.blockToSectionCoord(space.minX);
        int maxX = SectionPos.blockToSectionCoord(space.maxX);
        int minZ = SectionPos.blockToSectionCoord(space.minZ);
        int maxZ = SectionPos.blockToSectionCoord(space.maxZ);
        return IntStream.rangeClosed(minX, maxX)
                .boxed()
                .flatMapToLong(x -> IntStream.rangeClosed(minZ, maxZ).mapToLong(z -> ChunkPos.pack(x, z)));
    }

    private static LongStream touchableChunks(Rift rift) {
        return chunksAround(rift.seam().strip().inflate(TOUCH_MARGIN));
    }

    private static void put(Long2ObjectMap<List<Rift>> map, long chunk, Rift rift) {
        map.computeIfAbsent(chunk, _ -> new ArrayList<>()).add(rift);
    }
}
