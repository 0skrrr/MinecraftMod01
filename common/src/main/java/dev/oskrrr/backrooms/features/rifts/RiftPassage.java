package dev.oskrrr.backrooms.features.rifts;

import dev.oskrrr.backrooms.features.layers.LayerTravel;
import dev.oskrrr.backrooms.features.layers.Layers;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;

public final class RiftPassage {
    private static final double NOT_FALLING = 0.0;

    private RiftPassage() {
    }

    public static boolean tryEnter(ServerPlayer player, Vec3 movement) {
        if (!LayerTravel.canTravel(player) || !RiftArrivals.hasLeftArrivalRift(player)) {
            return false;
        }
        return findEntered(player, movement)
                .filter(rift -> travel(player, rift, movement))
                .isPresent();
    }

    private static Optional<Rift> findEntered(ServerPlayer player, Vec3 movement) {
        AABB bodyBefore = player.getBoundingBox().move(movement.reverse());
        return RiftData.in(player.level())
                .map(index -> index.touchableAlong(bodyBefore.expandTowards(movement)))
                .orElse(List.of())
                .stream()
                .filter(rift -> rift.seam().isTouchedBy(bodyBefore, movement))
                .findFirst();
    }

    private static boolean travel(ServerPlayer player, Rift rift, Vec3 movement) {
        Vec3 velocity = RiftMomentum.beforeImpact(player.getKnownMovement(), movement);
        double fallDistance = player.fallDistance + Math.max(0.0, -movement.y);
        ServerLevel origin = player.level();
        boolean hasTravelled = returnToOtherEnd(player, rift, velocity, fallDistance)
                || LayerTravel.travel(player, rift.targetLayer(), velocity, fallDistance);
        if (hasTravelled) {
            RiftArrivals.markArrived(player);
            OtherEnds.openNear(origin, rift, player.level(), player.position());
        }
        return hasTravelled;
    }

    private static boolean returnToOtherEnd(ServerPlayer player, Rift rift, Vec3 velocity, double fallDistance) {
        if (!rift.isWayBack() || rift.otherEnd().isEmpty()) {
            return false;
        }
        ServerLevel destination = Layers.getOrLoad(player.level().getServer(), rift.targetLayer());
        RiftSeam exit = rift.otherEnd().get();
        RiftArrivals.loadChunksAround(destination, exit);
        return RiftArrivals.findSamePlace(destination, player, rift.seam(), exit)
                .map(arrival -> LayerTravel.moveTo(player, destination, arrival, velocity, fallDistance))
                .or(() -> RiftArrivals.findBeside(destination, exit)
                        .map(arrival -> LayerTravel.moveTo(player, destination, arrival, Vec3.ZERO, NOT_FALLING)))
                .orElse(false);
    }
}
