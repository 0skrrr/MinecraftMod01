package dev.oskrrr.backrooms.mixin.minds;

import dev.oskrrr.backrooms.features.minds.Mind;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.Behavior;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Behavior.class)
public class BehaviorMixin {
    @Inject(method = "tryStart", at = @At("HEAD"), cancellable = true)
    private void backrooms$forgetLostBehaviour(ServerLevel level, LivingEntity body, long time, CallbackInfoReturnable<Boolean> callback) {
        if (!Mind.of(body).stillDoes(getClass())) {
            callback.setReturnValue(false);
        }
    }
}
