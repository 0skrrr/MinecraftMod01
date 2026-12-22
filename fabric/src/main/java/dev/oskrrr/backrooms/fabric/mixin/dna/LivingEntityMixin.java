package dev.oskrrr.backrooms.fabric.mixin.dna;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.oskrrr.backrooms.features.dna.LevelDna;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
    @WrapOperation(
            method = "travelInAir",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;getFriction()F")
    )
    private float backrooms$useMutatedFriction(Block block, Operation<Float> vanilla) {
        Entity entity = (Entity) (Object) this;
        return LevelDna.of(entity.level()).blocksAt(entity.getBlockPosBelowThatAffectsMyMovement()).friction(block, vanilla.call(block));
    }
}
