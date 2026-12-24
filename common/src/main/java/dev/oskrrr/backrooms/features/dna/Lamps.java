package dev.oskrrr.backrooms.features.dna;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

public final class Lamps {
    static final int REACH_IN_CHUNKS = 4;
    static final int TICKS_BETWEEN_VISITS = 10;

    private static final int TICKS_BETWEEN_CLEANUPS = 200;
    private static final int GLOW_IN_CHUNKS = 1;

    private final LevelDna dna;
    private final Map<Long, LampChunk> known = new HashMap<>();
    private final LongSet outdated = new LongOpenHashSet();
    private final Set<Long> dark = ConcurrentHashMap.newKeySet();

    Lamps(LevelDna dna) {
        this.dna = dna;
    }

    public static void tick(Level level) {
        LevelDna.of(level).lamps().visit(level);
    }

    public static void onChanged(Level level, BlockPos pos, BlockState oldState, BlockState newState) {
        if (LampChunk.canBeLamp(oldState) || LampChunk.canBeLamp(newState)) {
            LevelDna.of(level).lamps().lookAgainIn(ChunkPos.pack(pos));
        }
    }

    void lookAgainIn(long chunk) {
        if (known.containsKey(chunk)) {
            outdated.add(chunk);
        }
    }

    boolean isDark(BlockPos pos) {
        return !dark.isEmpty() && dark.contains(pos.asLong());
    }

    public List<Lamp> around(BlockPos pos) {
        return ChunkPos.rangeClosed(ChunkPos.containing(pos), GLOW_IN_CHUNKS)
                .map(chunk -> known.get(chunk.pack()))
                .flatMap(chunk -> chunk == null ? Stream.empty() : chunk.lamps().stream())
                .toList();
    }

    private void visit(Level level) {
        long tick = level.getGameTime();
        LongSet visited = new LongOpenHashSet();
        for (Player player : level.players()) {
            ChunkPos.rangeClosed(player.chunkPosition(), REACH_IN_CHUNKS)
                    .filter(chunk -> Math.floorMod(chunk.x() + chunk.z() + tick, TICKS_BETWEEN_VISITS) == 0)
                    .filter(chunk -> visited.add(chunk.pack()))
                    .forEach(chunk -> visit(level, chunk, tick));
        }
        if (tick % TICKS_BETWEEN_CLEANUPS == 0) {
            known.entrySet().removeIf(entry -> isGone(level, entry.getKey(), entry.getValue()));
        }
    }

    private void visit(Level level, ChunkPos pos, long tick) {
        LevelChunk chunk = level.getChunkSource().getChunkNow(pos.x(), pos.z());
        LampChunk before = known.get(pos.pack());
        if (chunk == null || before == null && !hasChangedLamps(pos)) {
            return;
        }
        boolean isOutdated = outdated.remove(pos.pack());
        LampChunk after = before == null || isOutdated || before.isOld(chunk, tick) ? LampChunk.read(chunk, dna, tick) : before;
        known.put(pos.pack(), after);
        after.timed().forEach(lamp -> shine(level, lamp, before == null || before.chunk() != chunk || !before.hasTimedAt(lamp.pos())));
        if (before != null && before != after) {
            before.timed().stream().filter(lamp -> !after.hasTimedAt(lamp.pos())).forEach(lamp -> lightUp(level, lamp.pos()));
        }
    }

    private boolean hasChangedLamps(ChunkPos chunk) {
        return dna.isMutated() || dna.hasNotesIn(chunk);
    }

    private void shine(Level level, Lamp lamp, boolean isNew) {
        long pos = lamp.pos().asLong();
        boolean hasChanged = lamp.habits().time().isNow(level, lamp.pos()) ? dark.remove(pos) : dark.add(pos);
        if (hasChanged || isNew) {
            level.getChunkSource().getLightEngine().checkBlock(lamp.pos());
        }
    }

    private void lightUp(Level level, BlockPos pos) {
        if (dark.remove(pos.asLong())) {
            level.getChunkSource().getLightEngine().checkBlock(pos);
        }
    }

    private boolean isGone(Level level, long pos, LampChunk chunk) {
        boolean isGone = level.getChunkSource().getChunkNow(ChunkPos.getX(pos), ChunkPos.getZ(pos)) != chunk.chunk();
        if (isGone) {
            outdated.remove(pos);
            chunk.timed().forEach(lamp -> dark.remove(lamp.pos().asLong()));
        }
        return isGone;
    }
}
