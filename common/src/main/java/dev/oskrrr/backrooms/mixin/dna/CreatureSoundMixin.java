package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.oskrrr.backrooms.features.dna.CreatureBehaviours;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Mob.class)
public class CreatureSoundMixin {
    @ModifyExpressionValue(
            method = "resetAmbientSoundTime",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;getAmbientSoundInterval()I")
    )
    private int backrooms$useMutatedSilence(int vanilla) {
        return CreatureBehaviours.silenceBetweenCries((Mob) (Object) this, vanilla);
    }
}
