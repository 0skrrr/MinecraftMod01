package dev.oskrrr.backrooms.mixin.builds;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.oskrrr.backrooms.features.builds.PlacementTracker;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.FireChargeItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FireChargeItem.class)
public class FireChargeItemMixin {
    @WrapOperation(
            method = "useOn",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z")
    )
    private boolean backrooms$trackLitFire(
            Level level, BlockPos pos, BlockState state, Operation<Boolean> original,
            @Local(argsOnly = true) UseOnContext context) {
        boolean isPlaced = original.call(level, pos, state);
        PlacementTracker.onFireLit(context, pos, isPlaced);
        return isPlaced;
    }
}
