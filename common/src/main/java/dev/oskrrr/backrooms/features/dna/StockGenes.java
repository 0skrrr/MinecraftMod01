package dev.oskrrr.backrooms.features.dna;

import com.google.gson.JsonObject;

import java.util.List;
import java.util.Map;

final class StockGenes {
    static final String TRADES = "trades";
    static final String OFFERS = "amount";
    static final JsonNumber OFFER_COUNT = JsonNumber.whole("stock.offers", 1, 5, 1, OFFERS).neverBorrowed();

    private final JsonChoice<JsonFacts> trades;
    private final Species<JsonFacts> species;

    StockGenes(Map<String, JsonFacts> stocks) {
        this.trades = JsonChoice.between(
                "stock.trades", stocks.values().stream().map(stock -> stock.data().get(TRADES)).toList(), stock -> stock.data().get(TRADES));
        this.species = new Species<>(List.of(trades.gene(), OFFER_COUNT.gene()), stocks);
    }

    Species<JsonFacts> species() {
        return species;
    }

    JsonObject dataIn(Dna<JsonFacts> dna, JsonFacts stock) {
        JsonObject data = stock.data().deepCopy();
        data.add(TRADES, trades.valueIn(dna, stock));
        OFFER_COUNT.write(data, dna.valueOf(stock, OFFER_COUNT.gene()));
        return data;
    }
}
