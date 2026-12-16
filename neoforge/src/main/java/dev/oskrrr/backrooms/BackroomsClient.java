package dev.oskrrr.backrooms;

import dev.oskrrr.backrooms.features.rifts.client.RiftRenderer;
import dev.oskrrr.backrooms.shared.services.ServicesClient;
import dev.oskrrr.backrooms.shared.services.client.NeoForgeClientNetworkHelper;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

@Mod(value = Constants.MOD_ID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
public final class BackroomsClient {
    public BackroomsClient(IEventBus eventBus) {
        BackroomsCommonClient.init();
        NeoForgeClientNetworkHelper.register(eventBus);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        ServicesClient.CLIENT_REGISTRY.applyEntityRendererRegistrations(event::registerEntityRenderer);
    }

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        ServicesClient.CLIENT_REGISTRY.applyModelLayerRegistrations(event::registerLayerDefinition);
    }

    @SubscribeEvent
    public static void submitRifts(SubmitCustomGeometryEvent event) {
        RiftRenderer.submit(event.getSubmitNodeCollector(), event.getPoseStack(), event.getLevelRenderState().cameraRenderState.pos);
    }
}
