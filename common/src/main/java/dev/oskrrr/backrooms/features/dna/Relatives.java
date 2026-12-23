package dev.oskrrr.backrooms.features.dna;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicReferenceArray;

final class Relatives {
    private static final int MOST = 24;

    private final Clues clues;
    private final int things;
    private final int[] groupOfGene;
    private final List<boolean[]> groups = new ArrayList<>();
    private final AtomicReferenceArray<int[]> known;

    Relatives(Clues clues, int things, int[][] carriersOfGenes) {
        this.clues = clues;
        this.things = things;
        this.groupOfGene = Arrays.stream(carriersOfGenes).mapToInt(this::groupOf).toArray();
        this.known = new AtomicReferenceArray<>(things * groups.size());
    }

    private int groupOf(int[] carriers) {
        boolean[] group = new boolean[things];
        Arrays.stream(carriers).forEach(carrier -> group[carrier] = true);
        for (int index = 0; index < groups.size(); index++) {
            if (Arrays.equals(groups.get(index), group)) {
                return index;
            }
        }
        groups.add(group);
        return groups.size() - 1;
    }

    int[] of(int thing, int gene) {
        int group = groupOfGene[gene];
        int place = group * things + thing;
        int[] relatives = known.get(place);
        if (relatives == null) {
            relatives = clues.relativesOf(thing, groups.get(group), MOST);
            known.set(place, relatives);
        }
        return relatives;
    }
}
