package dev.oskrrr.backrooms.features.dna;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

record ItemSounds(Map<ItemSound, SoundEvent> own, Replacement<SoundEvent> strike, Replacement<NoiseFamily> noise, double pitch) {
    static final ItemSounds VANILLA = new ItemSounds(Map.of(), Replacement.asUsual(), Replacement.asUsual(), 1.0);

    static ItemSounds of(Item item, ItemSoundGenes genes, Dna<Item> vanilla, Dna<Item> dna) {
        Map<ItemSound, SoundEvent> own = new EnumMap<>(ItemSound.class);
        genes.own().forEach((kind, gene) -> dna.changedFrom(vanilla, item, gene).ifPresent(value -> own.put(kind, genes.library().soundOf(value))));
        return new ItemSounds(
                own,
                Replacement.of(item, genes.strike(), genes.library().sounds(), dna),
                Replacement.of(item, genes.noise(), genes.families(), dna),
                Math.pow(2.0, dna.valueOf(item, ItemSoundGenes.PITCH)));
    }

    Optional<Utterance> own(ItemSound kind, Utterance vanilla) {
        SoundEvent sound = own.getOrDefault(kind, vanilla.sound());
        return SoundLibrary.isSilent(sound) ? Optional.empty() : Optional.of(pitched(sound, vanilla));
    }

    Optional<Utterance> strike(Utterance vanilla) {
        return strike.isNothing() ? Optional.empty() : Optional.of(pitched(strike.piece().orElse(vanilla.sound()), vanilla));
    }

    Optional<Utterance> noise(String kind, Utterance vanilla) {
        return noise.isNothing()
                ? Optional.empty()
                : Optional.of(pitched(noise.piece().map(family -> family.counterpartOf(kind)).orElse(vanilla.sound()), vanilla));
    }

    private Utterance pitched(SoundEvent sound, Utterance vanilla) {
        return new Utterance(sound, (float) (vanilla.pitch() * pitch));
    }
}
