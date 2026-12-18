package dev.oskrrr.backrooms.mixin.builds;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.oskrrr.backrooms.features.builds.PlacedBlockCarrier;
import dev.oskrrr.backrooms.features.builds.PlacementTracker;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FallingBlockEntity.class)
public class FallingBlockEntityMixin implements PlacedBlockCarrier {
    @Unique
    private static final String CARRIES_PLACED_BLOCK = "backrooms:carries_placed_block";

    @Unique
    private boolean backrooms$carriesPlacedBlock;

    @Override
    public void backrooms$carryPlacedBlock() {
        backrooms$carriesPlacedBlock = true;
    }

    @WrapOperation(
            method = "fall",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z")
    )
    private static boolean backrooms$pickUpPlacedBlock(
            Level level, BlockPos pos, BlockState state, int flags, Operation<Boolean> original, @Local FallingBlockEntity entity) {
        if (PlacementTracker.isPlaced(level, pos)) {
            ((PlacedBlockCarrier) entity).backrooms$carryPlacedBlock();
        }
        return original.call(level, pos, state, flags);
    }

    @WrapOperation(
            method = "tick",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z")
    )
    private boolean backrooms$putDownPlacedBlock(Level level, BlockPos pos, BlockState state, int flags, Operation<Boolean> original) {
        boolean hasLanded = original.call(level, pos, state, flags);
        if (hasLanded && backrooms$carriesPlacedBlock) {
            PlacementTracker.onPlaced(level, pos);
        }
        return hasLanded;
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void backrooms$savePlacedBlock(ValueOutput output, CallbackInfo callback) {
        output.putBoolean(CARRIES_PLACED_BLOCK, backrooms$carriesPlacedBlock);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void backrooms$loadPlacedBlock(ValueInput input, CallbackInfo callback) {
        backrooms$carriesPlacedBlock = input.getBooleanOr(CARRIES_PLACED_BLOCK, false);
    }
}
