package dev.oskrrr.backrooms;

import dev.oskrrr.backrooms.fabric.client.EntityRendererRegistration;
import dev.oskrrr.backrooms.features.rifts.client.RiftRenderer;
import dev.oskrrr.backrooms.shared.services.ServicesClient;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;

public class BackroomsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BackroomsCommonClient.init();
        ServicesClient.CLIENT_REGISTRY.applyModelLayerRegistrations((location, supplier) -> ModelLayerRegistry.registerModelLayer(location, supplier::get));
        EntityRendererRegistration.register();
        LevelRenderEvents.COLLECT_SUBMITS.register(context -> RiftRenderer.submit(
                context.submitNodeCollector(), context.poseStack(), context.levelState().cameraRenderState.pos));
    }
}
