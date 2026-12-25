package dev.oskrrr.backrooms.mixin.dna.client;

import com.llamalad7.mixinextras.sugar.Local;
import dev.oskrrr.backrooms.features.dna.client.Look;
import dev.oskrrr.backrooms.features.inventions.client.InventedLooks;
import net.minecraft.client.renderer.item.CuboidItemModelWrapper;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.Optional;

@Mixin(CuboidItemModelWrapper.class)
public class CuboidItemModelWrapperMixin {
    @Shadow
    @Final
    private ModelRenderProperties properties;

    @ModifyArg(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState$LayerRenderState;setQuads(Lnet/minecraft/client/resources/model/geometry/ItemQuads;)V"))
    private ItemQuads backrooms$paintItem(
            ItemQuads quads,
            @Local(argsOnly = true) ItemStackRenderState output,
            @Local(argsOnly = true) ItemStack item,
            @Local ItemStackRenderState.LayerRenderState layer
    ) {
        Optional<Look> look = InventedLooks.of(item);
        if (look.isEmpty()) {
            return quads;
        }
        output.appendModelIdentityElement(look.get());
        layer.setParticleMaterial(look.get().paint(properties.particleMaterial()));
        return ItemQuads.split(look.get().paint(quads.all()));
    }
}
