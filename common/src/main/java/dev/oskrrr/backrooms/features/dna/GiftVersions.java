package dev.oskrrr.backrooms.features.dna;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import dev.oskrrr.backrooms.Constants;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

final class GiftVersions {
    private static final Codec<List<LootPool>> POOLS = LootPool.CODEC.listOf();
    private static final String POOLS_PART = "pools";
    private static final int REMEMBERED_LISTS = 256;

    private final HolderLookup.RegistryLookup<LootTable> tables;
    private final DynamicOps<JsonElement> ops;
    private final Map<LootTable, GiftList> listsByTable = new IdentityHashMap<>();
    private final Map<String, GiftList> lists = new HashMap<>();
    private final Map<String, Gift> gifts = new HashMap<>();
    private final GiftGenes giftGenes;
    private final MutationEngine<Gift> giftEngine;
    private final GiftListGenes listGenes;
    private final MutationEngine<GiftList> listEngine;
    private final LoadingCache<Request, Optional<List<LootPool>>> remembered = CacheBuilder.newBuilder()
            .maximumSize(REMEMBERED_LISTS)
            .build(CacheLoader.from(this::build));

    GiftVersions(HolderLookup.Provider registries, HolderLookup.RegistryLookup<LootTable> tables, long seed, double mutationChance) {
        this.tables = tables;
        this.ops = registries.createSerializationContext(JsonOps.INSTANCE);
        tables.listElements().filter(table -> holdsGifts(table.value())).forEach(this::read);
        lists.values().forEach(list -> gifts.putAll(list.gifts()));
        this.giftGenes = new GiftGenes(gifts);
        this.giftEngine = new MutationEngine<>(giftGenes.species(), seed, mutationChance);
        this.listGenes = new GiftListGenes(lists);
        this.listEngine = new MutationEngine<>(listGenes.species(), seed, mutationChance);
    }

    static boolean holdsGifts(LootTable table) {
        return table.getParamSet() == LootContextParamSets.GIFT || table.getParamSet() == LootContextParamSets.PIGLIN_BARTER;
    }

    boolean wereReadFrom(HolderLookup.RegistryLookup<LootTable> current) {
        return tables == current;
    }

    Map<String, GiftList> lists() {
        return lists;
    }

    Optional<List<LootPool>> poolsIn(Version version, LootTable table) {
        return remembered.getUnchecked(new Request(version, table));
    }

    JsonArray dataIn(Version version, GiftList list) {
        Dna<GiftList> listDna = listEngine.dnaOf(version);
        return dataOf(lists.get(listGenes.sourceIn(listDna, list)), listDna.valueOf(list, GiftListGenes.ROLLS), giftEngine.dnaOf(version));
    }

    private JsonArray dataOf(GiftList source, double rolls, Dna<Gift> giftDna) {
        JsonArray pools = source.withGifts((place, _) -> giftGenes.dataIn(giftDna, gifts.get(place)));
        if (!Double.isNaN(rolls)) {
            pools.forEach(pool -> pool.getAsJsonObject().addProperty(GiftList.ROLLS, rolls));
        }
        return pools;
    }

    private void read(Holder.Reference<LootTable> table) {
        String id = table.key().identifier().toString();
        LootTable.DIRECT_CODEC.encodeStart(ops, table.value())
                .resultOrPartial(problem -> Constants.LOG.warn("The gifts {} can't mutate: {}", id, problem))
                .map(data -> data.getAsJsonObject().getAsJsonArray(POOLS_PART))
                .filter(pools -> !pools.isEmpty())
                .ifPresent(pools -> {
                    GiftList list = new GiftList(id, pools);
                    lists.put(id, list);
                    listsByTable.put(table.value(), list);
                });
    }

    private Optional<List<LootPool>> build(Request request) {
        return Optional.ofNullable(listsByTable.get(request.table())).flatMap(list -> POOLS.parse(ops, dataIn(request.version(), list))
                .resultOrPartial(problem -> Constants.LOG.warn("Keeping the gifts {} as they were: {}", list.id(), problem)));
    }

    private record Request(Version version, LootTable table) {
    }
}
