package dev.oskrrr.backrooms.shared.services;

import dev.oskrrr.backrooms.Constants;
import dev.oskrrr.backrooms.shared.services.types.*;

import java.util.ServiceLoader;

public class Services {
    public static final IPlatformHelper PLATFORM = load(IPlatformHelper.class);
    public static final IRegistryHelper REGISTRY = load(IRegistryHelper.class);
    public static final IAttributeRegistryHelper ATTRIBUTES = load(IAttributeRegistryHelper.class);
    public static final ILevelEventsHelper LEVEL_EVENTS = load(ILevelEventsHelper.class);
    public static final INetworkHelper NETWORK = load(INetworkHelper.class);
    public static final ISpawnPlacementRegistryHelper SPAWN_PLACEMENTS = load(ISpawnPlacementRegistryHelper.class);

    public static <T> T load(Class<T> clazz) {
        final T loadedService = ServiceLoader.load(clazz, Services.class.getClassLoader())
                .findFirst()
                .orElseThrow(() -> new NullPointerException("Failed to load service for " + clazz.getName()));
        Constants.LOG.debug("Loaded {} for service {}", loadedService, clazz);
        return loadedService;
    }
}