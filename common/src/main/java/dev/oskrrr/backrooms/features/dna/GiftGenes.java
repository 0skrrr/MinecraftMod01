package dev.oskrrr.backrooms.features.dna;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.List;
import java.util.Map;

final class GiftGenes {
    static final Gene<Gift> LEAST = Gene.whole("gift.least", 0, 64, Gift::least);
    static final Gene<Gift> MOST = Gene.whole("gift.most", 1, 64, Gift::most);
    static final Gene<Gift> WEIGHT = Gene.whole("gift.weight", 1, 40, Gift::weight);

    private final JsonChoice<Gift> goods;
    private final Species<Gift> species;

    GiftGenes(Map<String, Gift> gifts) {
        this.goods = JsonChoice.between(
                "gift.goods",
                gifts.values().stream().<JsonElement>map(Gift::goods).filter(goods -> !StructureSearch.isIn(goods)).toList(),
                Gift::goods);
        this.species = new Species<>(List.of(goods.gene(), LEAST, MOST, WEIGHT), gifts);
    }

    Species<Gift> species() {
        return species;
    }

    Gene<Gift> goods() {
        return goods.gene();
    }

    JsonObject dataIn(Dna<Gift> dna, Gift gift) {
        JsonObject newGoods = StructureSearch.isIn(gift.goods()) ? gift.goods() : goods.valueIn(dna, gift).getAsJsonObject();
        return gift.changedTo(newGoods, dna.valueOf(gift, LEAST), dna.valueOf(gift, MOST), dna.valueOf(gift, WEIGHT));
    }
}
