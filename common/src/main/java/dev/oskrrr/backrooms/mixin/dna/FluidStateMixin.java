package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.oskrrr.backrooms.features.dna.FluidBehaviours;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(FluidState.class)
public class FluidStateMixin {
    @WrapMethod(method = "entityInside")
    private void backrooms$touchMutatedFluid(Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effects, Operation<Void> vanilla) {
        if (!FluidBehaviours.replacesTouch(level, pos, (FluidState) (Object) this, entity)) {
            vanilla.call(level, pos, entity, effects);
        }
    }
}
