package dev.oskrrr.backrooms.features.dna;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

public final class Mix {
    static final int MOST_TIMES = 8;
    static final int WHOLE = 10_000;
    static final int LARGEST_FAMILY = 48;

    private static final Comparator<Parent> LARGEST_SHARE_FIRST =
            Comparator.comparingInt(Parent::share).reversed().thenComparing(parent -> parent.version().toNote());

    private final int times;
    private final List<Parent> parents;
    private final int hash;

    Mix(int times, List<Parent> parents) {
        this.times = times;
        this.parents = List.copyOf(parents);
        this.hash = Objects.hash(times, this.parents);
    }

    static Optional<Version> between(Map<Version, Integer> amounts) {
        if (amounts.size() <= 1) {
            return Optional.of(amounts.keySet().stream().findFirst().orElse(Version.VANILLA));
        }
        int times = 1 + amounts.keySet().stream().mapToInt(Version::timesMixed).max().orElse(0);
        return times > MOST_TIMES ? Optional.empty() : Optional.of(versionOf(times, closestFamily(amounts)));
    }

    private static Version versionOf(int times, List<Parent> parents) {
        return parents.size() == 1 ? parents.getFirst().version() : new Version(new Mix(times, parents));
    }

    private static List<Parent> closestFamily(Map<Version, Integer> amounts) {
        Map<Version, Double> shares = new HashMap<>();
        amounts.forEach((version, amount) -> ancestorsOf(version).forEach(
                (ancestor, share) -> shares.merge(ancestor, share * amount, Math::max)));
        List<Version> closest = shares.keySet().stream()
                .sorted(Comparator.<Version>comparingDouble(version -> -shares.get(version)).thenComparing(Version::toNote)).toList();
        List<Version> kept = new ArrayList<>();
        int size = 0;
        for (Version version : closest) {
            if (kept.isEmpty() || size + version.sizeInFamily() <= LARGEST_FAMILY) {
                kept.add(version);
                size += version.sizeInFamily();
            }
        }
        double total = kept.stream().mapToDouble(shares::get).sum();
        return kept.stream().map(version -> Parent.of(version, shares.get(version) / total)).sorted(LARGEST_SHARE_FIRST).toList();
    }

    private static Map<Version, Double> ancestorsOf(Version version) {
        if (version.mix().isEmpty() || !version.runs().isEmpty()) {
            return Map.of(version, 1.0);
        }
        List<Parent> parents = version.mix().get().parents();
        double total = parents.stream().mapToInt(Parent::share).sum();
        return parents.stream().collect(Collectors.toMap(Parent::version, parent -> parent.share() / total, Math::max));
    }

    int times() {
        return times;
    }

    List<Parent> parents() {
        return parents;
    }

    int layers() {
        double total = parents.stream().mapToInt(Parent::share).sum();
        return (int) Math.round(parents.stream().mapToDouble(parent -> parent.share() / total * parent.version().layers()).sum());
    }

    int familySize() {
        return parents.stream().mapToInt(parent -> parent.version().sizeInFamily()).sum();
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof Mix mix && hash == mix.hash && times == mix.times && parents.equals(mix.parents);
    }

    @Override
    public int hashCode() {
        return hash;
    }

    @Override
    public String toString() {
        return VersionText.write(this);
    }

    record Parent(int share, Version version) {
        private static Parent of(Version version, double share) {
            return new Parent(Math.max(1, (int) Math.round(share * WHOLE)), version);
        }
    }
}
