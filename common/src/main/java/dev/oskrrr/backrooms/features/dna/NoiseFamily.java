package dev.oskrrr.backrooms.features.dna;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

record NoiseFamily(String name, TreeMap<String, SoundEvent> noises) {
    static final Pattern OF_BLOCKS = Pattern.compile("(block\\.[a-z0-9_]+)\\.(?!(?:break|step|place|hit|fall)$)([a-z0-9_.]+)");
    static final Pattern OF_ITEMS = Pattern.compile("(item\\.[a-z0-9_]+|entity\\.[a-z0-9_]+(?=\\.(?:throw|retrieve)$)|entity\\.arrow(?=\\.shoot$))\\.([a-z0-9_.]+)");

    private static final Set<String> TOO_LOUD_OR_LONG = Set.of(
            "block.portal", "block.end_portal", "item.elytra", "item.goat_horn", "item.trident.thunder");

    static List<NoiseFamily> allMatching(Pattern pattern) {
        TreeMap<String, NoiseFamily> families = new TreeMap<>();
        for (SoundEvent sound : BuiltInRegistries.SOUND_EVENT) {
            Matcher matcher = pattern.matcher(sound.location().getPath());
            if (matcher.matches() && !TOO_LOUD_OR_LONG.contains(matcher.group()) && !TOO_LOUD_OR_LONG.contains(matcher.group(1))) {
                String name = sound.location().getNamespace() + ":" + matcher.group(1);
                families.computeIfAbsent(name, _ -> new NoiseFamily(name, new TreeMap<>())).noises().put(matcher.group(2), sound);
            }
        }
        return List.copyOf(families.values());
    }

    static Optional<String> kindOf(Pattern pattern, SoundEvent sound) {
        Matcher matcher = pattern.matcher(sound.location().getPath());
        return matcher.matches() ? Optional.of(matcher.group(2)) : Optional.empty();
    }

    SoundEvent counterpartOf(String kind) {
        SoundEvent same = noises.get(kind);
        if (same != null) {
            return same;
        }
        List<SoundEvent> all = List.copyOf(noises.values());
        return all.get((int) Long.remainderUnsigned(DnaRandom.hash(kind), all.size()));
    }
}
