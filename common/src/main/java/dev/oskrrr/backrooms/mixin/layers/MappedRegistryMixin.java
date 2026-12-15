package dev.oskrrr.backrooms.mixin.layers;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.serialization.Lifecycle;
import dev.oskrrr.backrooms.features.layers.WorldStability;
import net.minecraft.core.MappedRegistry;
import net.minecraft.resources.ResourceKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MappedRegistry.class)
public class MappedRegistryMixin {
    @ModifyExpressionValue(
            method = "register*",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/core/RegistrationInfo;lifecycle()Lcom/mojang/serialization/Lifecycle;")
    )
    private Lifecycle backrooms$trustOwnEntries(Lifecycle lifecycle, @Local(argsOnly = true) ResourceKey<?> key) {
        return WorldStability.isOwnContent(key) ? Lifecycle.stable() : lifecycle;
    }
}
