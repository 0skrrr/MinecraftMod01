package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.oskrrr.backrooms.features.dna.LevelDna;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Entity.class)
public abstract class EntityMixin {
    @Shadow
    public abstract Level level();

    @WrapOperation(
            method = "getBlockSpeedFactor",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;getSpeedFactor()F")
    )
    private float backrooms$useMutatedSpeedFactor(Block block, Operation<Float> vanilla) {
        return LevelDna.of(level()).blocks().speedFactor(block, vanilla.call(block));
    }

    @WrapOperation(
            method = "getBlockJumpFactor",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;getJumpFactor()F")
    )
    private float backrooms$useMutatedJumpFactor(Block block, Operation<Float> vanilla) {
        return LevelDna.of(level()).blocks().jumpFactor(block, vanilla.call(block));
    }
}
