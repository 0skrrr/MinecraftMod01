package dev.oskrrr.backrooms.fabric.mixin.dna;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.oskrrr.backrooms.features.dna.MutatedSurfaces;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class StepSoundMixin {
    @Unique
    private static final String SOUNDS = "Lnet/minecraft/world/level/block/state/BlockState;getSounds(Lnet/minecraft/world/level/LevelReader;)Lnet/minecraft/world/level/block/sounds/BlockSoundSet;";

    @Unique
    private BlockPos backrooms$ground = BlockPos.ZERO;

    @Shadow
    protected abstract BlockPos getPrimaryStepSoundBlockPos(BlockPos affectingPos);

    @Inject(method = "walkingStepSound", at = @At("HEAD"))
    private void backrooms$rememberGround(BlockPos pos, BlockState ground, CallbackInfo callback) {
        backrooms$ground = pos;
    }

    @WrapOperation(method = "playStepSound", at = @At(value = "INVOKE", target = SOUNDS))
    private BlockSoundSet backrooms$stepOnMutatedSurface(BlockState state, LevelReader level, Operation<BlockSoundSet> vanilla, @Local(argsOnly = true) BlockPos pos) {
        return MutatedSurfaces.at(level, pos, state, vanilla.call(state, level));
    }

    @WrapOperation(method = "playMuffledStepSound", at = @At(value = "INVOKE", target = SOUNDS))
    private BlockSoundSet backrooms$stepOnMutatedGround(BlockState state, LevelReader level, Operation<BlockSoundSet> vanilla) {
        return MutatedSurfaces.at(level, backrooms$ground, state, vanilla.call(state, level));
    }

    @WrapOperation(method = "playCombinationStepSounds", at = @At(value = "INVOKE", target = SOUNDS))
    private BlockSoundSet backrooms$stepOnMutatedCover(BlockState state, LevelReader level, Operation<BlockSoundSet> vanilla) {
        return MutatedSurfaces.at(level, getPrimaryStepSoundBlockPos(backrooms$ground), state, vanilla.call(state, level));
    }
}
