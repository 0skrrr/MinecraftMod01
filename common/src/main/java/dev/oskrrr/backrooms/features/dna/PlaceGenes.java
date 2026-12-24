package dev.oskrrr.backrooms.features.dna;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.attribute.AmbientSounds;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributes;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.ToDoubleFunction;
import java.util.stream.Stream;

record PlaceGenes(Species<Place> species, @Nullable Place layer, Gene<Place> ambience, List<AmbientSounds> ambiences) {
    static final Gene<Place> GRAVITY = sameEverywhere("world.gravity", 0.2, 1.25);
    static final Gene<Place> LANDING = sameEverywhere("world.landing", 0.0, 2.5);
    static final Gene<Place> APPETITE = sameEverywhere("world.appetite", 0.0, 3.0);
    static final Gene<Place> HEALING = sameEverywhere("world.healing", 0.0, 3.0);
    static final Gene<Place> BREATH = sameEverywhere("world.breath", 0.25, 3.0);
    static final Gene<Place> AIR = Gene.<Place>choice("world.air", Air.values().length, _ -> Air.AS_USUAL.ordinal()).neverBorrowed();
    static final Gene<Place> PITCH = Gene.<Place>decimal("world.pitch", -1.0, 1.0, _ -> 0.0).neverBorrowed();
    static final Gene<Place> EARSHOT = sameEverywhere("world.earshot", 0.25, 3.0);
    static final Gene<Place> TORCH_HUE = Gene.<Place>decimal("world.torch_hue", 0.0, 1.0, _ -> 0.0).neverBorrowed();
    static final Gene<Place> GLOW = colour("world.glow", EnvironmentAttributes.AMBIENT_LIGHT_COLOR);
    static final Gene<Place> FOG = colour("world.fog", EnvironmentAttributes.FOG_COLOR);
    static final Gene<Place> CLARITY = Gene.decimal("world.clarity", 5.0, 11.0, PlaceGenes::clarity);
    static final Gene<Place> DRIES_WATER = yesOrNo("world.dries_water", EnvironmentAttributes.WATER_EVAPORATES);
    static final Gene<Place> RUSHES_LAVA = yesOrNo("world.rushes_lava", EnvironmentAttributes.FAST_LAVA);
    static final Gene<Place> TURNS_PIGLINS = yesOrNo("world.turns_piglins", EnvironmentAttributes.PIGLINS_ZOMBIFY);

    private static final double UNCHANGED = 1.0;
    private static final int COLOURS = 1 << 24;
    private static final List<Gene<Place>> FIXED = List.of(
            GRAVITY, LANDING, APPETITE, HEALING, BREATH, AIR, PITCH, EARSHOT, TORCH_HUE, GLOW, FOG, CLARITY, DRIES_WATER, RUSHES_LAVA, TURNS_PIGLINS);

    static PlaceGenes readVanilla(HolderLookup.Provider registries) {
        return of(Place.allIn(registries));
    }

    static PlaceGenes of(Map<String, Place> places) {
        TreeMap<String, Place> sorted = new TreeMap<>(places);
        List<AmbientSounds> ambiences = sorted.values().stream()
                .map(place -> place.valueOf(EnvironmentAttributes.AMBIENT_SOUNDS))
                .filter(sounds -> !sounds.equals(AmbientSounds.EMPTY))
                .distinct()
                .toList();
        ToDoubleFunction<Place> vanilla = place -> ambienceOf(place, ambiences);
        Gene<Place> ambience = Gene.fromLibrary("world.ambience", ambiences.size(), vanilla, vanilla);
        Species<Place> species = new Species<>(Stream.concat(FIXED.stream(), Stream.of(ambience)).toList(), sorted, Place::traits);
        return new PlaceGenes(species, sorted.get(Place.LAYER), ambience, ambiences);
    }

    private static double ambienceOf(Place place, List<AmbientSounds> ambiences) {
        AmbientSounds sounds = place.valueOf(EnvironmentAttributes.AMBIENT_SOUNDS);
        return sounds.equals(AmbientSounds.EMPTY) ? Gene.NOTHING : Gene.valueOfPiece(ambiences.indexOf(sounds));
    }

    private static double clarity(Place place) {
        return StrictMath.log(place.valueOf(EnvironmentAttributes.FOG_END_DISTANCE)) / StrictMath.log(2.0);
    }

    private static Gene<Place> sameEverywhere(String name, double min, double max) {
        return Gene.<Place>decimal(name, min, max, _ -> UNCHANGED).neverBorrowed();
    }

    private static Gene<Place> colour(String name, EnvironmentAttribute<Integer> attribute) {
        return Gene.choice(name, COLOURS, place -> place.valueOf(attribute) & (COLOURS - 1));
    }

    private static Gene<Place> yesOrNo(String name, EnvironmentAttribute<Boolean> attribute) {
        return Gene.choice(name, 2, place -> place.valueOf(attribute) ? 1.0 : 0.0);
    }
}
