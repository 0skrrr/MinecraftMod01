package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.oskrrr.backrooms.features.dna.BlockBehaviours;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Entity.class)
public class EntityBehaviourMixin {
    @WrapOperation(
            method = {"applyEffectsFromBlocks(Ljava/util/List;)V", "applyEffectsFromBlocks(Ljava/util/List;Z)V"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;stepOn(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/entity/Entity;)V")
    )
    private void backrooms$stepOnMutatedBlock(Block block, Level level, BlockPos pos, BlockState state, Entity entity, Operation<Void> vanilla) {
        if (!BlockBehaviours.replacesStep(level, pos, state, entity)) {
            vanilla.call(block, level, pos, state, entity);
        }
    }

    @WrapOperation(
            method = "checkFallDamage",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;fallOn(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/Entity;D)V")
    )
    private void backrooms$landOnMutatedBlock(Block block, Level level, BlockState state, BlockPos pos, Entity entity, double fallDistance, Operation<Void> vanilla) {
        if (!BlockBehaviours.replacesLanding(level, pos, state, entity, fallDistance)) {
            vanilla.call(block, level, state, pos, entity, fallDistance);
        }
    }
}
