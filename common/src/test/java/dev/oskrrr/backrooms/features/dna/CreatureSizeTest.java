package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.shared.game.VanillaCreatures;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.entity.EntityType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.LongStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CreatureSizeTest {
    private static final double EXACT = 1.0E-9;
    private static final double MUTATION_CHANCE = 0.5;
    private static final int WORLDS = 1000;
    private static final int FEWEST_CHANGES = 200;
    private static final double MOST_UNEVEN = 0.15;

    @BeforeAll
    static void startMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void aGuessIsTurnedAroundByTheSameAmount() {
        Gene<EntityType<?>> size = CreatureGenes.SIZE.gene();
        assertEquals(3.0, size.eitherWay(2.0, 3.0, 0.5), EXACT);
        assertEquals(4.0 / 3.0, size.eitherWay(2.0, 3.0, 0.49), EXACT);
        assertEquals(2.0, size.eitherWay(2.0, 2.0, 0.49), EXACT);
    }

    @Test
    void tallAndShortCreaturesGrowAsOftenAsTheyShrink() {
        List<EntityType<?>> creatures = List.of(
                VanillaCreatures.ZOMBIE, VanillaCreatures.VILLAGER, VanillaCreatures.IRON_GOLEM, VanillaCreatures.COW, VanillaCreatures.CHICKEN, VanillaCreatures.BEE);
        Species<EntityType<?>> species = CreatureGenes.vanilla().species();
        Gene<EntityType<?>> size = CreatureGenes.SIZE.gene();
        Dna<EntityType<?>> vanilla = new Dna<>(species, species.vanilla());
        List<Dna<EntityType<?>>> worlds = LongStream.range(0, WORLDS)
                .mapToObj(seed -> new MutationEngine<>(species, seed, MUTATION_CHANCE).dnaOf(Version.ordinary(1)))
                .toList();
        for (EntityType<?> creature : creatures) {
            double usual = vanilla.valueOf(creature, size);
            long bigger = worlds.stream().filter(world -> world.valueOf(creature, size) > usual).count();
            long smaller = worlds.stream().filter(world -> world.valueOf(creature, size) < usual).count();
            assertTrue(bigger + smaller >= FEWEST_CHANGES, creature + " changed " + (bigger + smaller) + " times");
            assertEquals(0.5, (double) bigger / (bigger + smaller), MOST_UNEVEN, creature + " grew " + bigger + " and shrank " + smaller + " times");
        }
    }
}
