package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.oskrrr.backrooms.features.dna.ItemVersions;
import dev.oskrrr.backrooms.features.dna.NoteTracker;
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
    private boolean backrooms$noteItemVersion(BlockItem item, BlockPlaceContext context, BlockState state, Operation<Boolean> original) {
        boolean isPlaced = original.call(item, context, state);
        if (isPlaced) {
            NoteTracker.onPlaced(context.getLevel(), context.getClickedPos(), ItemVersions.of(context.getItemInHand()));
        }
        return isPlaced;
    }
}
