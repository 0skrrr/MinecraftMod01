package dev.oskrrr.backrooms.features.behaviours;

import dev.oskrrr.backrooms.shared.game.Moves;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.stream.IntStream;

final class MovementActions {
    private static final double FASTEST_RUSH = 0.8;
    private static final int TELEPORT_ATTEMPTS = 16;

    private MovementActions() {
    }

    static void drag(Encounter encounter, double factor) {
        LivingEntity entity = encounter.entity();
        entity.setDeltaMovement(entity.getDeltaMovement().multiply(factor, 1.0, factor));
    }

    static void rush(Encounter encounter, double factor) {
        LivingEntity entity = encounter.entity();
        Vec3 movement = entity.getDeltaMovement();
        double speed = movement.horizontalDistance();
        if (speed > 0.0 && speed < FASTEST_RUSH) {
            double allowed = Math.min(factor, FASTEST_RUSH / speed);
            entity.setDeltaMovement(movement.multiply(allowed, 1.0, allowed));
        }
    }

    static void launch(Encounter encounter, double speed) {
        LivingEntity entity = encounter.entity();
        Vec3 movement = entity.getDeltaMovement();
        entity.setDeltaMovement(movement.x, Math.max(movement.y, speed), movement.z);
        encounter.announceMovement();
    }

    static void teleport(Encounter encounter, double radius) {
        LivingEntity entity = encounter.entity();
        if (entity.isPassenger()) {
            return;
        }
        Level level = encounter.level();
        RandomSource random = entity.getRandom();
        for (int attempt = 0; attempt < TELEPORT_ATTEMPTS; attempt++) {
            double x = entity.getX() + Mth.nextDouble(random, -radius, radius);
            double y = Math.clamp(entity.getY() + Mth.nextDouble(random, -radius, radius), level.getMinY(), level.getMaxY());
            double z = entity.getZ() + Mth.nextDouble(random, -radius, radius);
            if (hasGroundWithin(radius, level, BlockPos.containing(x, y, z)) && Moves.teleport(entity, x, y, z)) {
                entity.resetFallDistance();
                level.playSound(null, entity.blockPosition(), SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.BLOCKS);
                return;
            }
        }
    }

    private static boolean hasGroundWithin(double depth, Level level, BlockPos pos) {
        return level.hasChunkAt(pos) && IntStream.rangeClosed(1, Mth.ceil(depth)).anyMatch(down -> Moves.canTeleportOnto(level.getBlockState(pos.below(down))));
    }
}
