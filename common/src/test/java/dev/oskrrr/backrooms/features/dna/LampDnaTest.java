package dev.oskrrr.backrooms.features.dna;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.OptionalInt;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LampDnaTest {
    private static final long SEED = 12345L;

    @BeforeAll
    static void startMinecraft() {
        VanillaData.registries();
    }

    private static Dna<Block> vanilla() {
        return new Dna<>(LampGenes.species(), LampGenes.species().vanilla());
    }

    private static LampHabits lanternWith(Gene<Block> gene, double value) {
        Species<Block> species = LampGenes.species();
        double[] values = species.vanilla().clone();
        values[species.slot(species.indexOf(Blocks.SEA_LANTERN), species.indexOf(gene))] = value;
        return LampHabits.of(Blocks.SEA_LANTERN, vanilla(), new Dna<>(species, values));
    }

    private static long strangeLampsIn(int layer) {
        LampDna dna = new LampDna(SEED, MutationEngine.DEFAULT_MUTATION_CHANCE);
        return LampGenes.species().things().stream()
                .filter(lamp -> !dna.of(lamp, Version.ordinary(layer)).equals(LampHabits.VANILLA))
                .count();
    }

    @Test
    void untouchedLampsShineAsUsual() {
        LampGenes.species().things().forEach(lamp -> assertEquals(LampHabits.VANILLA, LampHabits.of(lamp, vanilla(), vanilla())));
    }

    @Test
    void onlyThingsThatShineInTheOverworldAreLamps() {
        List<Block> lamps = LampGenes.species().things();
        assertTrue(lamps.containsAll(List.of(Blocks.TORCH, Blocks.REDSTONE_LAMP, Blocks.GLOWSTONE)));
        assertFalse(lamps.contains(Blocks.STONE));
        assertFalse(lamps.contains(Blocks.LAVA));
        assertFalse(lamps.contains(Blocks.FIRE));
    }

    @Test
    void everyHabitCanChangeAlone() {
        LampHabits faulty = lanternWith(LampGenes.FLICKER, Gene.valueOfPiece(Flicker.LIBRARY.indexOf(Flicker.FAULTY)));
        assertEquals(new LampHabits(OptionalInt.empty(), Flicker.FAULTY, ShiningTime.ALWAYS), faulty);
        LampHabits nocturnal = lanternWith(LampGenes.TIME, Gene.valueOfPiece(ShiningTime.LIBRARY.indexOf(ShiningTime.AT_NIGHT)));
        assertEquals(new LampHabits(OptionalInt.empty(), Flicker.STEADY, ShiningTime.AT_NIGHT), nocturnal);
    }

    @Test
    void changedColoursAreAsBrightAsWhite() {
        IntStream.range(0, LampGenes.COLOURS.size()).forEach(index -> {
            int colour = lanternWith(LampGenes.COLOUR, Gene.valueOfPiece(index)).colour().orElseThrow();
            assertEquals(255, Math.max(colour >> 16 & 255, Math.max(colour >> 8 & 255, colour & 255)));
        });
        int blue = lanternWith(LampGenes.COLOUR, Gene.valueOfPiece(LampGenes.COLOURS.indexOf(DyeColor.BLUE))).colour().orElseThrow();
        assertEquals(255, blue & 255);
        assertEquals(LampHabits.COLOURLESS, lanternWith(LampGenes.COLOUR, Gene.NOTHING).colour().orElseThrow());
    }

    @Test
    void lampsGetStrangerWithDepth() {
        int lamps = LampGenes.species().things().size();
        assertEquals(0, strangeLampsIn(0));
        assertTrue(strangeLampsIn(10) < lamps / 4);
        assertTrue(strangeLampsIn(300) > lamps / 2);
    }

    @Test
    void theSameWorldAlwaysHasTheSameLamps() {
        LampDna server = new LampDna(SEED, MutationEngine.DEFAULT_MUTATION_CHANCE);
        LampDna client = new LampDna(SEED, MutationEngine.DEFAULT_MUTATION_CHANCE);
        Version deep = Version.ordinary(300);
        LampGenes.species().things().forEach(lamp -> assertEquals(server.of(lamp, deep), client.of(lamp, deep)));
    }

    @Test
    void crowdedChunksKeepSomeLampsAlwaysOn() {
        LampHabits nocturnal = new LampHabits(OptionalInt.empty(), Flicker.STEADY, ShiningTime.AT_NIGHT);
        List<Lamp> lamps = IntStream.range(0, 2 * LampChunk.MOST_TIMED).mapToObj(index -> new Lamp(new BlockPos(0, index, 0), nocturnal)).toList();
        LampChunk chunk = LampChunk.of(null, 0L, lamps);
        assertEquals(LampChunk.MOST_TIMED, chunk.timed().size());
        assertTrue(chunk.hasTimedAt(new BlockPos(0, 0, 0)));
        assertFalse(chunk.hasTimedAt(new BlockPos(0, LampChunk.MOST_TIMED, 0)));
    }
}
