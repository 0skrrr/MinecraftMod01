package dev.oskrrr.backrooms.features.minds;

import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;

final class RunAroundGoal extends UrgeGoal {
    private static final int FARTHEST_PLACE = 10;
    private static final int HIGHEST_PLACE = 5;

    RunAroundGoal(PathfinderMob mob) {
        super(mob, Flag.MOVE);
    }

    @Override
    boolean canBegin() {
        return true;
    }

    @Override
    boolean canGoOn() {
        return true;
    }

    @Override
    void act() {
        if (mob.getNavigation().isDone() && isTimeToDecide()) {
            Vec3 place = DefaultRandomPos.getPos(mob, FARTHEST_PLACE, HIGHEST_PLACE);
            if (place != null) {
                mob.getNavigation().moveTo(place.x, place.y, place.z, running());
            }
        }
    }
}
