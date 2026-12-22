package dev.oskrrr.backrooms.features.minds;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import org.jspecify.annotations.Nullable;

final class StareGoal extends UrgeGoal {
    private @Nullable LivingEntity player;

    StareGoal(PathfinderMob mob) {
        super(mob, Flag.MOVE, Flag.LOOK, Flag.JUMP);
    }

    @Override
    boolean canBegin() {
        player = Subject.PLAYERS.nearestTo(mob, TargetingConditions.forNonCombat()).orElse(null);
        return player != null;
    }

    @Override
    boolean canGoOn() {
        return player != null && player.canBeSeenByAnyone() && mob.getSensing().hasLineOfSight(player);
    }

    @Override
    void act() {
        mob.getNavigation().stop();
        mob.getLookControl().setLookAt(player);
    }

    @Override
    public void stop() {
        super.stop();
        player = null;
    }
}
