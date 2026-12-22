package dev.oskrrr.backrooms.mixin.minds;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.oskrrr.backrooms.features.dna.CreatureBehaviours;
import dev.oskrrr.backrooms.features.minds.ImplantedGoals;
import dev.oskrrr.backrooms.features.minds.Mind;
import dev.oskrrr.backrooms.features.minds.MindedMob;
import dev.oskrrr.backrooms.features.minds.Mindful;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.level.pathfinder.PathType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(Mob.class)
public class MobMixin implements MindedMob {
    @Shadow
    @Final
    protected GoalSelector goalSelector;

    @Shadow
    @Final
    protected GoalSelector targetSelector;

    @Unique
    private Mind backrooms$mind = Mind.VANILLA;

    @Unique
    private List<WrappedGoal> backrooms$implanted = List.of();

    @Inject(method = "<init>", at = @At("TAIL"))
    private void backrooms$wakeWithMutatedMind(CallbackInfo callback) {
        CreatureBehaviours.wakeNewborn((Mob) (Object) this);
    }

    @Override
    public Mind backrooms$mind() {
        return backrooms$mind;
    }

    @Override
    public void backrooms$useMind(Mind mind) {
        backrooms$implanted.forEach(goal -> goalSelector.removeGoal(goal.getGoal()));
        backrooms$mind = mind;
        ((Mindful) goalSelector).backrooms$obey(mind);
        ((Mindful) targetSelector).backrooms$obey(mind);
        backrooms$implanted = ImplantedGoals.of((Mob) (Object) this, mind);
        backrooms$implanted.forEach(goal -> goalSelector.addGoal(goal.getPriority(), goal.getGoal()));
    }

    @ModifyReturnValue(method = "getPathfindingMalus", at = @At("RETURN"))
    private float backrooms$judgeWithMutatedMind(float vanilla, @Local(argsOnly = true) PathType pathType) {
        return backrooms$mind.costOf(pathType, vanilla);
    }
}
