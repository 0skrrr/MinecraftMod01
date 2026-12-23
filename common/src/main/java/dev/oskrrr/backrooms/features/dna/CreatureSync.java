package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.shared.services.Services;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public final class CreatureSync {
    private CreatureSync() {
    }

    public static void onSeen(Entity entity, ServerPlayer player) {
        if (entity instanceof LivingEntity && !EntityVersions.of(entity).equals(Version.VANILLA)) {
            Services.NETWORK.sendToPlayer(player, payload(entity));
        }
    }

    static void onChanged(LivingEntity creature) {
        if (creature.level() instanceof ServerLevel level && level.getEntity(creature.getId()) == creature) {
            level.players().forEach(player -> Services.NETWORK.sendToPlayer(player, payload(creature)));
        }
    }

    public static void onReceived(Level level, CreatureVersionPayload payload) {
        if (level.getEntity(payload.creature()) instanceof LivingEntity creature) {
            ((VersionedEntity) creature).backrooms$rememberVersion(payload.version());
        }
    }

    private static CreatureVersionPayload payload(Entity creature) {
        return new CreatureVersionPayload(creature.getId(), EntityVersions.of(creature));
    }
}
