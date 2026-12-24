package dev.oskrrr.backrooms.mixin.dna.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.oskrrr.backrooms.features.inventions.client.InventedLooks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.feature.BlockFeatureRenderer;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockFeatureRenderer.class)
public class BlockFeatureRendererMixin {
    @ModifyExpressionValue(
            method = "renderMovingBlockSubmits",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/block/BlockStateModelSet;get(Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/client/renderer/block/dispatch/BlockStateModel;")
    )
    private BlockStateModel backrooms$paintMovingBlock(BlockStateModel model, @Local BlockState state) {
        return InventedLooks.ordinaryModelIn(model, state, Minecraft.getInstance().level);
    }
}
