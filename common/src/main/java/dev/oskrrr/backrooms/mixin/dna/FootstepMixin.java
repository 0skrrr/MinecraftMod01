package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.oskrrr.backrooms.features.dna.CreatureBehaviours;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Entity.class)
public class FootstepMixin {
    @WrapOperation(
            method = "walkingStepSound",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;playStepSound(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V")
    )
    private void backrooms$walkWithMutatedFootsteps(Entity walker, BlockPos pos, BlockState ground, Operation<Void> vanilla) {
        if (!CreatureBehaviours.replacesFootstep(walker)) {
            vanilla.call(walker, pos, ground);
        }
    }
}
