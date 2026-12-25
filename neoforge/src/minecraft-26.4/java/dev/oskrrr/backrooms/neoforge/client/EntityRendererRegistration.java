package dev.oskrrr.backrooms.neoforge.client;

import dev.oskrrr.backrooms.shared.services.ServicesClient;
import dev.oskrrr.backrooms.shared.services.types.client.IClientRegistryHelper;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.RegisterEvent;

public final class EntityRendererRegistration {
    private EntityRendererRegistration() {
    }

    public static void listenTo(IEventBus eventBus) {
        eventBus.addListener(EntityRendererRegistration::register);
    }

    private static void register(RegisterEvent event) {
        event.register(ClientRegistries.ENTITY_RENDERER, renderers ->
                ServicesClient.CLIENT_REGISTRY.applyEntityRendererRegistrations(new IClientRegistryHelper.EntityRendererRegistrar() {
                    @Override
                    public <T extends Entity> void register(EntityType<T> entityType, EntityRendererProvider<T> provider) {
                        EntityRendererProvider<T> ownProvider = provider::create;
                        renderers.register(EntityType.getKey(entityType), ownProvider);
                    }
                }));
    }
}
