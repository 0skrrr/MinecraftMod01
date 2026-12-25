package dev.oskrrr.backrooms.neoforge.client;

import dev.oskrrr.backrooms.shared.services.ServicesClient;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class EntityRendererRegistration {
    private EntityRendererRegistration() {
    }

    public static void listenTo(IEventBus eventBus) {
        eventBus.addListener(EntityRendererRegistration::register);
    }

    private static void register(EntityRenderersEvent.RegisterRenderers event) {
        ServicesClient.CLIENT_REGISTRY.applyEntityRendererRegistrations(event::registerEntityRenderer);
    }
}
