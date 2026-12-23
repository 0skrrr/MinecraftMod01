package dev.oskrrr.backrooms.mixin.minds;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.oskrrr.backrooms.features.minds.Mind;
import dev.oskrrr.backrooms.features.minds.Mindful;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Set;

@Mixin(GoalSelector.class)
public class GoalSelectorMixin implements Mindful {
    @Shadow
    @Final
    private Set<WrappedGoal> availableGoals;

    @Unique
    private Mind backrooms$mind = Mind.VANILLA;

    @Override
    public void backrooms$obey(Mind mind) {
        backrooms$mind = mind;
        availableGoals.stream().filter(goal -> !mind.stillDoes(goal.getGoal().getClass())).forEach(WrappedGoal::stop);
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/goal/WrappedGoal;canUse()Z"))
    private boolean backrooms$forgetLostGoals(WrappedGoal goal, Operation<Boolean> vanilla) {
        return backrooms$mind.stillDoes(goal.getGoal().getClass()) && vanilla.call(goal);
    }
}
