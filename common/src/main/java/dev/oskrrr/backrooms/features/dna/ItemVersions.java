package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.shared.services.Services;
import dev.oskrrr.backrooms.shared.services.util.RegistryHandle;
import net.minecraft.core.component.DataComponentType;

public final class ItemVersions {
    static final RegistryHandle<DataComponentType<Version>> TYPE = Services.REGISTRY.registerDataComponentType(
            "version", () -> DataComponentType.<Version>builder().persistent(Version.CODEC).networkSynchronized(Version.STREAM_CODEC).build());

    private ItemVersions() {
    }

    public static void register() {
    }
}
