package dev.oskrrr.backrooms.fabric.mixin.dna;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.oskrrr.backrooms.features.dna.SoundBehaviours;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockItem.class)
public class PlaceSoundMixin {
    @WrapOperation(
            method = "place",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getSoundType()Lnet/minecraft/world/level/block/SoundType;")
    )
    private SoundType backrooms$placeMutatedSurface(BlockState state, Operation<SoundType> vanilla, @Local Level level, @Local BlockPos pos) {
        return SoundBehaviours.surface(level, pos, state, vanilla.call(state));
    }

    @WrapOperation(
            method = "place",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/BlockItem;getPlaceSound(Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/sounds/SoundEvent;")
    )
    private SoundEvent backrooms$useMutatedPlaceSound(
            BlockItem item, BlockState state, Operation<SoundEvent> vanilla, @Local Level level, @Local BlockPos pos) {
        SoundEvent sound = vanilla.call(item, state);
        SoundType surface = state.getSoundType();
        return sound.equals(surface.getPlaceSound()) ? SoundBehaviours.surface(level, pos, state, surface).getPlaceSound() : sound;
    }
}
