package dev.oskrrr.backrooms.mixin.dna.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.oskrrr.backrooms.features.inventions.client.InventedLooks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.state.level.BlockBreakingRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LevelRenderer.class)
public class LevelRendererMixin {
    @ModifyExpressionValue(
            method = "submitBlockDestroyAnimation",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/block/BlockStateModelSet;get(Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/client/renderer/block/dispatch/BlockStateModel;")
    )
    private BlockStateModel backrooms$crackInventedShape(BlockStateModel model, @Local BlockBreakingRenderState state) {
        return InventedLooks.shapeAt(model, state.blockState(), Minecraft.getInstance().level, state.blockPos());
    }
}
