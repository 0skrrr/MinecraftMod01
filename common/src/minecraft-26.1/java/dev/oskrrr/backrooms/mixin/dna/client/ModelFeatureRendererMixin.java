package dev.oskrrr.backrooms.mixin.dna.client;

import com.llamalad7.mixinextras.sugar.Local;
import dev.oskrrr.backrooms.features.dna.client.Body;
import dev.oskrrr.backrooms.features.dna.client.ShapedSubmit;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelFeatureRenderer.class)
public class ModelFeatureRendererMixin {
    @Unique
    private Body.Pose backrooms$vanillaPose = Body.Pose.UNCHANGED;

    @Inject(
            method = "renderModel",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/Model;setupAnim(Ljava/lang/Object;)V", shift = At.Shift.AFTER)
    )
    private void backrooms$takeShape(CallbackInfo callback, @Local(argsOnly = true) SubmitNodeStorage.ModelSubmit<?> submit) {
        backrooms$vanillaPose = Body.takeShape(submit.model(), ((ShapedSubmit) (Object) submit).backrooms$shape());
    }

    @Inject(method = "renderModel", at = @At("RETURN"))
    private void backrooms$returnToVanilla(CallbackInfo callback) {
        backrooms$vanillaPose.undo();
    }
}
