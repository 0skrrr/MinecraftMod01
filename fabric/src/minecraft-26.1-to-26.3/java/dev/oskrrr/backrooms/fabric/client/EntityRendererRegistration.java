package dev.oskrrr.backrooms.fabric.client;

import dev.oskrrr.backrooms.shared.services.ServicesClient;
import net.minecraft.client.renderer.entity.EntityRenderers;

public final class EntityRendererRegistration {
    private EntityRendererRegistration() {
    }

    public static void register() {
        ServicesClient.CLIENT_REGISTRY.applyEntityRendererRegistrations(EntityRenderers::register);
    }
}
