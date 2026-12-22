package dev.oskrrr.backrooms.mixin.minds;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.oskrrr.backrooms.features.minds.Mind;
import net.minecraft.world.level.pathfinder.NodeEvaluator;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(WalkNodeEvaluator.class)
public abstract class WalkNodeEvaluatorMixin extends NodeEvaluator {
    @ModifyExpressionValue(method = "tryFindFirstGroundNodeBelow", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;getMaxFallDistance()I"))
    private int backrooms$dareMutatedDrop(int vanilla) {
        return Mind.of(mob).deepestDrop(vanilla);
    }

    @ModifyExpressionValue(
            method = "getPathTypeWithinMobBB",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/pathfinder/WalkNodeEvaluator;canOpenDoors()Z")
    )
    private boolean backrooms$planToOpenDoors(boolean vanilla) {
        return vanilla || Mind.of(mob).opensDoors();
    }
}
