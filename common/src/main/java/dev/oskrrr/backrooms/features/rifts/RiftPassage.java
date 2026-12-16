package dev.oskrrr.backrooms.features.rifts;

import dev.oskrrr.backrooms.features.layers.Layers;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;

public final class RiftPassage {
    private static final float KEEP_CURRENT_ROTATION = 0.0F;

    private RiftPassage() {
    }

    public static boolean tryEnter(ServerPlayer player, Vec3 movement) {
        if (player.isSpectator() || !player.isAlive()) {
            return false;
        }
        return findEntered(player, movement)
                .map(rift -> Layers.getOrLoad(player.level().getServer(), rift.targetLayer()))
                .filter(destination -> destination != player.level())
                .filter(destination -> travel(player, destination, movement))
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

    private static boolean travel(ServerPlayer player, ServerLevel destination, Vec3 movement) {
        Vec3 velocity = RiftMomentum.beforeImpact(player.getKnownMovement(), movement);
        double fallDistance = player.fallDistance + Math.max(0.0, -movement.y);
        TeleportTransition transition = new TeleportTransition(
                destination,
                player.position(),
                velocity,
                KEEP_CURRENT_ROTATION,
                KEEP_CURRENT_ROTATION,
                Relative.ROTATION,
                TeleportTransition.DO_NOTHING
        );
        if (player.teleport(transition) == null) {
            return false;
        }
        player.fallDistance = fallDistance;
        return true;
    }
}
