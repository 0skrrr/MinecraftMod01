package dev.oskrrr.backrooms.features.dna;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CopiedDataTest {
    private static CompoundTag item(String id) {
        CompoundTag item = new CompoundTag();
        item.putString("id", id);
        item.putInt("count", 1);
        return item;
    }

    private static CompoundTag listing(String key, CompoundTag value) {
        ListTag list = new ListTag();
        list.add(value);
        CompoundTag holder = new CompoundTag();
        holder.put(key, list);
        return holder;
    }

    @Test
    void itemsInsideItemsAreChangedFirst() {
        CompoundTag box = item("box");
        box.put("components", listing("container", listing("item", item("stick"))));
        CompoundTag chest = listing("Items", box);
        chest.putString("id", "chest");

        List<String> changed = new ArrayList<>();
        CopiedData.changeItemsIn(chest, tag -> {
            changed.add(tag.getStringOr("id", ""));
            return tag;
        });

        assertEquals(List.of("stick", "box"), changed);
    }

    @Test
    void pricesOfATraderStayPayable() {
        CompoundTag offer = new CompoundTag();
        offer.put("buy", item("emerald"));
        offer.put("buyB", item("book"));
        offer.put("sell", item("enchanted_book"));

        List<String> changed = new ArrayList<>();
        CopiedData.changeItemsIn(listing("Recipes", offer), tag -> {
            changed.add(tag.getStringOr("id", ""));
            return tag;
        });

        assertEquals(List.of("enchanted_book"), changed);
    }

    @Test
    void creaturesInsideACopyGetTheNextVersion() {
        CompoundTag bee = new CompoundTag();
        bee.putString("id", "bee");
        bee.putString("backrooms:version", "1-31");
        CompoundTag hive = listing("bees", listing("entity_data", bee));

        CopiedData.changeCreaturesIn(hive, version -> version.copiedThrough(33, 33));

        assertEquals("1-31,33", bee.getStringOr("backrooms:version", ""));
    }

    @Test
    void versionsOfItemsAreNotMistakenForCreatures() {
        CompoundTag components = new CompoundTag();
        components.putString("backrooms:version", "1-31");
        CompoundTag stick = item("stick");
        stick.put("components", components);

        CopiedData.changeCreaturesIn(stick, version -> version.copiedThrough(33, 33));

        assertEquals("1-31", components.getStringOr("backrooms:version", ""));
    }
}
