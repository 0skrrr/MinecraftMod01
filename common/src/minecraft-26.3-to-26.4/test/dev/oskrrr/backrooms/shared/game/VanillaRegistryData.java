package dev.oskrrr.backrooms.shared.game;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.repository.ServerPacksSource;

import java.util.stream.Stream;

public final class VanillaRegistryData {
    public static final String MAPPED_STRUCTURES = "#minecraft:on_ocean_monument_maps";

    private VanillaRegistryData() {
    }

    public static HolderLookup.Provider all() {
        HolderLookup.Provider world = VanillaRegistries.createWorldLookup();
        HolderLookup.Provider reloadable = VanillaRegistries.createReloadableLookup(world);
        return HolderLookup.Provider.create(Stream.concat(
                world.listRegistries(),
                reloadable.listRegistries().filter(registry -> world.lookup(registry.key()).isEmpty())));
    }

    static PackResources pack() {
        return ServerPacksSource.createVanillaPackSource().fullResources();
    }
}
