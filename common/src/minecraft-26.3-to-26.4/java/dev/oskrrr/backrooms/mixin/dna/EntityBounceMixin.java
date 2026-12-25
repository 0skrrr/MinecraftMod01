package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.oskrrr.backrooms.features.dna.BlockBehaviours;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Entity.class)
public class EntityBounceMixin {
    @WrapOperation(
            method = "restituteMovementAfterCollisions*",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;setDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V")
    )
    private void backrooms$bounceOffMutatedBlock(Entity entity, Vec3 vanillaMovement, Operation<Void> move) {
        boolean isMutated = entity.verticalCollision
                && BlockBehaviours.replacesMovementAfterLanding(entity.level(), entity.getOnPosLegacy(), entity);
        move.call(entity, isMutated ? vanillaMovement.with(Direction.Axis.Y, entity.getDeltaMovement().y) : vanillaMovement);
    }
}
