package dev.oskrrr.backrooms.features.behaviours;

import dev.oskrrr.backrooms.shared.game.Moves;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public record Encounter(Cause cause, LivingEntity entity) {
    Level level() {
        return entity.level();
    }

    boolean isPulse() {
        return cause.isPulseFor(entity);
    }

    void announceMovement() {
        if (!cause.isPredictedByClients()) {
            Moves.announceTo(entity);
        }
    }
}
