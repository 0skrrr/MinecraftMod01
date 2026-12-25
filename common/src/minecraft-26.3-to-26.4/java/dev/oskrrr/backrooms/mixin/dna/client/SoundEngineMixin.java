package dev.oskrrr.backrooms.mixin.dna.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.oskrrr.backrooms.features.dna.client.WorldSounds;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SoundEngine.class)
public class SoundEngineMixin {
    @ModifyReturnValue(method = "calculatePitch", at = @At("RETURN"))
    private float backrooms$useMutatedPitch(float vanilla, @Local(argsOnly = true) SoundInstance sound) {
        return WorldSounds.pitch(sound, vanilla);
    }

    @ModifyExpressionValue(
            method = {"play", "playWithoutEvent"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resources/sounds/Sound;getAttenuationDistance(F)F")
    )
    private float backrooms$useMutatedEarshot(float vanilla, @Local(argsOnly = true) SoundInstance sound) {
        return WorldSounds.earshot(sound, Math.round(vanilla));
    }
}
