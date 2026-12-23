package dev.oskrrr.backrooms.features.minds;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import org.jspecify.annotations.Nullable;

final class FollowGoal extends UrgeGoal {
    private static final double CLOSE_ENOUGH = 3.0;

    private final Subject subject;
    private @Nullable LivingEntity leader;

    FollowGoal(PathfinderMob mob, Subject subject) {
        super(mob, Flag.MOVE, Flag.LOOK);
        this.subject = subject;
    }

    @Override
    boolean canBegin() {
        leader = subject.nearestTo(mob, TargetingConditions.forNonCombat()).orElse(null);
        return leader != null;
    }

    @Override
    boolean canGoOn() {
        return leader != null && leader.canBeSeenByAnyone() && leader.level() == mob.level()
                && mob.closerThan(leader, mob.getAttributeValue(Attributes.FOLLOW_RANGE));
    }

    @Override
    void act() {
        mob.getLookControl().setLookAt(leader);
        if (mob.closerThan(leader, CLOSE_ENOUGH + mob.getBbWidth())) {
            mob.getNavigation().stop();
        } else if (isTimeToDecide()) {
            mob.getNavigation().moveTo(leader, walking());
        }
    }

    @Override
    public void stop() {
        super.stop();
        leader = null;
    }
}
