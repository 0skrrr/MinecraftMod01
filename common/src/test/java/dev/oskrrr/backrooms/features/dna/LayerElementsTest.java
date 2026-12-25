package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.features.behaviours.Action;
import dev.oskrrr.backrooms.features.behaviours.Fuel;
import dev.oskrrr.backrooms.shared.game.ByName;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Objects;
import java.util.OptionalDouble;
import java.util.function.Function;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LayerElementsTest {
    private static final double ALWAYS = 1.0;
    private static final int WORLDS = 400;

    @BeforeAll
    static void startMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static <T> Dna<T> with(Species<T> species, T thing, Gene<T> gene, double value) {
        double[] values = species.vanilla().clone();
        values[species.slot(species.indexOf(thing), species.indexOf(gene))] = value;
        return new Dna<>(species, values);
    }

    private static FireRules fireWith(Gene<Block> gene, double value) {
        return FireGenes.rulesIn(with(FireGenes.species(), Blocks.FIRE, gene, value)).get(Blocks.FIRE);
    }

    private static FluidRules lavaWith(Gene<Fluid> gene, double value) {
        return FluidGenes.rulesIn(with(FluidGenes.species(), Fluids.LAVA, gene, value)).get(Fluids.LAVA);
    }

    private static LayerElements mutated(int layer, long seed, double chance) {
        Version version = Version.ordinary(layer);
        return LayerElements.of(
                version,
                new MutationEngine<>(FireGenes.species(), seed, chance).dnaOf(version),
                new MutationEngine<>(FluidGenes.species(), seed, chance).dnaOf(version));
    }

    private static List<LayerElements> worlds(int layer, double chance) {
        return IntStream.range(0, WORLDS).mapToObj(seed -> mutated(layer, seed, chance)).toList();
    }

    private static <R> long kinds(List<LayerElements> worlds, Function<LayerElements, R> read) {
        return worlds.stream().map(read).distinct().count();
    }

    @Test
    void untouchedFireAndFluidsFollowTheGame() {
        Dna<Block> fires = new Dna<>(FireGenes.species(), FireGenes.species().vanilla());
        Dna<Fluid> fluids = new Dna<>(FluidGenes.species(), FluidGenes.species().vanilla());
        FireGenes.rulesIn(fires).values().forEach(rules -> assertEquals(FireRules.VANILLA, rules));
        FluidGenes.rulesIn(fluids).values().forEach(rules -> assertEquals(FluidRules.VANILLA, rules));
    }

    @Test
    void fireSpreadsAndEatsFasterOrSlower() {
        assertEquals(25, fireWith(FireGenes.SPREAD_DOUBLINGS, 2.0).rarityOfSpreading(100));
        assertEquals(400, fireWith(FireGenes.SPREAD_DOUBLINGS, -2.0).rarityOfSpreading(100));
        assertEquals(75, fireWith(FireGenes.APPETITE_DOUBLINGS, 2.0).rarityOfBurning(300));
        assertEquals(12, fireWith(FireGenes.DELAY, 12).delay());
    }

    @Test
    void fireWithoutFuelBurnsNothing() {
        BlockState wool = ByName.block("white_wool").defaultBlockState();
        assertEquals(5, FireRules.VANILLA.oddsOf(wool, 5, 30));
        assertEquals(0, fireWith(FireGenes.FUEL, Gene.NOTHING).oddsOf(wool, 5, 30));
    }

    @Test
    void lavaCanLoseItsReactionOrMakeSomethingElse() {
        assertTrue(lavaWith(FluidGenes.SOURCE_REACTION, Gene.NOTHING).reaction(true).isNothing());
        assertTrue(lavaWith(FluidGenes.SOURCE_REACTION, Gene.NOTHING).reaction(false).isAsUsual());
        assertEquals(Blocks.SAND, lavaWith(FluidGenes.FLOW_REACTION, Gene.NOTHING + 1).reaction(false).piece().orElseThrow());
    }

    private static Fluid flowing(Block fluid) {
        return fluid.defaultBlockState().setValue(LiquidBlock.LEVEL, 1).getFluidState().getType();
    }

    @Test
    void flowingFluidFollowsItsSource() {
        LayerElements deep = mutated(300, 1L, MutationEngine.DEFAULT_MUTATION_CHANCE);
        assertEquals(deep.fluid(Fluids.WATER), deep.fluid(flowing(Blocks.WATER)));
        assertEquals(deep.fluid(Fluids.LAVA), deep.fluid(flowing(Blocks.LAVA)));
    }

    @Test
    void onlySpreadingFireAndLavaHaveTheirOwnGenes() {
        for (LayerElements world : worlds(3, ALWAYS)) {
            FireRules soulFire = world.fire(Blocks.SOUL_FIRE);
            assertEquals(FireRules.VANILLA.delay(), soulFire.delay());
            assertTrue(soulFire.fuel().isAsUsual());
            assertTrue(world.fluid(Fluids.WATER).reaction(true).isAsUsual());
            assertTrue(world.fluid(Fluids.WATER).fallReaction().isAsUsual());
        }
    }

    @Test
    void everythingStaysWithinSafeLimits() {
        for (LayerElements world : worlds(5, ALWAYS)) {
            FireRules fire = world.fire(Blocks.FIRE);
            assertTrue(fire.delay() >= 10 && fire.delay() <= 90);
            assertTrue(fire.rarityOfSpreading(100) >= 25);
            assertTrue(fire.rarityOfBurning(200) >= 50);
            for (Fluid fluid : List.of(Fluids.WATER, Fluids.LAVA)) {
                assertTrue(world.fluid(fluid).delay().orElse(2.0) >= 2.0);
                assertTrue(world.fluid(fluid).dropOff().orElse(1.0) >= 1.0);
                assertTrue(world.fluid(fluid).sight().orElse(4.0) <= 4.0);
            }
        }
    }

    @Test
    void everyPieceOfTheLibraryIsUsed() {
        List<LayerElements> worlds = worlds(1, ALWAYS);
        assertEquals(Fuel.values().length + 1, kinds(worlds, world -> world.fire(Blocks.FIRE).fuel()));
        assertEquals(FireGenes.LEFTOVER.max(), kinds(worlds, world -> world.fire(Blocks.FIRE).leftover()));
        assertEquals(FireGenes.TOUCH.library().size() + 1, kinds(worlds, world -> world.fire(Blocks.FIRE).touch().orElseThrow().action()));
        assertEquals(FluidGenes.TOUCH.library().size() + 1, kinds(worlds, world -> world.fluid(Fluids.WATER).touch().orElseThrow().action()));
    }

    @Test
    void waterDoesNotBecomeACopyOfLava() {
        assertTrue(kinds(worlds(1, ALWAYS), world -> world.fluid(Fluids.WATER).delay()) > 30);
    }

    @Test
    void aboutOnePercentChangesPerLayer() {
        double changed = worlds(10, MutationEngine.DEFAULT_MUTATION_CHANCE).stream()
                .flatMap(world -> List.of(world.fluid(Fluids.WATER), world.fluid(Fluids.LAVA)).stream())
                .map(FluidRules::delay).filter(OptionalDouble::isPresent).count() / (2.0 * WORLDS);
        assertEquals(0.096, changed, 0.035);
    }

    @Test
    void fluidsNeverCrumbleOrEcho() {
        assertFalse(FluidGenes.TOUCH.library().contains(Action.CRUMBLE));
        assertFalse(FluidGenes.TOUCH.library().contains(Action.ECHO));
    }

    @Test
    void waterInsideABlockIsNotTheBlocksOwn() {
        assertTrue(LayerElements.isWaterlogged(Blocks.OAK_SLAB.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true)));
        assertFalse(LayerElements.isWaterlogged(Blocks.OAK_SLAB.defaultBlockState()));
        assertFalse(LayerElements.isWaterlogged(Blocks.WATER.defaultBlockState()));
        assertFalse(LayerElements.isWaterlogged(Blocks.BUBBLE_COLUMN.defaultBlockState()));
    }

    @Test
    void theActiveVersionIsRestoredAfterNestedWork() {
        LayerElements outer = mutated(3, 1L, ALWAYS);
        LayerElements inner = mutated(4, 1L, ALWAYS);
        boolean isRestored = ActiveElements.during(outer, () -> {
            assertEquals(inner, ActiveElements.during(inner, ActiveElements::orVanilla));
            return ActiveElements.orVanilla() == outer;
        });
        assertTrue(isRestored);
        assertTrue(Objects.isNull(ActiveElements.get()));
    }
}
