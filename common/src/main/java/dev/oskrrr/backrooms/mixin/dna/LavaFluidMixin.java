package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.oskrrr.backrooms.features.dna.ElementSpreading;
import dev.oskrrr.backrooms.features.dna.FluidBehaviours;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.LavaFluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LavaFluid.class)
public class LavaFluidMixin {
    @WrapMethod(method = "randomTick")
    private void backrooms$lightFireOfSameVersion(ServerLevel level, BlockPos pos, FluidState fluid, RandomSource random, Operation<Void> vanilla) {
        ElementSpreading.from(level, pos, level.getBlockState(pos), () -> vanilla.call(level, pos, fluid, random));
    }

    @ModifyReturnValue(method = "canBeReplacedWith", at = @At("RETURN"))
    private boolean backrooms$stayNextToWater(
            boolean canBeReplaced,
            @Local(argsOnly = true, ordinal = 0) FluidState fluid,
            @Local(argsOnly = true) BlockGetter level,
            @Local(argsOnly = true) BlockPos pos
    ) {
        return canBeReplaced && !FluidBehaviours.ignoresWater(level, pos, fluid);
    }
}
