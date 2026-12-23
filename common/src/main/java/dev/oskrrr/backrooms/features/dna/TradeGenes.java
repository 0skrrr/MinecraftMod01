package dev.oskrrr.backrooms.features.dna;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

final class TradeGenes {
    static final String WANTED = "wants";
    static final String EXTRA = "additional_wants";
    static final String GOODS = "gives";
    static final JsonNumber PRICE = JsonNumber.whole("trade.price", 0, 64, 1, PossibleCount.COUNT, WANTED);
    static final JsonNumber EXTRA_PRICE = JsonNumber.whole("trade.extra_price", 1, 16, 1, PossibleCount.COUNT, EXTRA).neverBorrowed();
    static final JsonNumber AMOUNT = JsonNumber.whole("trade.amount", 1, 64, 1, PossibleCount.COUNT, GOODS);
    static final JsonNumber USES = JsonNumber.whole("trade.uses", 1, 16, 4, "max_uses");
    static final JsonNumber EXPERIENCE = JsonNumber.whole("trade.experience", 1, 30, 1, "xp");
    static final JsonNumber PRICE_SWING = JsonNumber.decimal("trade.price_swing", 0.0, 0.5, 0.0, "reputation_discount");

    private static final List<JsonNumber> NUMBERS = List.of(PRICE, EXTRA_PRICE, AMOUNT, USES, EXPERIENCE, PRICE_SWING);
    private static final String GOODS_CHANGES = "given_item_modifiers";
    private static final List<String> GOODS_PARTS = List.of(GOODS, GOODS_CHANGES, "double_trade_price_enchantments");

    private final JsonChoice<JsonFacts> wanted;
    private final JsonChoice<JsonFacts> goods;
    private final Gene<JsonFacts> extra;
    private final Species<JsonFacts> species;

    TradeGenes(Map<String, JsonFacts> trades) {
        Collection<JsonFacts> facts = trades.values();
        List<JsonElement> everythingWanted = facts.stream()
                .flatMap(trade -> Stream.of(WANTED, EXTRA).filter(trade.data()::has).map(part -> withoutCount(trade.data(), part)))
                .toList();
        this.wanted = JsonChoice.between("trade.wanted", everythingWanted, trade -> withoutCount(trade.data(), WANTED));
        this.goods = JsonChoice.between(
                "trade.goods",
                facts.stream().filter(trade -> !searchesForStructure(trade)).<JsonElement>map(TradeGenes::goodsOf).toList(),
                TradeGenes::goodsOf);
        this.extra = Gene.fromLibrary("trade.extra", wanted.options().size(), _ -> Gene.AS_USUAL, this::meaningOfExtra);
        List<Gene<JsonFacts>> genes = Stream.concat(Stream.of(wanted.gene(), goods.gene(), extra), NUMBERS.stream().map(JsonNumber::gene)).toList();
        this.species = new Species<>(genes, trades);
    }

    Species<JsonFacts> species() {
        return species;
    }

    JsonObject dataIn(Dna<JsonFacts> dna, JsonFacts trade) {
        JsonObject data = trade.data().deepCopy();
        if (!searchesForStructure(trade)) {
            GOODS_PARTS.forEach(data::remove);
            goods.valueIn(dna, trade).deepCopy().getAsJsonObject().entrySet().forEach(part -> data.add(part.getKey(), part.getValue()));
            keepCount(trade.data(), data, GOODS);
        }
        data.add(WANTED, wanted.valueIn(dna, trade).deepCopy());
        keepCount(trade.data(), data, WANTED);
        Replacement<JsonElement> replacedExtra = Replacement.of(trade, extra, wanted.options(), dna);
        if (!replacedExtra.isAsUsual()) {
            data.remove(EXTRA);
            replacedExtra.piece().ifPresent(piece -> data.add(EXTRA, piece.deepCopy()));
        }
        NUMBERS.forEach(number -> number.write(data, dna.valueOf(trade, number.gene())));
        return data;
    }

    private double meaningOfExtra(JsonFacts trade) {
        return trade.data().has(EXTRA) ? Gene.valueOfPiece(wanted.options().indexOf(withoutCount(trade.data(), EXTRA))) : Gene.NOTHING;
    }

    private static boolean searchesForStructure(JsonFacts trade) {
        return StructureSearch.isIn(trade.data());
    }

    private static JsonObject goodsOf(JsonFacts trade) {
        JsonObject goods = new JsonObject();
        GOODS_PARTS.stream().filter(trade.data()::has).forEach(part -> goods.add(part, trade.data().get(part)));
        goods.add(GOODS, withoutCount(trade.data(), GOODS));
        return goods;
    }

    private static void keepCount(JsonObject vanilla, JsonObject changed, String part) {
        JsonElement count = vanilla.getAsJsonObject(part).get(PossibleCount.COUNT);
        if (count != null) {
            changed.getAsJsonObject(part).add(PossibleCount.COUNT, count.deepCopy());
        }
    }

    private static JsonElement withoutCount(JsonObject trade, String part) {
        JsonObject item = trade.getAsJsonObject(part).deepCopy();
        item.remove(PossibleCount.COUNT);
        return item;
    }
}
