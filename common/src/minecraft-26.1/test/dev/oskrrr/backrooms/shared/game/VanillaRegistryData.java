package dev.oskrrr.backrooms.shared.game;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.repository.ServerPacksSource;

public final class VanillaRegistryData {
    public static final String MAPPED_STRUCTURES = "minecraft:on_ocean_explorer_maps";

    private VanillaRegistryData() {
    }

    public static HolderLookup.Provider all() {
        return VanillaRegistries.createLookup();
    }

    static PackResources pack() {
        return ServerPacksSource.createVanillaPackSource();
    }
}
