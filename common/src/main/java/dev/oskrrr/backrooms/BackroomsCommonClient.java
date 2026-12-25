package dev.oskrrr.backrooms;

import dev.oskrrr.backrooms.features.dna.ChunkNotesPayload;
import dev.oskrrr.backrooms.features.dna.CreatureVersionPayload;
import dev.oskrrr.backrooms.features.dna.WorldSeed;
import dev.oskrrr.backrooms.features.dna.WorldSeedPayload;
import dev.oskrrr.backrooms.features.dna.client.ClientCreatures;
import dev.oskrrr.backrooms.features.dna.client.ClientNotes;
import dev.oskrrr.backrooms.features.inventions.InventionSlots;
import dev.oskrrr.backrooms.features.inventions.client.InventedCreatureRenderer;
import dev.oskrrr.backrooms.features.rifts.RiftsInChunkPayload;
import dev.oskrrr.backrooms.features.rifts.client.ClientRifts;
import dev.oskrrr.backrooms.shared.services.ServicesClient;

public final class BackroomsCommonClient {
    private BackroomsCommonClient() {
    }

    public static void init() {
        InventionSlots.creatureSlots().forEach(slot -> ServicesClient.CLIENT_REGISTRY.registerEntityRenderer(slot, InventedCreatureRenderer::new));
        ServicesClient.CLIENT_NETWORK.registerPayloadHandler(RiftsInChunkPayload.TYPE, ClientRifts::receive);
        ServicesClient.CLIENT_NETWORK.registerPayloadHandler(ChunkNotesPayload.TYPE, ClientNotes::receive);
        ServicesClient.CLIENT_NETWORK.registerPayloadHandler(CreatureVersionPayload.TYPE, ClientCreatures::receive);
        ServicesClient.CLIENT_NETWORK.registerJoinPayloadHandler(WorldSeedPayload.TYPE, WorldSeed::receive);
    }
}
