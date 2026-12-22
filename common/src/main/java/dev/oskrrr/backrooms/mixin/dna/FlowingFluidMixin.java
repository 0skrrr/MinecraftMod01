package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.oskrrr.backrooms.features.dna.ElementSpreading;
import dev.oskrrr.backrooms.features.dna.FireBehaviours;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FlowingFluid.class)
public class FlowingFluidMixin {
    @WrapMethod(method = "tick")
    private void backrooms$flowAsVersion(ServerLevel level, BlockPos pos, BlockState state, FluidState fluid, Operation<Void> vanilla) {
        ElementSpreading.from(level, pos, state, () -> vanilla.call(level, pos, state, fluid));
    }

    @ModifyReturnValue(method = {"canMaybePassThrough", "isWaterHole"}, at = @At("RETURN"))
    private boolean backrooms$stopAtWaterproofFire(
            boolean canPass,
            @Local(argsOnly = true) BlockGetter level,
            @Local(argsOnly = true, ordinal = 1) BlockPos target,
            @Local(argsOnly = true, ordinal = 1) BlockState targetState
    ) {
        return canPass && !FireBehaviours.keepsFluidOut(level, target, targetState);
    }
}
