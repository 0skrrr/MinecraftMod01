package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.oskrrr.backrooms.features.dna.WorldBehaviours;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public class LivingEntityWorldMixin {
    @ModifyReturnValue(method = "calculateFallPower", at = @At("RETURN"))
    private double backrooms$landInMutatedWorld(double vanilla, @Local(argsOnly = true) double fallDistance) {
        return WorldBehaviours.fallPower((LivingEntity) (Object) this, fallDistance, vanilla);
    }

    @ModifyReturnValue(method = "decreaseAirSupply", at = @At("RETURN"))
    private int backrooms$holdBreathInMutatedWorld(int vanilla, @Local(argsOnly = true) int before) {
        return WorldBehaviours.airAfterHolding((LivingEntity) (Object) this, before, vanilla);
    }

    @ModifyReturnValue(method = "increaseAirSupply", at = @At("RETURN"))
    private int backrooms$inhaleInMutatedWorld(int vanilla, @Local(argsOnly = true) int before) {
        return WorldBehaviours.airAfterInhaling((LivingEntity) (Object) this, before, vanilla);
    }
}
