package dev.oskrrr.backrooms.mixin.minds;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.oskrrr.backrooms.features.minds.Mind;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.schedule.Activity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Brain.class)
public class BrainMixin {
    @Unique
    private Mind backrooms$mind = Mind.VANILLA;

    @Inject(method = "tick", at = @At("HEAD"))
    private void backrooms$rememberMind(ServerLevel level, LivingEntity body, CallbackInfo callback) {
        backrooms$mind = Mind.of(body);
    }

    @ModifyReturnValue(method = "activityRequirementsAreMet", at = @At("RETURN"))
    private boolean backrooms$forgetLostActivities(boolean vanilla, @Local(argsOnly = true) Activity activity) {
        return vanilla && backrooms$mind.stillDoes(activity);
    }
}
