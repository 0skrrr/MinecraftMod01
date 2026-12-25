package dev.oskrrr.backrooms.mixin.builds;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import dev.oskrrr.backrooms.features.builds.PlacedBlockCarrier;
import dev.oskrrr.backrooms.features.builds.PlacementTracker;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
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
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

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

    @Inject(method = "fall", at = @At("HEAD"))
    private static void backrooms$readPlacement(
            Level level, BlockPos pos, BlockState state, CallbackInfoReturnable<FallingBlockEntity> callback, @Share("isPlaced") LocalBooleanRef isPlaced) {
        isPlaced.set(PlacementTracker.isPlaced(level, pos));
    }

    @Inject(method = "fall", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private static void backrooms$pickUpPlacedBlock(
            CallbackInfoReturnable<FallingBlockEntity> callback, @Local FallingBlockEntity entity, @Share("isPlaced") LocalBooleanRef isPlaced) {
        if (isPlaced.get()) {
            ((PlacedBlockCarrier) entity).backrooms$carryPlacedBlock();
        }
    }

    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;getChunkSource()Lnet/minecraft/server/level/ServerChunkCache;", ordinal = 0))
    private void backrooms$putDownPlacedBlock(CallbackInfo callback, @Local BlockPos pos, @Local ServerLevel level) {
        if (backrooms$carriesPlacedBlock) {
            PlacementTracker.onPlaced(level, pos);
        }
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
