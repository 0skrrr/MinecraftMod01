package dev.oskrrr.backrooms.features.dna;

import net.minecraft.world.level.BlockGetter;

public final class CropLight {
    private CropLight() {
    }

    public static boolean isEnough(BlockGetter level, boolean isEnoughInVanilla) {
        return isEnoughInVanilla || LevelDna.of(level).isMutated();
    }
}
