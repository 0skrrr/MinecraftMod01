package dev.oskrrr.backrooms;

import dev.oskrrr.backrooms.features.layers.Layers;
import dev.oskrrr.backrooms.features.inventions.InventionCommand;
import dev.oskrrr.backrooms.features.rifts.OtherEnds;
import dev.oskrrr.backrooms.features.rifts.RiftCommand;
import dev.oskrrr.backrooms.features.rifts.RiftSpawner;
import dev.oskrrr.backrooms.shared.services.Services;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.world.entity.SpawnPlacements;

public class Backrooms implements ModInitializer {
    @Override
    public void onInitialize() {
        BackroomsCommon.init();
        Services.SPAWN_PLACEMENTS.applySpawnPlacements(SpawnPlacements::register);
        Services.ATTRIBUTES.applyEntityAttributeRegistrations(FabricDefaultAttributeRegistry::register);
        CommandRegistrationCallback.EVENT.register((dispatcher, _, _) -> RiftCommand.register(dispatcher));
        CommandRegistrationCallback.EVENT.register((dispatcher, _, _) -> InventionCommand.register(dispatcher));
        ServerTickEvents.END_LEVEL_TICK.register(RiftSpawner::tick);
        ServerTickEvents.END_LEVEL_TICK.register(OtherEnds::tick);
        ServerTickEvents.END_SERVER_TICK.register(Layers::tick);
    }
}
