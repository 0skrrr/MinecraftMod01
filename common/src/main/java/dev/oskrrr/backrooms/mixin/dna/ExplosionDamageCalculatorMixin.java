package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.oskrrr.backrooms.features.dna.LevelDna;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

@Mixin(ExplosionDamageCalculator.class)
public class ExplosionDamageCalculatorMixin {
    @ModifyReturnValue(method = "getBlockExplosionResistance", at = @At("RETURN"))
    private Optional<Float> backrooms$useMutatedResistance(
            Optional<Float> vanilla,
            @Local(argsOnly = true) BlockGetter level,
            @Local(argsOnly = true) BlockPos pos,
            @Local(argsOnly = true) BlockState block,
            @Local(argsOnly = true) FluidState fluid
    ) {
        return LevelDna.of(level).blocksAt(pos).changedExplosionResistance(block)
                .map(resistance -> Math.max(resistance, fluid.getExplosionResistance()))
                .or(() -> vanilla);
    }
}
