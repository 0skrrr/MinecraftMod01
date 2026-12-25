package dev.oskrrr.backrooms.mixin.dna;

import dev.oskrrr.backrooms.features.dna.WorldBehaviours;
import net.minecraft.world.attribute.EnvironmentAttributeSystem;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnvironmentAttributeSystem.Builder.class)
public class EnvironmentAttributeSystemMixin {
    @Inject(method = "addDefaultLayers", at = @At("RETURN"))
    private void backrooms$addMutatedSurroundings(Level level, CallbackInfoReturnable<EnvironmentAttributeSystem.Builder> callback) {
        callback.getReturnValue().addConstantLayer(WorldBehaviours.surroundings(level));
    }
}
