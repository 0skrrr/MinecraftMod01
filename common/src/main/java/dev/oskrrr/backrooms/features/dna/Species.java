package dev.oskrrr.backrooms.features.dna;

import it.unimi.dsi.fastutil.objects.Reference2IntMap;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.IntStream;

final class Species<T> {
    static final int UNKNOWN = -1;

    private final List<Gene<T>> genes;
    private final List<T> things;
    private final Reference2IntMap<T> indices = new Reference2IntOpenHashMap<>();
    private final double[] vanilla;
    private final double[] meanings;
    private final long[] thingHashes;
    private final long[] slotHashes;
    private final int[][] carriers;
    private final Clues clues;
    private final Relatives relatives;

    Species(List<Gene<T>> genes, Map<String, T> thingsById) {
        this(genes, thingsById, _ -> List.of());
    }

    Species(List<Gene<T>> genes, Map<String, T> thingsById, Function<T, Collection<String>> traits) {
        TreeMap<String, T> sorted = new TreeMap<>(thingsById);
        this.genes = List.copyOf(genes);
        this.things = List.copyOf(sorted.values());
        this.vanilla = new double[things.size() * genes.size()];
        this.meanings = new double[vanilla.length];
        this.thingHashes = new long[things.size()];
        this.slotHashes = new long[vanilla.length];
        this.indices.defaultReturnValue(UNKNOWN);
        int index = 0;
        for (Map.Entry<String, T> entry : sorted.entrySet()) {
            read(index++, entry.getKey(), entry.getValue());
        }
        this.carriers = IntStream.range(0, genes.size()).mapToObj(this::findCarriers).toArray(int[][]::new);
        this.clues = Clues.of(sorted, traits);
        this.relatives = new Relatives(clues, things.size(), carriers);
    }

    private void read(int thing, String id, T value) {
        indices.put(value, thing);
        long idHash = DnaRandom.hash(id);
        thingHashes[thing] = idHash;
        for (int gene = 0; gene < genes.size(); gene++) {
            int slot = slot(thing, gene);
            vanilla[slot] = genes.get(gene).readVanilla(value);
            meanings[slot] = genes.get(gene).meaning().applyAsDouble(value);
            slotHashes[slot] = DnaRandom.combine(idHash, DnaRandom.hash(genes.get(gene).name()));
        }
    }

    private int[] findCarriers(int gene) {
        return IntStream.range(0, things.size()).filter(thing -> !Double.isNaN(vanilla[slot(thing, gene)])).toArray();
    }

    double understood(int slot, double value) {
        return value == vanilla[slot] ? meanings[slot] : value;
    }

    double takenOverBy(int slot, double understood) {
        if (understood == meanings[slot]) {
            return vanilla[slot];
        }
        return understood < genes.get(slot % genes.size()).min() ? Gene.ABSENT : understood;
    }

    int slot(int thing, int gene) {
        return thing * genes.size() + gene;
    }

    int indexOf(T thing) {
        return indices.getInt(thing);
    }

    int indexOf(Gene<T> gene) {
        return genes.indexOf(gene);
    }

    List<T> things() {
        return things;
    }

    List<Gene<T>> genes() {
        return genes;
    }

    int[] carriersOf(int gene) {
        return carriers[gene];
    }

    int[] relativesOf(int thing, int gene) {
        return relatives.of(thing, gene);
    }

    Clues clues() {
        return clues;
    }

    long thingHash(int thing) {
        return thingHashes[thing];
    }

    long slotHash(int slot) {
        return slotHashes[slot];
    }

    double[] vanilla() {
        return vanilla;
    }
}
