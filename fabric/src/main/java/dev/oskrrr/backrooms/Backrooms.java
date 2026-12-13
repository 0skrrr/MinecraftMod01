package dev.oskrrr.backrooms;

import dev.oskrrr.backrooms.shared.services.Services;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.world.entity.SpawnPlacements;

public class Backrooms implements ModInitializer {
    @Override
    public void onInitialize() {
        BackroomsCommon.init();
        Services.SPAWN_PLACEMENTS.applySpawnPlacements(SpawnPlacements::register);
        Services.ATTRIBUTES.applyEntityAttributeRegistrations(FabricDefaultAttributeRegistry::register);
    }
}
