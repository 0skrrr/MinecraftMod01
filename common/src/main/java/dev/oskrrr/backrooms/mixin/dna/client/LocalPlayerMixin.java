package dev.oskrrr.backrooms.mixin.dna.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.oskrrr.backrooms.features.dna.WorldBehaviours;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LocalPlayer.class)
public class LocalPlayerMixin {
    @ModifyReturnValue(method = "canStartSprinting", at = @At("RETURN"))
    private boolean backrooms$catchBreathBeforeRunning(boolean vanilla) {
        return vanilla && WorldBehaviours.canStartRunning((LocalPlayer) (Object) this);
    }

    @ModifyReturnValue(method = "shouldStopRunSprinting", at = @At("RETURN"))
    private boolean backrooms$stopRunningOutOfBreath(boolean vanilla) {
        return vanilla || !WorldBehaviours.canKeepRunning((LocalPlayer) (Object) this);
    }
}
