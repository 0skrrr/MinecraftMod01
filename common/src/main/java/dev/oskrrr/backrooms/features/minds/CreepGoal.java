package dev.oskrrr.backrooms.features.minds;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import org.jspecify.annotations.Nullable;

final class CreepGoal extends UrgeGoal {
    private static final double RIGHT_BEHIND = 1.5;

    private @Nullable LivingEntity player;

    CreepGoal(PathfinderMob mob) {
        super(mob, Flag.MOVE, Flag.LOOK, Flag.JUMP);
    }

    @Override
    boolean canBegin() {
        player = Subject.PLAYERS.nearestTo(mob, TargetingConditions.forNonCombat()).orElse(null);
        return player != null;
    }

    @Override
    boolean canGoOn() {
        return player != null && player.canBeSeenByAnyone() && player.level() == mob.level()
                && mob.closerThan(player, mob.getAttributeValue(Attributes.FOLLOW_RANGE));
    }

    @Override
    void act() {
        mob.getLookControl().setLookAt(player);
        if (mob.closerThan(player, RIGHT_BEHIND + mob.getBbWidth()) || Gaze.isOn(mob)) {
            mob.getNavigation().stop();
        } else if (mob.getNavigation().isDone() || isTimeToDecide()) {
            mob.getNavigation().moveTo(player, walking());
        }
    }

    @Override
    public void stop() {
        super.stop();
        player = null;
    }
}
