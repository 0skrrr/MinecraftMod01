package dev.oskrrr.backrooms.shared.services;

import dev.oskrrr.backrooms.shared.services.types.client.IClientNetworkHelper;
import dev.oskrrr.backrooms.shared.services.types.client.IClientRegistryHelper;

public final class ServicesClient {
    public static final IClientRegistryHelper CLIENT_REGISTRY = Services.load(IClientRegistryHelper.class);
    public static final IClientNetworkHelper CLIENT_NETWORK = Services.load(IClientNetworkHelper.class);

    private ServicesClient() {
    }
}
