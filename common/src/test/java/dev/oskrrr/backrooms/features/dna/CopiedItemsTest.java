package dev.oskrrr.backrooms.features.dna;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CopiedItemsTest {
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
        CopiedItems.changeItemsIn(chest, tag -> {
            changed.add(tag.getStringOr("id", ""));
            return tag;
        });

        assertEquals(List.of("stick", "box"), changed);
    }
}
