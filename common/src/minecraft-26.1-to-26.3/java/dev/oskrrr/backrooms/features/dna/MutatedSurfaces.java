package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.shared.game.Surface;
import dev.oskrrr.backrooms.shared.game.Surfaces;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;

public final class MutatedSurfaces {
    private MutatedSurfaces() {
    }

    public static SoundType at(BlockGetter level, BlockPos pos, BlockState state, SoundType vanilla) {
        Optional<Surface> mutated = SoundBehaviours.mutatedSurface(level, pos, state, () -> Surfaces.of(vanilla));
        return mutated.map(Surfaces::toVanilla).orElse(vanilla);
    }
}
