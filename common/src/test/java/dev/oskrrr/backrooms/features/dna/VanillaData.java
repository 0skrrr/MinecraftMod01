package dev.oskrrr.backrooms.features.dna;

import com.google.gson.JsonElement;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.Lifecycle;
import dev.oskrrr.backrooms.shared.game.VanillaFiles;
import dev.oskrrr.backrooms.shared.game.VanillaRegistryData;
import net.minecraft.SharedConstants;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.RegistrationInfo;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponentInitializers;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.Bootstrap;
import net.minecraft.tags.TagLoader;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.Map;

final class VanillaData {
    private VanillaData() {
    }

    static HolderLookup.Provider registries() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        TagLoader.loadTagsForExistingRegistries(VanillaFiles.all(), RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY)).forEach(Registry.PendingTags::apply);
        HolderLookup.Provider registries = VanillaRegistryData.all();
        BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(registries).forEach(DataComponentInitializers.PendingComponents::apply);
        return registries;
    }

    static HolderLookup.RegistryLookup<LootTable> lootTables(HolderLookup.Provider registries) {
        DynamicOps<JsonElement> ops = registries.createSerializationContext(JsonOps.INSTANCE);
        return lookupOf(VanillaFiles.read(FileToIdConverter.registry(Registries.LOOT_TABLE), ops, LootTable.DIRECT_CODEC));
    }

    static HolderLookup.RegistryLookup<LootTable> lookupOf(Map<Identifier, LootTable> tables) {
        MappedRegistry<LootTable> registry = new MappedRegistry<>(Registries.LOOT_TABLE, Lifecycle.stable());
        tables.forEach((id, table) -> registry.register(ResourceKey.create(Registries.LOOT_TABLE, id), table, RegistrationInfo.BUILT_IN));
        return registry.freeze();
    }
}
