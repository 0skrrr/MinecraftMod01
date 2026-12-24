package dev.oskrrr.backrooms.mixin.dna.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.oskrrr.backrooms.features.dna.client.SteadyLights;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

@Mixin(Options.class)
public class OptionsMixin {
    @WrapOperation(
            method = "processOptions",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Options$FieldAccess;process(Ljava/lang/String;Lnet/minecraft/client/OptionInstance;)V")
    )
    private void backrooms$rememberSteadyLights(@Coerce Object file, String name, OptionInstance<?> option, Operation<Void> vanilla) {
        vanilla.call(file, name, option);
        if (name.equals(SteadyLights.NEIGHBOUR_IN_FILE)) {
            vanilla.call(file, SteadyLights.NAME_IN_FILE, SteadyLights.OPTION);
        }
    }
}
