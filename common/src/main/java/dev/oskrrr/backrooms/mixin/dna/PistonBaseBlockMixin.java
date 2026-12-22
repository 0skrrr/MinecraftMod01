package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import dev.oskrrr.backrooms.features.dna.NoteTracker;
import dev.oskrrr.backrooms.features.dna.Version;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Map;

@Mixin(PistonBaseBlock.class)
public class PistonBaseBlockMixin {
    @ModifyExpressionValue(
            method = "moveBlocks",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/piston/PistonStructureResolver;getToPush()Ljava/util/List;")
    )
    private List<BlockPos> backrooms$rememberVersions(
            List<BlockPos> pushed, @Local(argsOnly = true) Level level, @Share("noted") LocalRef<Map<BlockPos, Version>> noted) {
        noted.set(NoteTracker.notedAmong(level, pushed));
        return pushed;
    }

    @Inject(method = "moveBlocks", at = @At("TAIL"))
    private void backrooms$moveVersions(
            Level level, BlockPos pistonPos, Direction direction, boolean isExtending,
            CallbackInfoReturnable<Boolean> callback, @Share("noted") LocalRef<Map<BlockPos, Version>> noted) {
        NoteTracker.onPushed(level, noted.get(), isExtending ? direction : direction.getOpposite());
    }
}
