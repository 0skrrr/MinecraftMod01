package dev.oskrrr.backrooms.features.rifts;

import dev.oskrrr.backrooms.features.layers.LayerTravel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;

public final class RiftPassage {
    private RiftPassage() {
    }

    public static boolean tryEnter(ServerPlayer player, Vec3 movement) {
        if (!LayerTravel.canTravel(player)) {
            return false;
        }
        return findEntered(player, movement)
                .filter(rift -> travel(player, rift, movement))
                .isPresent();
    }

    private static Optional<Rift> findEntered(ServerPlayer player, Vec3 movement) {
        List<Rift> candidates = RiftData.in(player.level())
                .map(index -> index.touchableFrom(player.chunkPosition().pack()))
                .orElse(List.of());
        if (candidates.isEmpty()) {
            return Optional.empty();
        }
        AABB bodyBefore = player.getBoundingBox().move(movement.reverse());
        return candidates.stream()
                .filter(rift -> rift.seam().isEnteredBy(bodyBefore, movement))
                .findFirst();
    }

    private static boolean travel(ServerPlayer player, Rift rift, Vec3 movement) {
        Vec3 velocity = RiftMomentum.beforeImpact(player.getKnownMovement(), movement);
        double fallDistance = player.fallDistance + Math.max(0.0, -movement.y);
        return LayerTravel.travel(player, rift.targetLayer(), velocity, fallDistance);
    }
}
