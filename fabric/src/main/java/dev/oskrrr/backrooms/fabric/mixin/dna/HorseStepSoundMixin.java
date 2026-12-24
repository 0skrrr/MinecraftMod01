package dev.oskrrr.backrooms.fabric.mixin.dna;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.oskrrr.backrooms.features.dna.SoundBehaviours;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractHorse.class)
public class HorseStepSoundMixin {
    @WrapOperation(
            method = "playStepSound",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getSoundType()Lnet/minecraft/world/level/block/SoundType;")
    )
    private SoundType backrooms$rideOverMutatedSurface(BlockState state, Operation<SoundType> vanilla, @Local(argsOnly = true) BlockPos pos) {
        return SoundBehaviours.surface(((AbstractHorse) (Object) this).level(), pos, state, vanilla.call(state));
    }
}
