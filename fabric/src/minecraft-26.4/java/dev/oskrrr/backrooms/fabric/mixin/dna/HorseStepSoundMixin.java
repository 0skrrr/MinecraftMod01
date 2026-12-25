package dev.oskrrr.backrooms.fabric.mixin.dna;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.oskrrr.backrooms.features.dna.MutatedSurfaces;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

@Mixin(AbstractHorse.class)
public class HorseStepSoundMixin {
    @WrapOperation(
            method = "playStepSound",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getSoundsAsHolder(Lnet/minecraft/world/level/LevelReader;)Ljava/util/Optional;")
    )
    private Optional<Holder<BlockSoundSet>> backrooms$rideOverMutatedSurface(
            BlockState state, LevelReader level, Operation<Optional<Holder<BlockSoundSet>>> vanilla, @Local(argsOnly = true) BlockPos pos) {
        return MutatedSurfaces.at(level, pos, state, vanilla.call(state, level));
    }
}
