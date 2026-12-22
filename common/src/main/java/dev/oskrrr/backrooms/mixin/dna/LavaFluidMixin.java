package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.oskrrr.backrooms.features.dna.ElementSpreading;
import dev.oskrrr.backrooms.features.dna.FluidBehaviours;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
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
            @Local(argsOnly = true) FluidState fluid,
            @Local(argsOnly = true) BlockGetter level,
            @Local(argsOnly = true) BlockPos pos
    ) {
        return canBeReplaced && !FluidBehaviours.ignoresWater(level, pos, fluid);
    }

    @WrapOperation(
            method = "spreadTo",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/LevelAccessor;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z")
    )
    private boolean backrooms$fallOntoWater(LevelAccessor accessor, BlockPos pos, BlockState stone, int flags, Operation<Boolean> vanilla) {
        return accessor instanceof Level level
                ? FluidBehaviours.fallOntoWater(level, pos, stone, product -> vanilla.call(accessor, pos, product, flags))
                : vanilla.call(accessor, pos, stone, flags);
    }
}
