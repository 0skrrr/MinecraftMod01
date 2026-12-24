package dev.oskrrr.backrooms.features.builds;

import dev.oskrrr.backrooms.features.builds.MobCopier.SavedEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MobCopierTest {
    private static CompoundTag entity(String id) {
        CompoundTag entity = new CompoundTag();
        entity.putString("id", id);
        return entity;
    }

    private static CompoundTag memory(String key) {
        CompoundTag value = new CompoundTag();
        value.putString(key, "minecraft:overworld");
        CompoundTag memory = new CompoundTag();
        memory.put("value", value);
        return memory;
    }

    @Test
    void passengersAreCopiedOnTheirOwn() {
        CompoundTag boat = entity("boat");
        ListTag passengers = new ListTag();
        passengers.add(entity("villager"));
        boat.put("Passengers", passengers);

        List<SavedEntity> found = MobCopier.withPassengers(boat, false).toList();

        assertEquals(List.of("boat", "villager"), found.stream().map(saved -> saved.data().getStringOr("id", "")).toList());
        assertEquals(List.of(false, true), found.stream().map(SavedEntity::isHeld).toList());
    }

    @Test
    void leashedMobsAreHeld() {
        CompoundTag zombie = entity("zombie");
        zombie.put("leash", new CompoundTag());
        assertTrue(MobCopier.withPassengers(zombie, false).allMatch(SavedEntity::isHeld));
    }

    @Test
    void aCopyForgetsWhatTiesItToTheOriginalsWorld() {
        CompoundTag memories = new CompoundTag();
        memories.put("minecraft:home", memory("dimension"));
        memories.put("minecraft:last_slept", memory("time"));
        CompoundTag brain = new CompoundTag();
        brain.put("memories", memories);
        CompoundTag villager = entity("villager");
        villager.put("Brain", brain);
        villager.putIntArray("UUID", new int[]{1, 2, 3, 4});
        villager.put("leash", new CompoundTag());

        CompoundTag copy = MobCopier.withoutTies(villager);

        CompoundTag kept = copy.getCompoundOrEmpty("Brain").getCompoundOrEmpty("memories");
        assertFalse(copy.contains("UUID"));
        assertFalse(copy.contains("leash"));
        assertFalse(kept.contains("minecraft:home"));
        assertTrue(kept.contains("minecraft:last_slept"));
        assertTrue(memories.contains("minecraft:home"));
    }
}
