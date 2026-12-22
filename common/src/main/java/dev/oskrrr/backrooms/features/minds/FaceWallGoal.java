package dev.oskrrr.backrooms.features.minds;

import net.minecraft.core.Direction;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.Comparator;
import java.util.Optional;

final class FaceWallGoal extends JourneyGoal {
    private static final double FARTHEST_WALL = 12.0;

    private @Nullable Vec3 wall;

    FaceWallGoal(PathfinderMob mob) {
        super(mob, Flag.MOVE, Flag.LOOK);
    }

    @Override
    Optional<Vec3> chooseDestination() {
        Optional<BlockHitResult> nearest = Direction.Plane.HORIZONTAL.stream()
                .map(this::lookTowards)
                .filter(hit -> hit.getType() == HitResult.Type.BLOCK)
                .min(Comparator.comparingDouble(hit -> hit.getLocation().distanceToSqr(mob.getEyePosition())));
        wall = nearest.map(HitResult::getLocation).orElse(null);
        return nearest.map(this::inFrontOf);
    }

    private BlockHitResult lookTowards(Direction direction) {
        Vec3 eyes = mob.getEyePosition();
        Vec3 end = eyes.add(direction.getUnitVec3().scale(FARTHEST_WALL));
        return mob.level().clip(new ClipContext(eyes, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mob));
    }

    private Vec3 inFrontOf(BlockHitResult hit) {
        Vec3 spot = hit.getLocation().add(hit.getDirection().getUnitVec3().scale(mob.getBbWidth()));
        return new Vec3(spot.x, mob.getY(), spot.z);
    }

    @Override
    boolean canGoOn() {
        return wall != null;
    }

    @Override
    void act() {
        mob.getLookControl().setLookAt(wall);
    }
}
