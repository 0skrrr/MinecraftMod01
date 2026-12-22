package dev.oskrrr.backrooms.mixin.dna.client;

import com.llamalad7.mixinextras.sugar.Local;
import dev.oskrrr.backrooms.features.dna.ItemVersions;
import dev.oskrrr.backrooms.features.dna.client.Look;
import dev.oskrrr.backrooms.features.dna.client.Looks;
import net.minecraft.client.renderer.item.CuboidItemModelWrapper;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Mixin(CuboidItemModelWrapper.class)
public class CuboidItemModelWrapperMixin {
    @Shadow
    @Final
    private ModelRenderProperties properties;

    @ModifyArg(method = "update", at = @At(value = "INVOKE", target = "Ljava/util/List;addAll(Ljava/util/Collection;)Z"))
    private Collection<BakedQuad> backrooms$paintItem(
            Collection<BakedQuad> quads,
            @Local(argsOnly = true) ItemStackRenderState output,
            @Local(argsOnly = true) ItemStack item,
            @Local ItemStackRenderState.LayerRenderState layer
    ) {
        Optional<Look> look = Looks.of(ItemVersions.of(item));
        if (look.isEmpty()) {
            return quads;
        }
        output.appendModelIdentityElement(look.get().version());
        layer.setParticleMaterial(look.get().paint(properties.particleMaterial()));
        return look.get().paint((List<BakedQuad>) quads);
    }
}
