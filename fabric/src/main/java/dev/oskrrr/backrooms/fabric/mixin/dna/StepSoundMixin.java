package dev.oskrrr.backrooms.fabric.mixin.dna;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.oskrrr.backrooms.features.dna.SoundBehaviours;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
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
    private static final String SOUND_TYPE = "Lnet/minecraft/world/level/block/state/BlockState;getSoundType()Lnet/minecraft/world/level/block/SoundType;";

    @Unique
    private BlockPos backrooms$ground = BlockPos.ZERO;

    @Shadow
    public abstract Level level();

    @Shadow
    protected abstract BlockPos getPrimaryStepSoundBlockPos(BlockPos affectingPos);

    @Inject(method = "walkingStepSound", at = @At("HEAD"))
    private void backrooms$rememberGround(BlockPos pos, BlockState ground, CallbackInfo callback) {
        backrooms$ground = pos;
    }

    @WrapOperation(method = "playStepSound", at = @At(value = "INVOKE", target = SOUND_TYPE))
    private SoundType backrooms$stepOnMutatedSurface(BlockState state, Operation<SoundType> vanilla, @Local(argsOnly = true) BlockPos pos) {
        return SoundBehaviours.surface(level(), pos, state, vanilla.call(state));
    }

    @WrapOperation(method = "playMuffledStepSound", at = @At(value = "INVOKE", target = SOUND_TYPE))
    private SoundType backrooms$stepOnMutatedGround(BlockState state, Operation<SoundType> vanilla) {
        return SoundBehaviours.surface(level(), backrooms$ground, state, vanilla.call(state));
    }

    @WrapOperation(method = "playCombinationStepSounds", at = @At(value = "INVOKE", target = SOUND_TYPE))
    private SoundType backrooms$stepOnMutatedCover(BlockState state, Operation<SoundType> vanilla) {
        return SoundBehaviours.surface(level(), getPrimaryStepSoundBlockPos(backrooms$ground), state, vanilla.call(state));
    }
}
