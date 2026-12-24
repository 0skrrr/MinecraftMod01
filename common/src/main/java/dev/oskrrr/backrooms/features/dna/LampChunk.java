package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.features.inventions.Inventable;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

record LampChunk(LevelChunk chunk, long readAt, List<Lamp> lamps, List<Lamp> timed, LongSet timedSpots) {
    static final int MOST_TIMED = 64;

    private static final int TICKS_UNTIL_OUTDATED = 40;

    static LampChunk read(LevelChunk chunk, LevelDna dna, long tick) {
        List<Lamp> lamps = new ArrayList<>();
        chunk.findBlocks(
                LampChunk::canBeLamp,
                (pos, state) -> {
                    if (dna.blocksAt(pos).lightEmission(state, state.getLightEmission()) > 0) {
                        lamps.add(new Lamp(pos.immutable(), dna.lampHabitsAt(pos, state)));
                    }
                });
        return of(chunk, tick, lamps);
    }

    private static boolean canBeLamp(BlockState state) {
        return state.getBlock() instanceof Inventable || state.getLightEmission() > 0 && !LayerElements.isElement(state.getBlock());
    }

    static LampChunk of(LevelChunk chunk, long tick, List<Lamp> lamps) {
        List<Lamp> timed = lamps.stream().filter(Lamp::isTimed).limit(MOST_TIMED).toList();
        LongSet spots = timed.stream().map(lamp -> lamp.pos().asLong()).collect(Collectors.toCollection(LongOpenHashSet::new));
        return new LampChunk(chunk, tick, lamps, timed, spots);
    }

    boolean isOutdated(LevelChunk current, long tick) {
        return current != chunk || tick - readAt >= TICKS_UNTIL_OUTDATED;
    }

    boolean hasTimedAt(BlockPos pos) {
        return timedSpots.contains(pos.asLong());
    }
}
