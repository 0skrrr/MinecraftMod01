package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.oskrrr.backrooms.features.dna.FluidBehaviours;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.LavaFluid;
import net.minecraft.world.level.material.WaterFluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({WaterFluid.class, LavaFluid.class})
public class FluidNumbersMixin {
    @ModifyReturnValue(method = "getTickDelay", at = @At("RETURN"))
    private int backrooms$changeDelay(int vanilla) {
        return FluidBehaviours.delay((FlowingFluid) (Object) this, vanilla);
    }

    @ModifyReturnValue(method = "getDropOff", at = @At("RETURN"))
    private int backrooms$changeDropOff(int vanilla) {
        return FluidBehaviours.dropOff((FlowingFluid) (Object) this, vanilla);
    }

    @ModifyReturnValue(method = "getSlopeFindDistance", at = @At("RETURN"))
    private int backrooms$changeSight(int vanilla) {
        return FluidBehaviours.sight((FlowingFluid) (Object) this, vanilla);
    }

    @ModifyReturnValue(method = "canConvertToSource", at = @At("RETURN"))
    private boolean backrooms$changeSourceMaking(boolean vanilla) {
        return FluidBehaviours.makesSources((FlowingFluid) (Object) this, vanilla);
    }
}
