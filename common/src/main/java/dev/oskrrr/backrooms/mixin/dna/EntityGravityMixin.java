package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.oskrrr.backrooms.features.dna.WorldBehaviours;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Entity.class)
public abstract class EntityGravityMixin {
    @Shadow
    public abstract Level level();

    @ModifyReturnValue(method = "getGravity", at = @At("RETURN"))
    private double backrooms$useMutatedGravity(double vanilla) {
        return WorldBehaviours.gravity(level(), vanilla);
    }
}
