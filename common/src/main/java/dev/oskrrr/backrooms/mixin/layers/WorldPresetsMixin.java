package dev.oskrrr.backrooms.mixin.layers;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.oskrrr.backrooms.features.layers.BackroomsWorldType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

@Mixin(WorldPresets.class)
public class WorldPresetsMixin {
    @ModifyReturnValue(method = "fromSettings", at = @At("RETURN"))
    private static Optional<ResourceKey<WorldPreset>> backrooms$recogniseBackrooms(Optional<ResourceKey<WorldPreset>> vanilla, @Local(argsOnly = true) WorldDimensions dimensions) {
        return BackroomsWorldType.isChosenIn(dimensions) ? Optional.of(BackroomsWorldType.PRESET) : vanilla;
    }
}
