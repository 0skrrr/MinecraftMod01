package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.shared.game.Surface;
import dev.oskrrr.backrooms.shared.game.Surfaces;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;

public final class MutatedSurfaces {
    private MutatedSurfaces() {
    }

    public static BlockSoundSet at(BlockGetter level, BlockPos pos, BlockState state, BlockSoundSet vanilla) {
        Optional<Surface> mutated = SoundBehaviours.mutatedSurface(level, pos, state, () -> Surfaces.of(vanilla));
        return mutated.map(Surfaces::toVanilla).orElse(vanilla);
    }

    public static Optional<Holder<BlockSoundSet>> at(BlockGetter level, BlockPos pos, BlockState state, Optional<Holder<BlockSoundSet>> vanilla) {
        BlockSoundSet before = vanilla.map(Holder::value).orElse(BlockSoundSet.EMPTY);
        BlockSoundSet after = at(level, pos, state, before);
        return after == before ? vanilla : Optional.of(Holder.direct(after));
    }
}
