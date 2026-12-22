package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.oskrrr.backrooms.features.dna.ElementSpreading;
import dev.oskrrr.backrooms.features.dna.FluidBehaviours;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LiquidBlock.class)
public class LiquidBlockMixin {
    @WrapOperation(
            method = {"onPlace", "updateShape", "neighborChanged"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/material/FlowingFluid;getTickDelay(Lnet/minecraft/world/level/LevelReader;)I")
    )
    private int backrooms$useDelayOfVersion(
            FlowingFluid fluid, LevelReader level, Operation<Integer> vanilla,
            @Local(argsOnly = true, ordinal = 0) BlockState state,
            @Local(argsOnly = true, ordinal = 0) BlockPos pos
    ) {
        return ElementSpreading.from(level, pos, state, () -> vanilla.call(fluid, level));
    }

    @WrapMethod(method = "shouldSpreadLiquid")
    private boolean backrooms$changeReaction(Level level, BlockPos pos, BlockState state, Operation<Boolean> vanilla) {
        return !FluidBehaviours.react(level, pos, () -> !vanilla.call(level, pos, state));
    }
}
