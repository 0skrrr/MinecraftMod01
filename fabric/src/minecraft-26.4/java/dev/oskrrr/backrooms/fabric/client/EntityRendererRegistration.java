package dev.oskrrr.backrooms.fabric.client;

import dev.oskrrr.backrooms.shared.services.ServicesClient;
import dev.oskrrr.backrooms.shared.services.types.client.IClientRegistryHelper;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

public final class EntityRendererRegistration {
    private EntityRendererRegistration() {
    }

    public static void register() {
        ServicesClient.CLIENT_REGISTRY.applyEntityRendererRegistrations(new IClientRegistryHelper.EntityRendererRegistrar() {
            @Override
            public <T extends Entity> void register(EntityType<T> entityType, EntityRendererProvider<T> provider) {
                EntityRendererProvider<T> ownProvider = provider::create;
                Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, EntityType.getKey(entityType), ownProvider);
            }
        });
    }
}
