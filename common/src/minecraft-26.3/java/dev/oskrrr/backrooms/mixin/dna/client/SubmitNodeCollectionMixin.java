package dev.oskrrr.backrooms.mixin.dna.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.oskrrr.backrooms.features.dna.client.CreatureLooks;
import dev.oskrrr.backrooms.features.dna.client.ShapedSubmit;
import dev.oskrrr.backrooms.features.inventions.client.InventedLooks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(SubmitNodeCollection.class)
public class SubmitNodeCollectionMixin {
    @ModifyVariable(method = "submitModel", at = @At("HEAD"), argsOnly = true)
    private RenderType backrooms$paintModel(RenderType type, @Local(argsOnly = true) Model<?> model) {
        return CreatureLooks.paint(model, type);
    }

    @ModifyExpressionValue(
            method = {"submitModel", "submitCrumblingOverlay"},
            at = @At(value = "NEW", target = "net/minecraft/client/renderer/feature/ModelFeatureRenderer$Submit")
    )
    private ModelFeatureRenderer.Submit<?> backrooms$rememberShape(ModelFeatureRenderer.Submit<?> submit) {
        ((ShapedSubmit) (Object) submit).backrooms$useShape(CreatureLooks.shapeOf(submit.model()));
        return submit;
    }

    @ModifyExpressionValue(
            method = "submitMovingBlock",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/block/BlockStateModelSet;get(Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/client/renderer/block/dispatch/BlockStateModel;")
    )
    private BlockStateModel backrooms$sortMovingBlock(BlockStateModel model, @Local(argsOnly = true) MovingBlockRenderState block) {
        return InventedLooks.ordinaryModelIn(model, block.blockState, Minecraft.getInstance().level);
    }
}
