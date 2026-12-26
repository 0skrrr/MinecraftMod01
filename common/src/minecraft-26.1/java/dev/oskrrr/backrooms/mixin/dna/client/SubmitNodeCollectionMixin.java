package dev.oskrrr.backrooms.mixin.dna.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.oskrrr.backrooms.features.dna.client.CreatureLooks;
import dev.oskrrr.backrooms.features.dna.client.ShapedSubmit;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SubmitNodeCollection.class)
public class SubmitNodeCollectionMixin {
    @WrapOperation(
            method = "submitModel",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/feature/ModelFeatureRenderer$Storage;add(Lnet/minecraft/client/renderer/rendertype/RenderType;Lnet/minecraft/client/renderer/SubmitNodeStorage$ModelSubmit;)V"
            )
    )
    private void backrooms$changeLook(
            ModelFeatureRenderer.Storage storage, RenderType type, SubmitNodeStorage.ModelSubmit<?> submit, Operation<Void> vanilla
    ) {
        ((ShapedSubmit) (Object) submit).backrooms$useShape(CreatureLooks.shapeOf(submit.model()));
        vanilla.call(storage, CreatureLooks.paint(submit.model(), type), submit);
    }
}
