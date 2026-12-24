package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.features.inventions.Inventable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.Arrays;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

record ItemSoundGenes(
        Species<Item> species, SoundLibrary library, Map<ItemSound, Gene<Item>> own, Gene<Item> strike, Gene<Item> noise, List<NoiseFamily> families) {
    static final Gene<Item> PITCH = Gene.<Item>decimal("item.sound.pitch", -1.0, 1.0, _ -> 0.0).neverBorrowed();

    static ItemSoundGenes readVanilla() {
        Map<String, Item> items = BuiltInRegistries.ITEM.entrySet().stream()
                .filter(entry -> !(entry.getValue() instanceof Inventable) && entry.getValue() != Items.AIR)
                .collect(Collectors.toMap(entry -> entry.getKey().identifier().toString(), Map.Entry::getValue));
        List<NoiseFamily> families = NoiseFamily.allMatching(NoiseFamily.OF_ITEMS);
        SoundLibrary library = SoundLibrary.of(Stream.concat(
                families.stream().flatMap(family -> family.noises().values().stream()),
                items.values().stream().flatMap(item -> Arrays.stream(ItemSound.values()).map(kind -> soundOf(item, kind)).flatMap(Optional::stream))));
        Map<ItemSound, Gene<Item>> own = new EnumMap<>(ItemSound.class);
        for (ItemSound kind : ItemSound.values()) {
            own.put(kind, library.gene("item.sound." + kind.lowerCaseName(), item -> soundOf(item, kind).map(library::valueOf).orElse(Gene.ABSENT)));
        }
        Gene<Item> strike = Gene.<Item>fromLibrary("item.sound.strike", library.sounds().size(), _ -> Gene.AS_USUAL)
                .imaginedAsNothing(SoundLibrary.CHANCE_OF_SILENCE);
        Gene<Item> noise = Gene.<Item>fromLibrary("item.sound.noise", families.size(), _ -> Gene.AS_USUAL, item -> Gene.codeOf(item.getClass().getName()))
                .imaginedAsNothing(SoundLibrary.CHANCE_OF_SILENCE);
        List<Gene<Item>> genes = Stream.of(own.values(), List.of(strike, noise, PITCH)).flatMap(Collection::stream).toList();
        return new ItemSoundGenes(new Species<>(genes, items, item -> List.of(item.getClass().getName())), library, own, strike, noise, families);
    }

    private static Optional<SoundEvent> soundOf(Item item, ItemSound kind) {
        return kind.vanillaOf(item.builtInRegistryHolder().components());
    }
}
