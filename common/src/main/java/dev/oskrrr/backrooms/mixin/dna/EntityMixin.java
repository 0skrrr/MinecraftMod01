package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import dev.oskrrr.backrooms.features.dna.LevelDna;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(Entity.class)
public abstract class EntityMixin {
    @Shadow
    public abstract Level level();

    @ModifyArg(
            method = {"getBlockSpeedFactor", "getBlockJumpFactor"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;")
    )
    private BlockPos backrooms$rememberWhereItLooks(BlockPos pos, @Share("lookedAt") LocalRef<BlockPos> lookedAt) {
        lookedAt.set(pos);
        return pos;
    }

    @WrapOperation(
            method = "getBlockSpeedFactor",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;getSpeedFactor()F")
    )
    private float backrooms$useMutatedSpeedFactor(Block block, Operation<Float> vanilla, @Share("lookedAt") LocalRef<BlockPos> lookedAt) {
        return LevelDna.of(level()).blocksAt(lookedAt.get()).speedFactor(block, vanilla.call(block));
    }

    @WrapOperation(
            method = "getBlockJumpFactor",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;getJumpFactor()F")
    )
    private float backrooms$useMutatedJumpFactor(Block block, Operation<Float> vanilla, @Share("lookedAt") LocalRef<BlockPos> lookedAt) {
        return LevelDna.of(level()).blocksAt(lookedAt.get()).jumpFactor(block, vanilla.call(block));
    }
}
