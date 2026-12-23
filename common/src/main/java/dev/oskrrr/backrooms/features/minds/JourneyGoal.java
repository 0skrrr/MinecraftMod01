package dev.oskrrr.backrooms.features.minds;

import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

abstract class JourneyGoal extends UrgeGoal {
    private static final double ARRIVED = 1.0;

    private @Nullable Vec3 destination;

    JourneyGoal(PathfinderMob mob, Flag... flags) {
        super(mob, flags);
    }

    abstract Optional<Vec3> chooseDestination();

    double speed() {
        return walking();
    }

    @Override
    final boolean canBegin() {
        destination = chooseDestination().orElse(null);
        return destination != null;
    }

    @Override
    public void start() {
        super.start();
        travel();
    }

    final void travel() {
        if (destination != null && !destination.closerThan(mob.position(), ARRIVED)) {
            mob.getNavigation().moveTo(destination.x, destination.y, destination.z, 0, speed());
        }
    }

    @Override
    boolean canGoOn() {
        return !mob.getNavigation().isDone();
    }

    @Override
    void act() {
    }
}
