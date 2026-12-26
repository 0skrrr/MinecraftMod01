package dev.oskrrr.backrooms;

import dev.oskrrr.backrooms.features.layers.Layers;
import dev.oskrrr.backrooms.features.inventions.InventionCommand;
import dev.oskrrr.backrooms.features.rifts.OtherEnds;
import dev.oskrrr.backrooms.features.rifts.RiftCommand;
import dev.oskrrr.backrooms.features.rifts.RiftSpawner;
import dev.oskrrr.backrooms.shared.services.NeoForgeNetworkHelper;
import dev.oskrrr.backrooms.shared.services.NeoForgeRegistryHelper;
import dev.oskrrr.backrooms.shared.services.Services;
import dev.oskrrr.backrooms.shared.services.types.IAttributeRegistryHelper;
import dev.oskrrr.backrooms.shared.services.types.ISpawnPlacementRegistryHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@Mod(Constants.MOD_ID)
public class Backrooms {
    public Backrooms(IEventBus eventBus) {
        BackroomsCommon.init();
        eventBus.addListener(Backrooms::onEntityAttributeCreation);
        eventBus.addListener(Backrooms::onRegisterSpawnPlacements);
        NeoForgeRegistryHelper.register(eventBus);
        NeoForgeNetworkHelper.register(eventBus);
        NeoForge.EVENT_BUS.addListener(Backrooms::onRegisterCommands);
        NeoForge.EVENT_BUS.addListener(Backrooms::onLevelTick);
        NeoForge.EVENT_BUS.addListener(Backrooms::onServerTick);
    }

    private static void onEntityAttributeCreation(EntityAttributeCreationEvent event) {
        Services.ATTRIBUTES.applyEntityAttributeRegistrations(new IAttributeRegistryHelper.EntityAttributeRegistrar() {
            @Override
            public <T extends LivingEntity> void register(EntityType<T> entityType, AttributeSupplier.Builder builder) {
                event.put(entityType, builder.build());
            }
        });
    }

    private static void onRegisterSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        Services.SPAWN_PLACEMENTS.applySpawnPlacements(new ISpawnPlacementRegistryHelper.SpawnPlacementsRegistrar() {
            @Override
            public <T extends Mob> void register(EntityType<T> entityType, SpawnPlacementType spawnPlacementType, Heightmap.Types heightmap, SpawnPlacements.SpawnPredicate<T> predicate) {
                event.register(entityType, spawnPlacementType, heightmap, predicate, RegisterSpawnPlacementsEvent.Operation.REPLACE);
            }
        });
    }

    private static void onRegisterCommands(RegisterCommandsEvent event) {
        RiftCommand.register(event.getDispatcher());
        InventionCommand.register(event.getDispatcher());
    }

    private static void onLevelTick(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel level) {
            RiftSpawner.tick(level);
            OtherEnds.tick(level);
        }
    }

    private static void onServerTick(ServerTickEvent.Post event) {
        Layers.tick(event.getServer());
    }
}
