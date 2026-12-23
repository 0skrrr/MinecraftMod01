package dev.oskrrr.backrooms.features.dna;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.List;
import java.util.Map;

final class GiftListGenes {
    static final Gene<GiftList> ROLLS = Gene.whole("gift_list.rolls", 1, 3, GiftList::rolls).neverBorrowed();

    private final JsonChoice<GiftList> source;
    private final Species<GiftList> species;

    GiftListGenes(Map<String, GiftList> lists) {
        this.source = JsonChoice.between(
                "gift_list.source", lists.keySet().stream().<JsonElement>map(JsonPrimitive::new).toList(), list -> new JsonPrimitive(list.id()));
        this.species = new Species<>(List.of(source.gene(), ROLLS), lists);
    }

    Species<GiftList> species() {
        return species;
    }

    Gene<GiftList> source() {
        return source.gene();
    }

    String sourceIn(Dna<GiftList> dna, GiftList list) {
        return source.valueIn(dna, list).getAsString();
    }
}
