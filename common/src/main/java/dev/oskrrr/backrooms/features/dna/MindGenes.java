package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.features.minds.Attitude;
import dev.oskrrr.backrooms.features.minds.Drive;
import dev.oskrrr.backrooms.features.minds.Mind;
import dev.oskrrr.backrooms.features.minds.Terrain;
import dev.oskrrr.backrooms.features.minds.Urge;
import net.minecraft.world.entity.EntityType;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.ToDoubleBiFunction;
import java.util.stream.Stream;

import static java.util.stream.Collectors.toMap;

final class MindGenes {
    static final Map<Drive, Gene<EntityType<?>>> DRIVES = genesFor(Drive.values(), "creature.drive.", _ -> Urge.values().length, MindGenes::usually);
    static final Map<Terrain, Gene<EntityType<?>>> TERRAINS = genesFor(
            Terrain.values(), "creature.terrain.", terrain -> terrain.library().size(), (_, _) -> Gene.SHARED_CODE);
    static final Gene<EntityType<?>> EXTRA_DROP = Gene.<EntityType<?>>whole("creature.drop", -3, 13, _ -> 0.0).neverBorrowed();
    static final List<Gene<EntityType<?>>> ALL = Stream.of(DRIVES.values().stream(), TERRAINS.values().stream(), Stream.of(EXTRA_DROP))
            .flatMap(Function.identity())
            .toList();

    private static final List<Urge> URGES = List.of(Urge.values());

    private MindGenes() {
    }

    private static <P extends Enum<P>> Map<P, Gene<EntityType<?>>> genesFor(
            P[] parts, String prefix, Function<P, Integer> librarySize, ToDoubleBiFunction<P, EntityType<?>> usualMeaning) {
        return Arrays.stream(parts).collect(toMap(
                Function.identity(),
                part -> Gene.fromLibrary(prefix + part.name().toLowerCase(Locale.ROOT), librarySize.apply(part), _ -> Gene.AS_USUAL,
                        type -> usualMeaning.applyAsDouble(part, type)),
                (first, _) -> first,
                () -> new EnumMap<>(parts[0].getDeclaringClass())));
    }

    private static double usually(Drive drive, EntityType<?> type) {
        return drive.usualUrgeOf(type.getCategory()).map(urge -> Gene.valueOfPiece(urge.ordinal())).orElse((double) Gene.NOTHING);
    }

    static Mind mindOf(EntityType<?> type, Dna<EntityType<?>> dna) {
        Set<Drive> lostDrives = EnumSet.noneOf(Drive.class);
        Map<Drive, Urge> urges = new EnumMap<>(Drive.class);
        DRIVES.forEach((drive, gene) -> {
            Replacement<Urge> replacement = Replacement.of(type, gene, URGES, dna);
            if (!replacement.isAsUsual()) {
                lostDrives.add(drive);
                replacement.piece().ifPresent(urge -> urges.put(drive, urge));
            }
        });
        Map<Terrain, Attitude> attitudes = new EnumMap<>(Terrain.class);
        TERRAINS.forEach((terrain, gene) -> {
            Replacement<Attitude> replacement = Replacement.of(type, gene, terrain.library(), dna);
            if (!replacement.isAsUsual()) {
                attitudes.put(terrain, replacement.piece().orElse(Attitude.IGNORES));
            }
        });
        return Mind.of(lostDrives, urges, attitudes, (int) dna.valueOf(type, EXTRA_DROP));
    }
}
