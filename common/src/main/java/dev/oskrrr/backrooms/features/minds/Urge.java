package dev.oskrrr.backrooms.features.minds;

import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.function.Function;

public enum Urge {
    FLEE_FROM_PLAYERS(mob -> new FleeGoal(mob, Subject.PLAYERS)),
    FLEE_FROM_OTHERS(mob -> new FleeGoal(mob, Subject.OTHER_CREATURES)),
    FLEE_FROM_OWN_KIND(mob -> new FleeGoal(mob, Subject.OWN_KIND)),
    FOLLOW_PLAYERS(mob -> new FollowGoal(mob, Subject.PLAYERS)),
    FOLLOW_OTHERS(mob -> new FollowGoal(mob, Subject.OTHER_CREATURES)),
    FOLLOW_OWN_KIND(mob -> new FollowGoal(mob, Subject.OWN_KIND)),
    HUNT_PLAYERS(mob -> new HuntGoal(mob, Subject.PLAYERS)),
    HUNT_OTHERS(mob -> new HuntGoal(mob, Subject.OTHER_CREATURES)),
    HUNT_OWN_KIND(mob -> new HuntGoal(mob, Subject.OWN_KIND)),
    STARE_AT_PLAYERS(StareGoal::new),
    CREEP_UP_ON_PLAYERS(CreepGoal::new),
    FACE_A_WALL(FaceWallGoal::new),
    SEEK_LIGHT(mob -> new SeekLightGoal(mob, SeekLightGoal.Wish.BRIGHT)),
    SEEK_DARKNESS(mob -> new SeekLightGoal(mob, SeekLightGoal.Wish.DARK)),
    RUN_AROUND(RunAroundGoal::new),
    HOP(HopGoal::new);

    private final Function<PathfinderMob, Goal> goal;

    Urge(Function<PathfinderMob, Goal> goal) {
        this.goal = goal;
    }

    Goal goalFor(PathfinderMob mob) {
        return goal.apply(mob);
    }
}
