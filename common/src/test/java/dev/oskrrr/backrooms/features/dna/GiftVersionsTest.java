package dev.oskrrr.backrooms.features.dna;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import dev.oskrrr.backrooms.Constants;
import dev.oskrrr.backrooms.shared.game.VanillaRegistryData;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GiftVersionsTest {
    private static final long SEED = 5L;
    private static final Version TENTH = Version.ordinary(10);
    private static final Version DEEP = Version.ordinary(300);
    private static final String BARTERING = "minecraft:gameplay/piglin_bartering";
    private static final String CAT = "minecraft:gameplay/cat_morning_gift";
    private static final String CHICKEN = "minecraft:gameplay/chicken_lay";

    private static HolderLookup.Provider registries;
    private static HolderLookup.RegistryLookup<LootTable> tables;
    private static DynamicOps<JsonElement> ops;
    private static GiftVersions mutating;

    @BeforeAll
    static void loadVanillaGifts() {
        registries = VanillaData.registries();
        tables = VanillaData.lootTables(registries);
        ops = registries.createSerializationContext(JsonOps.INSTANCE);
        mutating = new GiftVersions(registries, tables, SEED, MutationEngine.DEFAULT_MUTATION_CHANCE);
    }

    private static List<LootTable> giftTables() {
        return tables.listElements().map(table -> table.value()).filter(GiftVersions::holdsGifts).toList();
    }

    private static JsonElement encoded(List<LootPool> pools) {
        return LootPool.CODEC.listOf().encodeStart(ops, pools).getOrThrow();
    }

    private static long changedLists(GiftVersions versions, Version version) {
        return versions.lists().values().stream().filter(list -> !versions.dataIn(version, list).equals(versions.dataIn(Version.VANILLA, list))).count();
    }

    private static List<JsonObject> giftsIn(Version version) {
        List<JsonObject> gifts = new ArrayList<>();
        mutating.lists().values().forEach(list -> new GiftList(list.id(), mutating.dataIn(version, list)).withGifts((_, entry) -> {
            gifts.add(entry);
            return entry;
        }));
        return gifts;
    }

    private static Gift gift(String entry) {
        return Gift.read(JsonParser.parseString(worded(entry)).getAsJsonObject());
    }

    private static JsonObject goods(String goods) {
        return JsonParser.parseString(worded(goods)).getAsJsonObject();
    }

    private static String worded(String json) {
        return json.replace("functions:", LootWords.CHANGES + ":").replace("function:", LootWords.CHANGE + ":");
    }

    private static GiftVersions fromPack(String pools) {
        JsonObject table = new JsonObject();
        table.addProperty("type", "minecraft:gift");
        table.add("pools", JsonParser.parseString(worded(pools)));
        LootTable parsed = LootTable.DIRECT_CODEC.parse(registries.createSerializationContext(JsonOps.INSTANCE), table).getOrThrow();
        return new GiftVersions(registries, VanillaData.lookupOf(Map.of(Constants.id("pack"), parsed)), SEED, MutationEngine.DEFAULT_MUTATION_CHANCE);
    }

    @Test
    void everythingCreaturesGiveIsKnownAndNothingElse() {
        assertTrue(mutating.lists().keySet().containsAll(List.of(BARTERING, CAT, CHICKEN, "minecraft:gameplay/hero_of_the_village/baby_gift")));
        assertEquals(giftTables().size(), mutating.lists().size());
        assertFalse(mutating.lists().containsKey("minecraft:entities/cow"));
        assertTrue(mutating.poolsIn(DEEP, LootTable.EMPTY).isEmpty());
    }

    @Test
    void untouchedGiftsFollowTheGame() {
        giftTables().forEach(table -> assertEquals(
                LootTable.DIRECT_CODEC.encodeStart(ops, table).getOrThrow().getAsJsonObject().get("pools"),
                encoded(mutating.poolsIn(Version.VANILLA, table).orElseThrow())));
    }

    @Test
    void everyGiftOfADeepLayerCanBeBuilt() {
        List.of(TENTH, DEEP, Version.ordinary(10_000)).forEach(version ->
                giftTables().forEach(table -> assertTrue(mutating.poolsIn(version, table).isPresent())));
    }

    @Test
    void deeperLayersChangeMoreGifts() {
        assertEquals(0, changedLists(mutating, Version.VANILLA));
        long shallow = changedLists(mutating, TENTH);
        long deep = changedLists(mutating, DEEP);
        assertTrue(shallow > 0, "layer 10 changed " + shallow);
        assertTrue(deep > shallow, "layer 300 changed " + deep);
    }

    @Test
    void sameSeedAndVersionGiveTheSameGifts() {
        GiftVersions again = new GiftVersions(registries, tables, SEED, MutationEngine.DEFAULT_MUTATION_CHANCE);
        GiftVersions otherWorld = new GiftVersions(registries, tables, SEED + 1, MutationEngine.DEFAULT_MUTATION_CHANCE);
        assertTrue(mutating.lists().values().stream().allMatch(list -> mutating.dataIn(DEEP, list).equals(again.dataIn(DEEP, again.lists().get(list.id())))));
        assertFalse(mutating.lists().values().stream().allMatch(list -> mutating.dataIn(DEEP, list).equals(otherWorld.dataIn(DEEP, otherWorld.lists().get(list.id())))));
    }

    @Test
    void creaturesOfDeepLayersGiveWhatOthersGave() {
        LootTable bartering = tables.getOrThrow(BuiltInLootTables.PIGLIN_BARTERING).value();
        assertFalse(encoded(mutating.poolsIn(DEEP, bartering).orElseThrow()).equals(encoded(mutating.poolsIn(Version.VANILLA, bartering).orElseThrow())));
    }

    @Test
    void giftsAreReadAgainAfterAReload() {
        assertTrue(mutating.wereReadFrom(tables));
        assertFalse(mutating.wereReadFrom(VanillaData.lootTables(registries)));
    }

    @Test
    void newGoodsBringTheirEnchantmentsAndKeepTheAmount() {
        Gift string = gift("{type:'minecraft:item',name:'minecraft:string',weight:20,functions:[{function:'minecraft:set_count',count:{type:'minecraft:uniform',min:3,max:9}}]}");
        JsonObject changed = string.changedTo(
                goods("{name:'minecraft:potion',functions:[{function:'minecraft:set_potion',id:'minecraft:water'}]}"), string.least(), string.most(), 5);
        assertEquals("minecraft:potion", changed.get("name").getAsString());
        assertEquals(5, changed.get("weight").getAsInt());
        JsonArray changes = changed.getAsJsonArray(LootWords.CHANGES);
        assertEquals("minecraft:set_count", changes.get(0).getAsJsonObject().get(LootWords.CHANGE).getAsString());
        assertEquals("minecraft:set_potion", changes.get(1).getAsJsonObject().get(LootWords.CHANGE).getAsString());
        assertEquals(1, changes.get(0).getAsJsonObject().getAsJsonObject("count").get("max").getAsInt());
    }

    @Test
    void amountsAreInOrderAndWithinOneStack() {
        Gift leather = gift("{type:'minecraft:item',name:'minecraft:leather'}");
        JsonObject swapped = leather.changedTo(leather.goods(), 12, 4, 1).getAsJsonArray(LootWords.CHANGES).get(0).getAsJsonObject().getAsJsonObject("count");
        assertEquals(4, swapped.get("min").getAsInt());
        assertEquals(12, swapped.get("max").getAsInt());
        JsonObject pearls = leather.changedTo(goods("{name:'minecraft:ender_pearl'}"), 30, 60, 1).getAsJsonArray(LootWords.CHANGES).get(0).getAsJsonObject().getAsJsonObject("count");
        assertEquals(16, pearls.get("min").getAsInt());
        assertEquals(16, pearls.get("max").getAsInt());
    }

    @Test
    void conditionsStayWithTheirPlaceInTheList() {
        long conditions = giftsIn(Version.VANILLA).stream().filter(entry -> entry.has(LootWords.CONDITIONS)).count();
        assertTrue(conditions > 0);
        JsonArray eggs = mutating.lists().get(CHICKEN).withGifts((_, entry) -> Gift.read(entry).changedTo(goods("{name:'minecraft:obsidian'}"), 1, 1, 1));
        assertTrue(eggs.toString().contains("minecraft:obsidian"));
        assertFalse(eggs.toString().contains("minecraft:egg\""));
        assertEquals(3, eggs.toString().split("minecraft:chicken/variant", -1).length - 1);
    }

    @Test
    void amountsTheEngineCannotReadStayWithTheGoods() {
        Gift random = gift("{type:'minecraft:item',name:'minecraft:leather',functions:[{function:'minecraft:set_count',count:{type:'minecraft:binomial',n:3,p:0.5}}]}");
        assertTrue(Double.isNaN(random.least()));
        assertTrue(random.goods().toString().contains("minecraft:binomial"));
        assertEquals(random.entry().get(LootWords.CHANGES), random.changedTo(random.goods(), Gene.ABSENT, Gene.ABSENT, 1).get(LootWords.CHANGES));
    }

    @Test
    void mapsThatSearchForStructuresStayWithTheirGift() {
        GiftVersions maps = fromPack("""
                [{rolls:1,entries:[
                    {type:'minecraft:item',name:'minecraft:map',functions:[{function:'minecraft:exploration_map',destination:'STRUCTURES'}]},
                    {type:'minecraft:item',name:'minecraft:dirt'},
                    {type:'minecraft:item',name:'minecraft:stone'}]}]""".replace("STRUCTURES", VanillaRegistryData.MAPPED_STRUCTURES));
        GiftList list = maps.lists().values().iterator().next();
        JsonArray entries = maps.dataIn(Version.ordinary(3000), list).get(0).getAsJsonObject().getAsJsonArray("entries");
        assertTrue(StructureSearch.isIn(entries.get(0)));
        assertFalse(StructureSearch.isIn(entries.get(1)));
        assertFalse(StructureSearch.isIn(entries.get(2)));
    }

    @Test
    void packsWithoutAnyItemsDontBreakAnything() {
        GiftVersions empty = fromPack("[{rolls:1,entries:[{type:'minecraft:empty'}]}]");
        GiftList list = empty.lists().values().iterator().next();
        assertEquals(1, empty.dataIn(DEEP, list).size());
    }
}
