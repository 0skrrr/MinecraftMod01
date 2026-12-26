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

public final class RiftIndex {
    private static final double TOUCH_MARGIN = 1.0;

    private final List<Rift> rifts = new ArrayList<>();
    private final Long2ObjectMap<List<Rift>> byOriginChunk = new Long2ObjectOpenHashMap<>();
    private final Long2ObjectMap<List<Rift>> byTouchableChunk = new Long2ObjectOpenHashMap<>();

    public void add(Rift rift) {
        rifts.add(rift);
        put(byOriginChunk, ChunkPos.pack(rift.seam().origin()), rift);

        AABB touchable = rift.seam().strip().inflate(TOUCH_MARGIN);
        for (int x = SectionPos.blockToSectionCoord(touchable.minX); x <= SectionPos.blockToSectionCoord(touchable.maxX); x++) {
            for (int z = SectionPos.blockToSectionCoord(touchable.minZ); z <= SectionPos.blockToSectionCoord(touchable.maxZ); z++) {
                put(byTouchableChunk, ChunkPos.pack(x, z), rift);
            }
        }
    }

    public List<Rift> all() {
        return Collections.unmodifiableList(rifts);
    }

    public List<Rift> startingIn(long chunk) {
        return byOriginChunk.getOrDefault(chunk, List.of());
    }

    public List<Rift> touchableFrom(long chunk) {
        return byTouchableChunk.getOrDefault(chunk, List.of());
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

    private static void put(Long2ObjectMap<List<Rift>> map, long chunk, Rift rift) {
        map.computeIfAbsent(chunk, _ -> new ArrayList<>()).add(rift);
    }
}
