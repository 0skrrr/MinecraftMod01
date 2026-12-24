package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.features.behaviours.Trigger;
import dev.oskrrr.backrooms.features.layers.LayerKeys;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LevelDnaTest {
    private static final long SEED = 7L;
    private static final int DEEP = 300;
    private static final float VANILLA = 0.123F;
    private static final BlockPos HERE = new BlockPos(1, 70, 1);
    private static final BlockPos BROUGHT = HERE.above();

    private final LevelDna overworld = LevelDna.create(Level.OVERWORLD, SEED, RegistryAccess.EMPTY);
    private final LevelDna deepLayer = LevelDna.create(LayerKeys.of(DEEP), SEED, RegistryAccess.EMPTY);

    @BeforeAll
    static void startMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private BlockState blockWithChangedHardness() {
        return BlockGenes.species().things().stream()
                .map(Block::defaultBlockState)
                .filter(state -> deepLayer.blocksAt(HERE).hardness(state, VANILLA) != VANILLA)
                .findFirst().orElseThrow();
    }

    private BlockState blockThatStartsGlowing() {
        return BlockGenes.species().things().stream()
                .map(Block::defaultBlockState)
                .filter(state -> state.getLightEmission() == 0 && deepLayer.blocksAt(HERE).lightEmission(state, 0) != 0)
                .findFirst().orElseThrow();
    }

    @Test
    void layerBlockKeepsItsNumbersInTheOverworld() {
        BlockState state = blockWithChangedHardness();
        overworld.notes().put(BROUGHT, Version.ordinary(DEEP));
        assertEquals(deepLayer.blocksAt(HERE).hardness(state, VANILLA), overworld.blocksAt(BROUGHT).hardness(state, VANILLA));
        assertEquals(VANILLA, overworld.blocksAt(HERE).hardness(state, VANILLA));
    }

    @Test
    void overworldBlockStaysVanillaInALayer() {
        BlockState state = blockWithChangedHardness();
        deepLayer.notes().put(BROUGHT, Version.VANILLA);
        assertEquals(VANILLA, deepLayer.blocksAt(BROUGHT).hardness(state, VANILLA));
        assertNotEquals(VANILLA, deepLayer.blocksAt(HERE).hardness(state, VANILLA));
    }

    @Test
    void broughtBlockKeepsItsBehaviour() {
        Block block = BehaviourGenes.species().things().stream()
                .filter(candidate -> deepLayer.behavioursAt(HERE).changed(Trigger.STEP, candidate).isPresent())
                .findFirst().orElseThrow();
        overworld.notes().put(BROUGHT, Version.ordinary(DEEP));
        deepLayer.notes().put(BROUGHT, Version.VANILLA);
        assertEquals(deepLayer.behavioursAt(HERE).changed(Trigger.STEP, block), overworld.behavioursAt(BROUGHT).changed(Trigger.STEP, block));
        assertTrue(overworld.behavioursAt(HERE).changed(Trigger.STEP, block).isEmpty());
        assertTrue(deepLayer.behavioursAt(BROUGHT).changed(Trigger.STEP, block).isEmpty());
    }

    @Test
    void broughtLightsAreFoundInTheirChunk() {
        BlockState state = blockThatStartsGlowing();
        overworld.notes().put(BROUGHT, Version.ordinary(DEEP));
        ChunkPos chunk = ChunkPos.containing(BROUGHT);
        assertTrue(overworld.glowsSomewhereIn(chunk).test(state));
        assertFalse(overworld.glowsSomewhereIn(new ChunkPos(50, 50)).test(state));
        assertEquals(0, overworld.blocksAt(HERE).lightEmission(state, 0));
    }

    @Test
    void dropsRememberABlockThatWasJustRemoved() {
        Version brought = Version.ordinary(2);
        overworld.notes().put(BROUGHT, brought);
        assertEquals(brought, overworld.noteForDropsAt(BROUGHT));
        overworld.notes().put(BROUGHT, null);
        overworld.changes().record(BROUGHT, brought, null);
        assertEquals(brought, overworld.noteForDropsAt(BROUGHT));
    }
}
