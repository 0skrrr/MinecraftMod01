package dev.oskrrr.backrooms.features.dna;

import com.google.gson.JsonElement;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.Lifecycle;
import net.minecraft.SharedConstants;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.RegistrationInfo;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponentInitializers;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.ServerPacksSource;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.tags.TagLoader;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class VanillaData {
    private VanillaData() {
    }

    static HolderLookup.Provider registries() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        TagLoader.loadTagsForExistingRegistries(files(), RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY)).forEach(Registry.PendingTags::apply);
        HolderLookup.Provider registries = VanillaRegistries.createLookup();
        BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(registries).forEach(DataComponentInitializers.PendingComponents::apply);
        return registries;
    }

    static HolderLookup.RegistryLookup<LootTable> lootTables(HolderLookup.Provider registries) {
        DynamicOps<JsonElement> ops = registries.createSerializationContext(JsonOps.INSTANCE);
        Map<Identifier, LootTable> tables = new HashMap<>();
        SimpleJsonResourceReloadListener.scanDirectory(files(), Registries.LOOT_TABLE, ops, LootTable.DIRECT_CODEC, tables);
        return lookupOf(tables);
    }

    static HolderLookup.RegistryLookup<LootTable> lookupOf(Map<Identifier, LootTable> tables) {
        MappedRegistry<LootTable> registry = new MappedRegistry<>(Registries.LOOT_TABLE, Lifecycle.stable());
        tables.forEach((id, table) -> registry.register(ResourceKey.create(Registries.LOOT_TABLE, id), table, RegistrationInfo.BUILT_IN));
        return registry.freeze();
    }

    private static MultiPackResourceManager files() {
        return new MultiPackResourceManager(PackType.SERVER_DATA, List.of(ServerPacksSource.createVanillaPackSource()));
    }
}
