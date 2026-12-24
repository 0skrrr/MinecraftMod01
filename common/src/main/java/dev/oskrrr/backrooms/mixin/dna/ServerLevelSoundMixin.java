package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.oskrrr.backrooms.features.dna.WorldBehaviours;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerLevel.class)
public class ServerLevelSoundMixin {
    @ModifyExpressionValue(
            method = "playSeededSound*",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/sounds/SoundEvent;getRange(F)F")
    )
    private float backrooms$sendSoundsAsFarAsTheyCarry(float vanilla) {
        return Math.max(vanilla, WorldBehaviours.earshot((ServerLevel) (Object) this, vanilla));
    }
}
