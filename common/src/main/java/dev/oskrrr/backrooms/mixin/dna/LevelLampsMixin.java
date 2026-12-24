package dev.oskrrr.backrooms.mixin.dna;

import dev.oskrrr.backrooms.features.dna.Lamps;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Level.class)
public class LevelLampsMixin {
    @Inject(method = "tickBlockEntities", at = @At("HEAD"))
    private void backrooms$switchLamps(CallbackInfo callback) {
        Lamps.tick((Level) (Object) this);
    }
}
