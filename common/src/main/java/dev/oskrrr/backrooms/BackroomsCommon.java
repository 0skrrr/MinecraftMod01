package dev.oskrrr.backrooms;

import dev.oskrrr.backrooms.features.rifts.RiftsInChunkPayload;
import dev.oskrrr.backrooms.shared.services.Services;

public final class BackroomsCommon {
    private BackroomsCommon() {
    }

    public static void init() {
        Constants.LOG.info("{} loaded on {} ({})", Constants.MOD_NAME, Services.PLATFORM.getPlatformName(), Services.PLATFORM.getEnvironmentName());
        Services.NETWORK.registerClientboundPayload(RiftsInChunkPayload.TYPE, RiftsInChunkPayload.STREAM_CODEC);
    }
}
