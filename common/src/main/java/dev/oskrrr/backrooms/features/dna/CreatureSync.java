package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.shared.services.Services;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;

public final class CreatureSync {
    private CreatureSync() {
    }

    public static void onSeen(Entity entity, ServerPlayer player) {
        if (hasModel(entity) && !EntityVersions.of(entity).equals(Version.VANILLA)) {
            Services.NETWORK.sendToPlayer(player, payload(entity));
        }
    }

    static void onChanged(Entity entity) {
        if (entity.level() instanceof ServerLevel level && hasModel(entity) && level.getEntity(entity.getId()) == entity) {
            level.players().forEach(player -> Services.NETWORK.sendToPlayer(player, payload(entity)));
        }
    }

    public static void onReceived(Level level, CreatureVersionPayload payload) {
        Entity entity = level.getEntity(payload.creature());
        if (entity != null) {
            EntityVersions.remember(entity, payload.version());
        }
    }

    private static boolean hasModel(Entity entity) {
        return !(entity instanceof ItemEntity || entity instanceof ExperienceOrb);
    }

    private static CreatureVersionPayload payload(Entity entity) {
        return new CreatureVersionPayload(entity.getId(), EntityVersions.of(entity));
    }
}
