package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.shared.game.LootFacts;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import java.util.List;

public final class GiftBehaviours {
    private GiftBehaviours() {
    }

    public static List<LootPool> poolsOf(LootTable table, LootContext context, List<LootPool> vanilla) {
        if (!GiftVersions.holdsGifts(table)) {
            return vanilla;
        }
        Entity giver = LootFacts.of(context, LootContextParams.THIS_ENTITY);
        Version version = giver == null ? Version.VANILLA : EntityVersions.of(giver);
        if (version.equals(Version.VANILLA)) {
            return vanilla;
        }
        MinecraftServer server = context.getLevel().getServer();
        HolderLookup.RegistryLookup<LootTable> tables = server.reloadableRegistries().lookup().lookupOrThrow(Registries.LOOT_TABLE);
        return LevelDna.of(context.getLevel()).gifts(server.registryAccess(), tables).poolsIn(version, table).orElse(vanilla);
    }
}
