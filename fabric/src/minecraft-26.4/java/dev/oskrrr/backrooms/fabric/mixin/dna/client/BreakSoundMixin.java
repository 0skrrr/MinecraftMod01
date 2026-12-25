package dev.oskrrr.backrooms.fabric.mixin.dna.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.oskrrr.backrooms.features.dna.MutatedSurfaces;
import net.minecraft.client.renderer.LevelEventHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LevelEventHandler.class)
public class BreakSoundMixin {
    @WrapOperation(
            method = "levelEvent",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getSounds(Lnet/minecraft/world/level/LevelReader;)Lnet/minecraft/world/level/block/sounds/BlockSoundSet;")
    )
    private BlockSoundSet backrooms$breakMutatedSurface(BlockState state, LevelReader level, Operation<BlockSoundSet> vanilla, @Local(argsOnly = true) BlockPos pos) {
        return MutatedSurfaces.at(level, pos, state, vanilla.call(state, level));
    }
}
