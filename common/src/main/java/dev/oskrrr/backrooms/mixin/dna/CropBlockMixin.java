package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.oskrrr.backrooms.features.dna.CropLight;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.CropBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(CropBlock.class)
public class CropBlockMixin {
    @ModifyReturnValue(method = "hasSufficientLight", at = @At("RETURN"))
    private static boolean backrooms$surviveInTheDark(boolean isEnoughInVanilla, @Local(argsOnly = true) LevelReader level) {
        return CropLight.isEnough(level, isEnoughInVanilla);
    }
}
