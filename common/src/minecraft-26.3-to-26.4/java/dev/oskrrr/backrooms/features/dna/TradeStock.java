package dev.oskrrr.backrooms.features.dna;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import net.minecraft.core.HolderSet;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.trading.TradeSet;
import net.minecraft.world.item.trading.VillagerTrade;

import java.util.Optional;
import java.util.function.UnaryOperator;

final class TradeStock {
    private TradeStock() {
    }

    static HolderSet<VillagerTrade> tradesOf(TradeSet stock) {
        return stock.trades();
    }

    static DataResult<TradeSet> read(
            DynamicOps<JsonElement> ops, JsonObject data, UnaryOperator<HolderSet<VillagerTrade>> change, Optional<Identifier> randomSequence
    ) {
        return TradeSet.CODEC.parse(ops, data).map(stock -> new TradeSet(change.apply(stock.trades()), stock.amount(), false, randomSequence));
    }
}
