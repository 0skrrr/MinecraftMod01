package dev.oskrrr.backrooms.mixin.dna.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.oskrrr.backrooms.features.dna.WorldBehaviours;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Particle.class)
public class ParticleMixin {
    @Shadow
    @Final
    protected ClientLevel level;

    @ModifyExpressionValue(method = "tick", at = @At(value = "FIELD", target = "Lnet/minecraft/client/particle/Particle;gravity:F"))
    private float backrooms$useMutatedGravity(float vanilla) {
        return (float) WorldBehaviours.gravity(level, vanilla);
    }
}
