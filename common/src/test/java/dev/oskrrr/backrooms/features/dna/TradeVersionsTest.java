package dev.oskrrr.backrooms.features.dna;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import dev.oskrrr.backrooms.Constants;
import net.minecraft.SharedConstants;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponentInitializers;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.ServerPacksSource;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.minecraft.tags.TagLoader;
import net.minecraft.world.item.trading.TradeSet;
import net.minecraft.world.item.trading.TradeSets;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.item.trading.VillagerTrades;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TradeVersionsTest {
    private static final long SEED = 5L;
    private static final Version TENTH = Version.ordinary(10);
    private static final Version DEEP = Version.ordinary(300);

    private static HolderLookup.Provider registries;
    private static DynamicOps<JsonElement> ops;
    private static TradeVersions mutating;
    private static TradeGenes genes;
    private static Map<ResourceKey<VillagerTrade>, JsonFacts> facts;

    @BeforeAll
    static void loadVanillaTrades() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        MultiPackResourceManager data = new MultiPackResourceManager(PackType.SERVER_DATA, List.of(ServerPacksSource.createVanillaPackSource()));
        TagLoader.loadTagsForExistingRegistries(data, RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY)).forEach(Registry.PendingTags::apply);
        registries = VanillaRegistries.createLookup();
        BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(registries).forEach(DataComponentInitializers.PendingComponents::apply);
        ops = registries.createSerializationContext(JsonOps.INSTANCE);
        mutating = new TradeVersions(registries, SEED, MutationEngine.DEFAULT_MUTATION_CHANCE);
        facts = JsonFacts.readAll(registries, Registries.VILLAGER_TRADE, VillagerTrade.CODEC, ops);
        genes = new TradeGenes(JsonFacts.byId(facts));
    }

    private static List<Holder.Reference<VillagerTrade>> trades() {
        return registries.lookupOrThrow(Registries.VILLAGER_TRADE).listElements().toList();
    }

    private static List<ResourceKey<TradeSet>> stocks() {
        return registries.lookupOrThrow(Registries.TRADE_SET).listElementIds().toList();
    }

    private static JsonElement encoded(Holder<VillagerTrade> trade) {
        return VillagerTrade.CODEC.encodeStart(ops, trade.value()).getOrThrow();
    }

    private static long changedTrades(Version version) {
        return trades().stream().filter(trade -> !encoded(mutating.tradeIn(version, trade)).equals(encoded(trade))).count();
    }

    private static <T> long changed(List<T> things, BiFunction<Version, T, JsonObject> data, Version version) {
        return things.stream().filter(thing -> !data.apply(version, thing).equals(data.apply(Version.VANILLA, thing))).count();
    }

    private static JsonObject dataWith(ResourceKey<VillagerTrade> trade, Gene<JsonFacts> gene, double value) {
        JsonFacts known = facts.get(trade);
        Species<JsonFacts> species = genes.species();
        double[] values = species.vanilla().clone();
        values[species.slot(species.indexOf(known), species.indexOf(gene))] = value;
        return genes.dataIn(new Dna<>(species, values), known);
    }

    private static Gene<JsonFacts> gene(String name) {
        return genes.species().genes().stream().filter(gene -> gene.name().equals(name)).findFirst().orElseThrow();
    }

    private static int count(JsonObject trade, String part) {
        return trade.getAsJsonObject(part).get(PossibleCount.COUNT).getAsInt();
    }

    @Test
    void everyVanillaTradeAndStockIsKnown() {
        assertFalse(trades().isEmpty());
        trades().forEach(trade -> assertTrue(mutating.tradeDataIn(DEEP, trade.key()).isPresent(), trade.key().toString()));
        stocks().forEach(stock -> assertTrue(mutating.stockDataIn(DEEP, stock).isPresent(), stock.toString()));
    }

    @Test
    void untouchedTradesFollowTheGame() {
        trades().forEach(trade -> assertEquals(encoded(trade), encoded(mutating.tradeIn(Version.VANILLA, trade)), trade.key().toString()));
    }

    @Test
    void everyTradeOfADeepLayerCanBeBuilt() {
        trades().forEach(trade -> assertNotSame(trade, mutating.tradeIn(DEEP, trade), trade.key().toString()));
    }

    @Test
    void deeperLayersChangeMoreTrades() {
        long shallow = changedTrades(TENTH);
        long deep = changedTrades(DEEP);
        assertTrue(shallow > 0 && shallow < trades().size(), "layer 10 changed " + shallow);
        assertTrue(deep > shallow, "layer 300 changed " + deep);
    }

    @Test
    void professionsChangeWhatTheyDealIn() {
        BiFunction<Version, ResourceKey<TradeSet>, JsonObject> data = (version, stock) -> mutating.stockDataIn(version, stock).orElseThrow();
        assertEquals(0, changed(stocks(), data, Version.VANILLA));
        assertTrue(changed(stocks(), data, DEEP) > changed(stocks(), data, TENTH));
    }

    @Test
    void sameSeedAndVersionGiveTheSameTrades() {
        TradeVersions again = new TradeVersions(registries, SEED, MutationEngine.DEFAULT_MUTATION_CHANCE);
        TradeVersions otherWorld = new TradeVersions(registries, SEED + 1, MutationEngine.DEFAULT_MUTATION_CHANCE);
        assertTrue(trades().stream().allMatch(trade -> mutating.tradeDataIn(DEEP, trade.key()).equals(again.tradeDataIn(DEEP, trade.key()))));
        assertFalse(trades().stream().allMatch(trade -> mutating.tradeDataIn(DEEP, trade.key()).equals(otherWorld.tradeDataIn(DEEP, trade.key()))));
    }

    @Test
    void newGoodsBringTheirEnchantmentsAndKeepTheAmount() {
        Gene<JsonFacts> goods = gene("trade.goods");
        double book = genes.species().vanilla()[genes.species().slot(
                genes.species().indexOf(facts.get(VillagerTrades.LIBRARIAN_1_EMERALD_AND_BOOK_ENCHANTED_BOOK)), genes.species().indexOf(goods))];
        JsonObject changed = dataWith(VillagerTrades.FARMER_1_EMERALD_BREAD, goods, book);
        assertEquals("minecraft:enchanted_book", changed.getAsJsonObject(TradeGenes.GOODS).get("id").getAsString());
        assertTrue(changed.has("given_item_modifiers"));
        assertTrue(changed.has("double_trade_price_enchantments"));
        assertEquals(count(facts.get(VillagerTrades.FARMER_1_EMERALD_BREAD).data(), TradeGenes.GOODS), count(changed, TradeGenes.GOODS));
    }

    @Test
    void mapsThatSearchForStructuresStayWithTheirTrade() {
        String search = "minecraft:exploration_map";
        long maps = trades().stream().filter(trade -> encoded(trade).toString().contains(search)).count();
        assertTrue(maps > 0);
        trades().forEach(trade -> assertEquals(
                encoded(trade).toString().contains(search),
                mutating.tradeDataIn(DEEP, trade.key()).orElseThrow().toString().contains(search), trade.key().toString()));
    }

    @Test
    void secondPaymentCanAppearAndDisappear() {
        Gene<JsonFacts> extra = gene("trade.extra");
        assertTrue(dataWith(VillagerTrades.FARMER_1_EMERALD_BREAD, extra, Gene.NOTHING + 1).has(TradeGenes.EXTRA));
        assertFalse(dataWith(VillagerTrades.FARMER_1_EMERALD_BREAD, extra, Gene.NOTHING).has(TradeGenes.EXTRA));
        assertTrue(facts.get(VillagerTrades.FISHERMAN_1_RAW_COD_AND_EMERALD_COOKED_COD).data().has(TradeGenes.EXTRA));
        assertFalse(dataWith(VillagerTrades.FISHERMAN_1_RAW_COD_AND_EMERALD_COOKED_COD, extra, Gene.NOTHING).has(TradeGenes.EXTRA));
    }

    @Test
    void numbersAreWrittenWhereTheGameReadsThem() {
        assertEquals(17, count(dataWith(VillagerTrades.FARMER_1_WHEAT_EMERALD, TradeGenes.PRICE.gene(), 17), TradeGenes.WANTED));
        assertEquals(9, count(dataWith(VillagerTrades.FARMER_1_WHEAT_EMERALD, TradeGenes.AMOUNT.gene(), 9), TradeGenes.GOODS));
        assertEquals(3, dataWith(VillagerTrades.FARMER_1_WHEAT_EMERALD, TradeGenes.USES.gene(), 3).get("max_uses").getAsInt());
    }

    @Test
    void amountsStayWithinOneStack() {
        trades().forEach(trade -> {
            JsonObject goods = mutating.tradeDataIn(DEEP, trade.key()).orElseThrow().getAsJsonObject(TradeGenes.GOODS);
            if (goods.get("id").getAsString().equals("minecraft:enchanted_book")) {
                assertEquals(1, goods.get(PossibleCount.COUNT).getAsInt());
            }
        });
    }

    @Test
    void mutatedStockNeverRollsForever() {
        Optional<Identifier> sequence = Optional.of(Constants.id("sequence"));
        TradeSet mutated = mutating.offering(DEEP, HolderSet.direct(trades().subList(0, 2)), ConstantValue.exactly(2.0F), sequence);
        assertFalse(mutated.allowDuplicates());
        assertEquals(2, mutated.getTrades().size());
        assertEquals(sequence, mutated.randomSequence());
    }

    @Test
    void unknownStockStaysAsItIs() {
        TradeSet vanilla = registries.lookupOrThrow(Registries.TRADE_SET).getOrThrow(TradeSets.WANDERING_TRADER_COMMON).value();
        ResourceKey<TradeSet> unknown = ResourceKey.create(Registries.TRADE_SET, Constants.id("unknown"));
        assertSame(vanilla, mutating.stockIn(DEEP, unknown, vanilla));
    }
}
