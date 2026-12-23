package dev.oskrrr.backrooms.features.minds;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.util.GoalUtils;

import java.util.ArrayList;
import java.util.List;

public final class ImplantedGoals {
    private static final int DOOR_PRIORITY = 1;

    private ImplantedGoals() {
    }

    public static List<WrappedGoal> of(Mob mob, Mind mind) {
        List<WrappedGoal> goals = new ArrayList<>();
        if (mob instanceof PathfinderMob walker) {
            mind.urges().forEach((drive, urge) -> goals.add(new WrappedGoal(drive.priority(), urge.goalFor(walker))));
        }
        if (mind.opensDoors() && GoalUtils.hasGroundPathNavigation(mob)) {
            goals.add(new WrappedGoal(DOOR_PRIORITY, new OpenDoorGoal(mob, true)));
        }
        return List.copyOf(goals);
    }
}
