package dev.oskrrr.backrooms.mixin.dna;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.pathfinder.NodeEvaluator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NodeEvaluator.class)
public class NodeEvaluatorMixin {
    @Unique
    private static final int LARGEST_PLANNED_BODY = 5;

    @Shadow
    protected int entityWidth;

    @Shadow
    protected int entityHeight;

    @Shadow
    protected int entityDepth;

    @Inject(method = "prepare", at = @At("TAIL"))
    private void backrooms$planForSmallerGiants(PathNavigationRegion level, Mob entity, CallbackInfo callback) {
        entityWidth = Math.min(entityWidth, LARGEST_PLANNED_BODY);
        entityHeight = Math.min(entityHeight, LARGEST_PLANNED_BODY);
        entityDepth = Math.min(entityDepth, LARGEST_PLANNED_BODY);
    }
}
