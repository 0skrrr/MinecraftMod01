package dev.oskrrr.backrooms.features.dna;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.trading.TradeSet;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;

import java.util.Optional;
import java.util.function.UnaryOperator;

final class TradeStock {
    private static final Codec<HolderSet<VillagerTrade>> TRADES = RegistryCodecs.homogeneousList(Registries.VILLAGER_TRADE);

    private TradeStock() {
    }

    static HolderSet<VillagerTrade> tradesOf(TradeSet stock) {
        return stock.getTrades();
    }

    static DataResult<TradeSet> read(
            DynamicOps<JsonElement> ops, JsonObject data, UnaryOperator<HolderSet<VillagerTrade>> change, Optional<Identifier> randomSequence
    ) {
        DataResult<HolderSet<VillagerTrade>> trades = TRADES.parse(ops, data.get(StockGenes.TRADES)).map(change);
        DataResult<NumberProvider> offers = NumberProviders.CODEC.parse(ops, data.get(StockGenes.OFFERS));
        return trades.apply2((offered, amount) -> new TradeSet(offered, amount, false, randomSequence), offers);
    }
}
