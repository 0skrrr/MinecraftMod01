package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.features.inventions.BlockInvention;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LayerBlocksTest {
    private static final float VANILLA = 0.123F;

    @BeforeAll
    static void startMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static LayerBlocks with(Block block, Gene<Block> gene, double value) {
        Species<Block> species = BlockGenes.species();
        double[] values = species.vanilla().clone();
        values[species.slot(species.indexOf(block), species.indexOf(gene))] = value;
        return LayerBlocks.of(species, new Dna<>(species, values), Map.of());
    }

    @Test
    void onlyTheChangedFactIsReplaced() {
        LayerBlocks blocks = with(Blocks.STONE, BlockGenes.HARDNESS, 0.5);
        assertEquals(0.5F, blocks.hardness(Blocks.STONE.defaultBlockState(), VANILLA));
        assertEquals(VANILLA, blocks.friction(Blocks.STONE, VANILLA));
        assertEquals(VANILLA, blocks.hardness(Blocks.DIRT.defaultBlockState(), VANILLA));
        assertTrue(blocks.changedExplosionResistance(Blocks.STONE.defaultBlockState()).isEmpty());
    }

    @Test
    void unbreakableBlocksStayUnbreakable() {
        Dna<Block> deep = new MutationEngine<>(BlockGenes.species(), 1L, 1.0).dnaOf(Version.ordinary(5));
        LayerBlocks blocks = LayerBlocks.of(BlockGenes.species(), deep, Map.of());
        BlockState bedrock = Blocks.BEDROCK.defaultBlockState();
        assertEquals(-1.0F, blocks.hardness(bedrock, -1.0F));
        assertTrue(blocks.changedExplosionResistance(bedrock).isEmpty());
    }

    @Test
    void unlitStatesStayDark() {
        LayerBlocks blocks = with(Blocks.REDSTONE_LAMP, BlockGenes.LIGHT_EMISSION, 7.0);
        BlockState lamp = Blocks.REDSTONE_LAMP.defaultBlockState();
        assertEquals(0, blocks.lightEmission(lamp, lamp.getLightEmission()));
        BlockState lit = lamp.setValue(RedstoneLampBlock.LIT, true);
        assertEquals(7, blocks.lightEmission(lit, lit.getLightEmission()));
    }

    @Test
    void darkBlocksCanStartGlowing() {
        BlockState stone = Blocks.STONE.defaultBlockState();
        assertEquals(9, with(Blocks.STONE, BlockGenes.LIGHT_EMISSION, 9.0).lightEmission(stone, stone.getLightEmission()));
    }

    @Test
    void inventionTakesTheNumbersOfItsMaterial() {
        Species<Block> species = BlockGenes.species();
        BlockInvention invention = new BlockInvention(Blocks.CACTUS, Blocks.DIRT, Blocks.GLOWSTONE, Map.of());
        LayerBlocks blocks = LayerBlocks.of(species, new Dna<>(species, species.vanilla()), Map.of(Blocks.BEDROCK, invention));
        BlockState slot = Blocks.BEDROCK.defaultBlockState();
        assertEquals(Blocks.GLOWSTONE.defaultDestroyTime(), blocks.hardness(slot, VANILLA));
        assertEquals(Blocks.GLOWSTONE.defaultBlockState().getLightEmission(), blocks.lightEmission(slot, 0));
        assertEquals(Blocks.GLOWSTONE.getFriction(), blocks.friction(Blocks.BEDROCK, VANILLA));
    }
}
