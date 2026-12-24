package dev.oskrrr.backrooms.mixin.dna;

import dev.oskrrr.backrooms.features.dna.WorldBehaviours;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public class PlayerWorldMixin {
    @ModifyVariable(method = "causeFoodExhaustion", at = @At("HEAD"), argsOnly = true)
    private float backrooms$getHungryInMutatedWorld(float vanilla) {
        return WorldBehaviours.exhaustion((Player) (Object) this, vanilla);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void backrooms$pantInThinAir(CallbackInfo callback) {
        WorldBehaviours.pant((Player) (Object) this);
    }
}
