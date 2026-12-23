package dev.oskrrr.backrooms.features.minds;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.IntStream;

final class SeekLightGoal extends JourneyGoal {
    private static final int PLACES_TO_COMPARE = 10;
    private static final int FARTHEST_PLACE = 12;
    private static final int HIGHEST_PLACE = 5;

    private final Wish wish;

    SeekLightGoal(PathfinderMob mob, Wish wish) {
        super(mob, Flag.MOVE);
        this.wish = wish;
    }

    @Override
    Optional<Vec3> chooseDestination() {
        return IntStream.range(0, PLACES_TO_COMPARE)
                .mapToObj(_ -> DefaultRandomPos.getPos(mob, FARTHEST_PLACE, HIGHEST_PLACE))
                .filter(Objects::nonNull)
                .max(Comparator.comparingInt(this::appealOf))
                .filter(place -> appealOf(place) > appealOf(mob.position()));
    }

    private int appealOf(Vec3 place) {
        int brightness = mob.level().getMaxLocalRawBrightness(BlockPos.containing(place));
        return wish == Wish.BRIGHT ? brightness : -brightness;
    }

    enum Wish {
        BRIGHT,
        DARK
    }
}
