package dev.oskrrr.backrooms.fabric.mixin.dna.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.oskrrr.backrooms.features.dna.SoundBehaviours;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientLevel.class)
public class HitSoundMixin {
    @WrapOperation(
            method = "playBreakingSound",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getSoundType()Lnet/minecraft/world/level/block/SoundType;")
    )
    private SoundType backrooms$hitMutatedSurface(BlockState state, Operation<SoundType> vanilla, @Local(argsOnly = true) BlockPos pos) {
        return SoundBehaviours.surface((ClientLevel) (Object) this, pos, state, vanilla.call(state));
    }
}
