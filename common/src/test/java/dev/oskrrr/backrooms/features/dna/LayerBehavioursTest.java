package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.features.behaviours.Action;
import dev.oskrrr.backrooms.features.behaviours.Behaviour;
import dev.oskrrr.backrooms.features.behaviours.Trigger;
import dev.oskrrr.backrooms.features.behaviours.VanillaBehaviours;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.function.ToDoubleFunction;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LayerBehavioursTest {
    private static final double EXACT = 1.0E-9;
    private static final double ALWAYS = 1.0;

    @BeforeAll
    static void startMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static ActionGenes<Block> genesOf(Trigger trigger) {
        return BehaviourGenes.ALL.stream().filter(genes -> genes.trigger() == trigger).findFirst().orElseThrow().genes();
    }

    private static LayerBehaviours with(Block block, Gene<Block> gene, double value) {
        Species<Block> species = BehaviourGenes.species();
        double[] values = species.vanilla().clone();
        values[species.slot(species.indexOf(block), species.indexOf(gene))] = value;
        return LayerBehaviours.of(species, new Dna<>(species, values));
    }

    private static LayerBehaviours mutated(int layer, long seed, double chance) {
        Species<Block> species = BehaviourGenes.species();
        return LayerBehaviours.of(species, new MutationEngine<>(species, seed, chance).dnaOf(Version.ordinary(layer)));
    }

    private static List<Behaviour> changedIn(LayerBehaviours behaviours, Trigger trigger) {
        return BehaviourGenes.species().things().stream().flatMap(block -> behaviours.changed(trigger, block).stream()).toList();
    }

    private static double valueOf(Trigger trigger, Action action) {
        return IntStream.rangeClosed(Gene.NOTHING, (int) genesOf(trigger).action().max())
                .filter(value -> genesOf(trigger).actionOf(value) == action)
                .findFirst().orElseThrow();
    }

    private static double average(int layer, ToDoubleFunction<LayerBehaviours> measure) {
        return IntStream.range(0, 20).mapToDouble(seed -> measure.applyAsDouble(mutated(layer, seed, MutationEngine.DEFAULT_MUTATION_CHANCE))).average().orElseThrow();
    }

    @Test
    void vanillaBehavioursAreReadAsGenes() {
        Species<Block> species = BehaviourGenes.species();
        Dna<Block> vanilla = new Dna<>(species, species.vanilla());
        for (BehaviourGenes genes : BehaviourGenes.ALL) {
            for (Block block : species.things()) {
                double value = vanilla.valueOf(block, genes.genes().action());
                Optional<Behaviour> known = VanillaBehaviours.of(block, genes.trigger());
                if (known.isEmpty()) {
                    assertEquals(Gene.AS_USUAL, value);
                } else {
                    assertEquals(known.get().action(), genes.genes().actionOf(value));
                }
            }
        }
        assertEquals(1.0 / 5.0, vanilla.valueOf(Blocks.MAGMA_BLOCK, genesOf(Trigger.STEP).strength()), EXACT);
    }

    @Test
    void untouchedBlocksKeepTheGamesOwnCode() {
        Species<Block> species = BehaviourGenes.species();
        LayerBehaviours same = LayerBehaviours.of(species, new Dna<>(species, species.vanilla()));
        for (Trigger trigger : Trigger.values()) {
            assertEquals(List.of(), changedIn(same, trigger));
        }
    }

    @Test
    void chestCanOpenACraftingTable() {
        LayerBehaviours behaviours = with(Blocks.CHEST, genesOf(Trigger.USE).action(), valueOf(Trigger.USE, Action.OPEN_CRAFTING_TABLE));
        assertEquals(Action.OPEN_CRAFTING_TABLE, behaviours.changed(Trigger.USE, Blocks.CHEST).orElseThrow().action());
        assertTrue(behaviours.changed(Trigger.STEP, Blocks.CHEST).isEmpty());
        assertTrue(behaviours.changed(Trigger.USE, Blocks.BARREL).isEmpty());
    }

    @Test
    void magmaCanLoseItsHeat() {
        LayerBehaviours behaviours = with(Blocks.MAGMA_BLOCK, genesOf(Trigger.STEP).action(), Gene.NOTHING);
        assertEquals(Action.NOTHING, behaviours.changed(Trigger.STEP, Blocks.MAGMA_BLOCK).orElseThrow().action());
    }

    @Test
    void changedStrengthOnlyMattersWhereItIsUsed() {
        assertEquals(Optional.of(new Behaviour(Action.HURT, 0.9)),
                with(Blocks.MAGMA_BLOCK, genesOf(Trigger.STEP).strength(), 0.9).changed(Trigger.STEP, Blocks.MAGMA_BLOCK));
        assertTrue(with(Blocks.STONE, genesOf(Trigger.STEP).strength(), 0.9).changed(Trigger.STEP, Blocks.STONE).isEmpty());
        assertTrue(with(Blocks.CRAFTING_TABLE, genesOf(Trigger.USE).strength(), 0.9).changed(Trigger.USE, Blocks.CRAFTING_TABLE).isEmpty());
    }

    @Test
    void aboutOnePercentChangesPerLayerAndHalfOfItGoesSilent() {
        int blocks = BehaviourGenes.species().things().size();
        assertEquals(0.01, average(1, layer -> changedIn(layer, Trigger.STEP).size()) / blocks, 0.003);
        assertEquals(0.63, average(100, layer -> changedIn(layer, Trigger.STEP).size()) / blocks, 0.03);
        assertEquals(0.5, average(100, layer -> {
            List<Behaviour> changed = changedIn(layer, Trigger.STEP);
            return (double) changed.stream().filter(behaviour -> behaviour.action() == Action.NOTHING).count() / changed.size();
        }), 0.03);
    }

    @Test
    void everyPieceOfTheLibraryIsUsed() {
        for (BehaviourGenes genes : BehaviourGenes.ALL) {
            List<Action> actions = changedIn(mutated(3, 1L, ALWAYS), genes.trigger()).stream().map(Behaviour::action).distinct().toList();
            assertEquals((int) genes.genes().action().max(), actions.size());
        }
    }

    @Test
    void newBehavioursArriveWithDifferentStrengths() {
        double[] strengths = changedIn(mutated(100, 5L, MutationEngine.DEFAULT_MUTATION_CHANCE), Trigger.TOUCH).stream()
                .mapToDouble(Behaviour::strength).toArray();
        assertTrue(IntStream.range(0, strengths.length).allMatch(index -> strengths[index] >= 0.0 && strengths[index] <= 1.0));
        assertNotEquals(strengths[0], strengths[1]);
    }

    @Test
    void unbreakableBlocksFireAndFluidsNeverChange() {
        LayerBehaviours deep = mutated(5, 1L, ALWAYS);
        for (Trigger trigger : Trigger.values()) {
            for (Block block : List.of(Blocks.BEDROCK, Blocks.NETHER_PORTAL, Blocks.COMMAND_BLOCK, Blocks.FIRE, Blocks.WATER, Blocks.BUBBLE_COLUMN, Blocks.AIR)) {
                assertTrue(deep.changed(trigger, block).isEmpty(), block::toString);
            }
        }
    }
}
