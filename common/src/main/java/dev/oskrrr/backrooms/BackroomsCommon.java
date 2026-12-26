package dev.oskrrr.backrooms;

import dev.oskrrr.backrooms.features.dna.ChunkNotesPayload;
import dev.oskrrr.backrooms.features.dna.CreatureVersionPayload;
import dev.oskrrr.backrooms.features.dna.WorldSeedPayload;
import dev.oskrrr.backrooms.features.dna.ItemVersions;
import dev.oskrrr.backrooms.features.inventions.InventionSlots;
import dev.oskrrr.backrooms.features.rifts.RiftsInChunkPayload;
import dev.oskrrr.backrooms.shared.services.Services;

public final class BackroomsCommon {
    private BackroomsCommon() {
    }

    public static void init() {
        Constants.LOG.info("{} loaded on {} ({})", Constants.MOD_NAME, Services.PLATFORM.getPlatformName(), Services.PLATFORM.getEnvironmentName());
        ItemVersions.register();
        InventionSlots.register();
        Services.NETWORK.registerClientboundPayload(RiftsInChunkPayload.TYPE, RiftsInChunkPayload.STREAM_CODEC);
        Services.NETWORK.registerClientboundPayload(ChunkNotesPayload.TYPE, ChunkNotesPayload.STREAM_CODEC);
        Services.NETWORK.registerClientboundPayload(CreatureVersionPayload.TYPE, CreatureVersionPayload.STREAM_CODEC);
        Services.NETWORK.registerJoinPayload(WorldSeedPayload.TYPE, WorldSeedPayload.STREAM_CODEC, WorldSeedPayload::of);
    }
}
