package dev.oskrrr.backrooms.neoforge.mixin.dna;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.oskrrr.backrooms.features.dna.LevelDna;
import dev.oskrrr.backrooms.features.dna.SoundBehaviours;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.extensions.IBlockStateExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = IBlockStateExtension.class, remap = false)
public interface IBlockStateExtensionMixin {
    @ModifyReturnValue(method = "getFriction", at = @At("RETURN"))
    private float backrooms$useMutatedFriction(float vanilla, @Local(argsOnly = true) LevelReader level, @Local(argsOnly = true) BlockPos pos) {
        return LevelDna.of(level).blocksAt(pos).friction(((BlockState) this).getBlock(), vanilla);
    }

    @ModifyReturnValue(method = "getLightEmission", at = @At("RETURN"))
    private int backrooms$useMutatedLight(int vanilla, @Local(argsOnly = true) BlockGetter level, @Local(argsOnly = true) BlockPos pos) {
        return LevelDna.of(level).blocksAt(pos).lightEmission((BlockState) this, vanilla);
    }

    @ModifyReturnValue(method = "getSoundType", at = @At("RETURN"))
    private SoundType backrooms$useMutatedSurface(SoundType vanilla, @Local(argsOnly = true) LevelReader level, @Local(argsOnly = true) BlockPos pos) {
        return SoundBehaviours.surface(level, pos, (BlockState) this, vanilla);
    }
}
