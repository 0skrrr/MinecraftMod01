package dev.oskrrr.backrooms.features.dna;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import dev.oskrrr.backrooms.Constants;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.trading.TradeSet;
import net.minecraft.world.item.trading.VillagerTrade;

import java.util.Map;
import java.util.Optional;

final class TradeVersions {
    private final DynamicOps<JsonElement> ops;
    private final Map<ResourceKey<VillagerTrade>, JsonFacts> trades;
    private final TradeGenes tradeGenes;
    private final MutationEngine<JsonFacts> tradeEngine;
    private final Map<ResourceKey<TradeSet>, JsonFacts> stocks;
    private final StockGenes stockGenes;
    private final MutationEngine<JsonFacts> stockEngine;

    TradeVersions(HolderLookup.Provider registries, long seed, double mutationChance) {
        this.ops = registries.createSerializationContext(JsonOps.INSTANCE);
        this.trades = JsonFacts.readAll(registries, Registries.VILLAGER_TRADE, VillagerTrade.CODEC, ops);
        this.tradeGenes = new TradeGenes(JsonFacts.byId(trades));
        this.tradeEngine = new MutationEngine<>(tradeGenes.species(), seed, mutationChance);
        this.stocks = JsonFacts.readAll(registries, Registries.TRADE_SET, TradeSet.CODEC, ops);
        this.stockGenes = new StockGenes(JsonFacts.byId(stocks));
        this.stockEngine = new MutationEngine<>(stockGenes.species(), seed, mutationChance);
    }

    TradeSet stockIn(Version version, ResourceKey<TradeSet> key, TradeSet vanilla) {
        return stockDataIn(version, key).flatMap(data -> build(version, data, vanilla)).orElse(vanilla);
    }

    Optional<JsonObject> stockDataIn(Version version, ResourceKey<TradeSet> key) {
        return Optional.ofNullable(stocks.get(key)).map(stock -> stockGenes.dataIn(stockEngine.dnaOf(version), stock));
    }

    Optional<JsonObject> tradeDataIn(Version version, ResourceKey<VillagerTrade> key) {
        return Optional.ofNullable(trades.get(key)).map(trade -> {
            JsonObject data = tradeGenes.dataIn(tradeEngine.dnaOf(version), trade);
            PossibleCount.limit(data.getAsJsonObject(TradeGenes.GOODS), ops);
            return data;
        });
    }

    Holder<VillagerTrade> tradeIn(Version version, Holder<VillagerTrade> vanilla) {
        return vanilla.unwrapKey()
                .flatMap(key -> tradeDataIn(version, key).flatMap(data -> VillagerTrade.CODEC.parse(ops, data)
                        .resultOrPartial(problem -> Constants.LOG.warn("Keeping the trade {} as it was: {}", key.identifier(), problem))))
                .map(Holder::direct)
                .orElse(vanilla);
    }

    private Optional<TradeSet> build(Version version, JsonObject data, TradeSet vanilla) {
        return offering(version, data, vanilla.randomSequence())
                .resultOrPartial(problem -> Constants.LOG.warn("Keeping a trade set as it was: {}", problem));
    }

    DataResult<TradeSet> offering(Version version, JsonObject data, Optional<Identifier> randomSequence) {
        return TradeStock.read(ops, data, trades -> HolderSet.direct(trades.stream().map(trade -> tradeIn(version, trade)).toList()), randomSequence);
    }
}
