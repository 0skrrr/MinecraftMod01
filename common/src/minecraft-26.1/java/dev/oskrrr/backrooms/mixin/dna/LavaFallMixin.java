package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.oskrrr.backrooms.features.dna.FluidBehaviours;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.LavaFluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LavaFluid.class)
public class LavaFallMixin {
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
