package dev.oskrrr.backrooms.features.dna;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

public record Voice(Map<Cry, SoundEvent> sounds) {
    public static boolean isKnownOf(EntityType<?> creature) {
        return of(creature).isPresent();
    }

    static Optional<Voice> of(EntityType<?> creature) {
        return of(BuiltInRegistries.ENTITY_TYPE.getKey(creature));
    }

    static Optional<Voice> of(Identifier creature) {
        Map<Cry, SoundEvent> sounds = new EnumMap<>(Cry.class);
        for (Cry cry : Cry.values()) {
            BuiltInRegistries.SOUND_EVENT.getOptional(creature.withPath(cry::soundName)).ifPresent(sound -> sounds.put(cry, sound));
        }
        return sounds.size() == Cry.values().length ? Optional.of(new Voice(sounds)) : Optional.empty();
    }

    SoundEvent soundOf(Cry cry) {
        return sounds.get(cry);
    }
}
