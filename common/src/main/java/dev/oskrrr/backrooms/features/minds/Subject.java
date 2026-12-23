package dev.oskrrr.backrooms.features.minds;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;

import java.util.List;
import java.util.Optional;

enum Subject {
    PLAYERS,
    OTHER_CREATURES,
    OWN_KIND;

    private static final double FARTHEST_CREATURE = 24.0;
    private static final double HEIGHT_DIFFERENCE = 8.0;

    Optional<LivingEntity> nearestTo(Mob mob, TargetingConditions conditions) {
        ServerLevel level = (ServerLevel) mob.level();
        double sight = mob.getAttributeValue(Attributes.FOLLOW_RANGE);
        if (this == PLAYERS) {
            return Optional.ofNullable(level.getNearestPlayer(conditions.range(sight), mob));
        }
        double range = Math.min(sight, FARTHEST_CREATURE);
        List<Mob> creatures = level.getEntitiesOfClass(
                Mob.class, mob.getBoundingBox().inflate(range, HEIGHT_DIFFERENCE, range),
                other -> other != mob && (other.getType() == mob.getType()) == (this == OWN_KIND));
        return Optional.ofNullable(level.getNearestEntity(creatures, conditions.range(range), mob, mob.getX(), mob.getY(), mob.getZ()));
    }
}
