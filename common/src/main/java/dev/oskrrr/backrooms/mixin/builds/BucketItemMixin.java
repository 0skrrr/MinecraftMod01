package dev.oskrrr.backrooms.mixin.builds;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.oskrrr.backrooms.features.builds.PlacementTracker;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BucketItem.class)
public class BucketItemMixin {
    @WrapOperation(
            method = "emptyContents*",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z")
    )
    private boolean backrooms$trackEmptiedFluid(
            Level level, BlockPos pos, BlockState state, int flags, Operation<Boolean> original,
            @Local(argsOnly = true) LivingEntity user) {
        boolean isPlaced = original.call(level, pos, state, flags);
        if (isPlaced && user instanceof Player) {
            PlacementTracker.onPlaced(level, pos);
        }
        return isPlaced;
    }
}
