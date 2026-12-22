package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.oskrrr.backrooms.features.dna.ElementSpreading;
import dev.oskrrr.backrooms.features.dna.FireBehaviours;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(FireBlock.class)
public abstract class FireBlockMixin {
    @Shadow
    protected abstract boolean canBurn(BlockState state);

    @WrapMethod(method = "tick")
    private void backrooms$burnAsVersion(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, Operation<Void> vanilla) {
        ElementSpreading.from(level, pos, state, () -> vanilla.call(state, level, pos, random));
    }

    @WrapMethod(method = "onPlace")
    private void backrooms$startAsVersion(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMovedByPiston, Operation<Void> vanilla) {
        ElementSpreading.from(level, pos, state, () -> vanilla.call(state, level, pos, oldState, isMovedByPiston));
    }

    @WrapMethod(method = "updateShape")
    private BlockState backrooms$updateAsVersion(
            BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction direction,
            BlockPos neighbourPos, BlockState neighbour, RandomSource random, Operation<BlockState> vanilla) {
        return ElementSpreading.from(level, pos, state, () -> vanilla.call(state, level, ticks, pos, direction, neighbourPos, neighbour, random));
    }

    @WrapMethod(method = "canSurvive")
    private boolean backrooms$surviveAsVersion(BlockState state, LevelReader level, BlockPos pos, Operation<Boolean> vanilla) {
        return level.getBlockState(pos).getBlock() instanceof BaseFireBlock
                ? ElementSpreading.from(level, pos, state, () -> vanilla.call(state, level, pos))
                : vanilla.call(state, level, pos);
    }

    @ModifyExpressionValue(method = "getFireTickDelay", at = @At(value = "CONSTANT", args = "intValue=30"))
    private static int backrooms$changeDelay(int vanilla) {
        return FireBehaviours.delay();
    }

    @ModifyExpressionValue(method = "tick", at = @At(value = "CONSTANT", args = "intValue=100"))
    private int backrooms$changeRarityOfSpreading(int vanilla) {
        return FireBehaviours.rarityOfSpreading(vanilla);
    }

    @ModifyVariable(method = "checkBurnOut", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int backrooms$changeRarityOfBurning(int vanilla) {
        return FireBehaviours.rarityOfBurning(vanilla);
    }

    @ModifyReturnValue(method = "getIgniteOdds(Lnet/minecraft/world/level/block/state/BlockState;)I", at = @At("RETURN"))
    private int backrooms$changeWhatCatchesFire(int vanilla, @Local(argsOnly = true) BlockState state) {
        return FireBehaviours.chanceToCatchFire(state, vanilla);
    }

    @ModifyReturnValue(method = "getBurnOdds", at = @At("RETURN"))
    private int backrooms$changeWhatBurnsAway(int vanilla, @Local(argsOnly = true) BlockState state) {
        return FireBehaviours.chanceToBurnAway(state, vanilla);
    }

    @ModifyReturnValue(method = "isNearRain", at = @At("RETURN"))
    private boolean backrooms$ignoreRainWhenWaterproof(boolean isNearRain) {
        return isNearRain && FireBehaviours.isStoppedByRain();
    }

    @WrapOperation(
            method = "checkBurnOut",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;removeBlock(Lnet/minecraft/core/BlockPos;Z)Z")
    )
    private boolean backrooms$leaveSomethingBehind(Level level, BlockPos pos, boolean isMovedByPiston, Operation<Boolean> vanilla) {
        return FireBehaviours.leavesSomethingBehind(level, pos, this::canBurn) || vanilla.call(level, pos, isMovedByPiston);
    }
}
