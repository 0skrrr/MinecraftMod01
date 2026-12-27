package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.features.layers.LayerKeys;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CropLightTest {
    private static final long SEED = 12345;

    @BeforeAll
    static void startMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static BlockGetter worldOf(ResourceKey<Level> dimension) {
        return new EmptyWorld(LevelDna.create(dimension, SEED, RegistryAccess.EMPTY));
    }

    @Test
    void cropsOfEveryLayerSurviveTheDark() {
        assertTrue(CropLight.isEnough(worldOf(LayerKeys.of(1)), false));
        assertTrue(CropLight.isEnough(worldOf(LayerKeys.of(300)), false));
    }

    @Test
    void cropsOutsideOfLayersNeedLight() {
        assertFalse(CropLight.isEnough(worldOf(Level.OVERWORLD), false));
        assertFalse(CropLight.isEnough(EmptyBlockGetter.INSTANCE, false));
        assertTrue(CropLight.isEnough(worldOf(Level.OVERWORLD), true));
    }

    private record EmptyWorld(LevelDna backrooms$dna) implements BlockGetter, DnaSource {
        @Override
        public BlockEntity getBlockEntity(BlockPos pos) {
            return EmptyBlockGetter.INSTANCE.getBlockEntity(pos);
        }

        @Override
        public BlockState getBlockState(BlockPos pos) {
            return EmptyBlockGetter.INSTANCE.getBlockState(pos);
        }

        @Override
        public FluidState getFluidState(BlockPos pos) {
            return EmptyBlockGetter.INSTANCE.getFluidState(pos);
        }

        @Override
        public int getHeight() {
            return EmptyBlockGetter.INSTANCE.getHeight();
        }

        @Override
        public int getMinY() {
            return EmptyBlockGetter.INSTANCE.getMinY();
        }
    }
}
