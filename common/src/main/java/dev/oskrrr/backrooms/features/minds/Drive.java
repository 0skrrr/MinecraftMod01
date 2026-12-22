package dev.oskrrr.backrooms.features.minds;

import net.minecraft.world.entity.ai.behavior.AnimalMakeLove;
import net.minecraft.world.entity.ai.behavior.AnimalPanic;
import net.minecraft.world.entity.ai.behavior.FollowTemptation;
import net.minecraft.world.entity.ai.behavior.RandomLookAround;
import net.minecraft.world.entity.ai.behavior.VillagerMakeLove;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.BegGoal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.EatBlockGoal;
import net.minecraft.world.entity.ai.goal.FleeSunGoal;
import net.minecraft.world.entity.ai.goal.FollowFlockLeaderGoal;
import net.minecraft.world.entity.ai.goal.FollowMobGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.FollowPlayerRiddenEntityGoal;
import net.minecraft.world.entity.ai.goal.LandOnOwnersShoulderGoal;
import net.minecraft.world.entity.ai.goal.LlamaFollowCaravanGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveThroughVillageGoal;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.RestrictSunGoal;
import net.minecraft.world.entity.ai.goal.StrollThroughVillageGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.schedule.Activity;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public enum Drive {
    FEAR(1, Set.of(Activity.PANIC, Activity.AVOID, Activity.HIDE), List.of(
            PanicGoal.class, AvoidEntityGoal.class, FleeSunGoal.class, RestrictSunGoal.class, AnimalPanic.class)),
    HUNT(2, Set.of(Activity.FIGHT), List.of(NearestAttackableTargetGoal.class)),
    REVENGE(2, Set.of(), List.of(TargetGoal.class)),
    LOVE(3, Set.of(), List.of(BreedGoal.class, AnimalMakeLove.class, VillagerMakeLove.class)),
    APPETITE(3, Set.of(), List.of(TemptGoal.class, EatBlockGoal.class, BegGoal.class, FollowTemptation.class)),
    COMPANY(4, Set.of(Activity.MEET, Activity.PLAY), List.of(
            FollowParentGoal.class, FollowOwnerGoal.class, FollowMobGoal.class, FollowFlockLeaderGoal.class,
            FollowPlayerRiddenEntityGoal.class, LlamaFollowCaravanGoal.class, LandOnOwnersShoulderGoal.class)),
    ERRANDS(5, Set.of(Activity.WORK), List.of(MoveToBlockGoal.class)),
    WANDERING(6, Set.of(), List.of(RandomStrollGoal.class, StrollThroughVillageGoal.class, MoveThroughVillageGoal.class)),
    CURIOSITY(7, Set.of(), List.of(LookAtPlayerGoal.class, RandomLookAroundGoal.class, RandomLookAround.class));

    private static final ClassValue<Optional<Drive>> BEHIND = new ClassValue<>() {
        @Override
        protected Optional<Drive> computeValue(Class<?> action) {
            return Arrays.stream(values()).filter(drive -> drive.actions.stream().anyMatch(known -> known.isAssignableFrom(action))).findFirst();
        }
    };

    private final int priority;
    private final Set<Activity> activities;
    private final List<Class<?>> actions;

    Drive(int priority, Set<Activity> activities, List<Class<?>> actions) {
        this.priority = priority;
        this.activities = activities;
        this.actions = actions;
    }

    static Optional<Drive> behind(Class<?> action) {
        return BEHIND.get(action);
    }

    int priority() {
        return priority;
    }

    boolean leadsTo(Activity activity) {
        return activities.contains(activity);
    }
}
