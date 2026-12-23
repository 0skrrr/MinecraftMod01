package dev.oskrrr.backrooms.features.minds;

import net.minecraft.world.entity.PathfinderMob;

final class HopGoal extends UrgeGoal {
    HopGoal(PathfinderMob mob) {
        super(mob, Flag.JUMP);
    }

    @Override
    boolean canBegin() {
        return mob.onGround();
    }

    @Override
    boolean canGoOn() {
        return true;
    }

    @Override
    void act() {
        if (mob.onGround() && isTimeToDecide()) {
            mob.getJumpControl().jump();
        }
    }
}
