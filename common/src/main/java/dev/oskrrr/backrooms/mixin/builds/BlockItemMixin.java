package dev.oskrrr.backrooms.mixin.builds;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.oskrrr.backrooms.features.builds.PlacementTracker;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockItem.class)
public class BlockItemMixin {
    @WrapOperation(
            method = "place",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/BlockItem;placeBlock(Lnet/minecraft/world/item/context/BlockPlaceContext;Lnet/minecraft/world/level/block/state/BlockState;)Z")
    )
    private boolean backrooms$trackPlacedBlock(BlockItem item, BlockPlaceContext context, BlockState state, Operation<Boolean> original) {
        boolean isPlaced = original.call(item, context, state);
        if (isPlaced && context.getPlayer() != null) {
            PlacementTracker.onPlaced(context.getLevel(), context.getClickedPos());
        }
        return isPlaced;
    }
}
