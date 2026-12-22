package dev.oskrrr.backrooms.features.minds;

import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

final class FleeGoal extends JourneyGoal {
    private static final double TOO_CLOSE = 10.0;
    private static final int FARTHEST_ESCAPE = 16;
    private static final int HIGHEST_ESCAPE = 7;

    private final Subject subject;

    FleeGoal(PathfinderMob mob, Subject subject) {
        super(mob, Flag.MOVE);
        this.subject = subject;
    }

    @Override
    Optional<Vec3> chooseDestination() {
        return subject.nearestTo(mob, TargetingConditions.forCombat())
                .filter(threat -> mob.closerThan(threat, TOO_CLOSE))
                .map(threat -> DefaultRandomPos.getPosAway(mob, FARTHEST_ESCAPE, HIGHEST_ESCAPE, threat.position()));
    }

    @Override
    double speed() {
        return running();
    }

    @Override
    int restingTicks() {
        return 0;
    }
}
