package dev.oskrrr.backrooms.features.layers;

import dev.oskrrr.backrooms.features.hallways.HallwayArrival;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;

public final class LayerTravel {
    private static final float KEEP_CURRENT_ROTATION = 0.0F;
    private static final double NOT_FALLING = 0.0;

    private LayerTravel() {
    }

    public static boolean canTravel(ServerPlayer player) {
        return !player.isSpectator() && player.isAlive();
    }

    public static boolean travel(ServerPlayer player, int targetLayer, Vec3 velocity, double fallDistance) {
        ServerLevel destination = Layers.getOrLoad(player.level().getServer(), targetLayer);
        if (destination == player.level()) {
            return false;
        }
        if (targetLayer == Layers.OVERWORLD) {
            return OverworldArrival.findSafeSpot(destination, player.position())
                    .filter(arrival -> moveTo(player, destination, arrival, Vec3.ZERO, NOT_FALLING))
                    .isPresent();
        }
        Vec3 arrival = HallwayArrival.findOpenSpot(destination, player, player.position()).orElse(player.position());
        boolean isMovedAside = arrival.x != player.getX() || arrival.z != player.getZ();
        return isMovedAside
                ? moveTo(player, destination, arrival, Vec3.ZERO, NOT_FALLING)
                : moveTo(player, destination, arrival, velocity, fallDistance);
    }

    public static boolean moveTo(ServerPlayer player, ServerLevel destination, Vec3 arrival, Vec3 velocity, double fallDistance) {
        TeleportTransition transition = new TeleportTransition(
                destination,
                arrival,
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
