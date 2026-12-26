package dev.oskrrr.backrooms.features.dna;

final class Guesser<T> {
    private static final int RANDOM_LOOKS = 16;
    private static final double IMPORTANCE_OF_CLUES = 0.4;
    private static final double EQUALLY_ALIKE = 1.0E-9;

    private final Species<T> species;
    private final double[] values;
    private final long[] memory;
    private final double[] ordinary;
    private final long[] ordinaryMemory;
    private final PrunedSlots pruned;

    Guesser(Species<T> species, double[] values, long[] memory, double[] ordinary, long[] ordinaryMemory, PrunedSlots pruned) {
        this.species = species;
        this.values = values;
        this.memory = memory;
        this.ordinary = ordinary;
        this.ordinaryMemory = ordinaryMemory;
        this.pruned = pruned;
    }

    double fill(int slot, DnaRandom random) {
        int gene = slot % species.genes().size();
        int thing = slot / species.genes().size();
        boolean isRecognised = random.nextUnit() < species.clues().shareLeft(thing, memory[thing]);
        double guess = isRecognised ? guess(thing, gene, random) : Gene.ABSENT;
        double filled = Double.isNaN(guess) ? imagine(thing, gene, random) : guess;
        return species.genes().get(gene).eitherWay(species.vanilla()[slot], filled, random.nextUnit());
    }

    private double guess(int thing, int gene, DnaRandom random) {
        int[] relatives = species.relativesOf(thing, gene);
        int[] carriers = species.carriersOf(gene);
        double best = Double.NEGATIVE_INFINITY;
        double chosen = Gene.ABSENT;
        int equals = 0;
        for (int look = 0; look < relatives.length + RANDOM_LOOKS; look++) {
            int other = look < relatives.length ? relatives[look] : carriers[random.nextIndex(carriers.length)];
            double offered = offeredBy(other, thing, gene);
            if (Double.isNaN(offered)) {
                continue;
            }
            double likeness = likeness(thing, other);
            boolean isTie = Math.abs(likeness - best) <= EQUALLY_ALIKE;
            equals = isTie ? equals + 1 : 1;
            if (isTie ? random.nextIndex(equals) == 0 : likeness > best) {
                best = likeness;
                chosen = offered;
            }
        }
        return chosen;
    }

    private double imagine(int thing, int gene, DnaRandom random) {
        double invented = species.genes().get(gene).invent(random.nextUnit());
        if (!species.genes().get(gene).isBorrowed()) {
            return invented;
        }
        int[] carriers = species.carriersOf(gene);
        for (int look = 0; look < RANDOM_LOOKS; look++) {
            double offered = offeredBy(carriers[random.nextIndex(carriers.length)], thing, gene);
            if (!Double.isNaN(offered)) {
                return offered;
            }
        }
        return invented;
    }

    private double offeredBy(int other, int thing, int gene) {
        int slot = species.slot(other, gene);
        return other == thing || pruned.contains(slot)
                ? Gene.ABSENT
                : species.takenOverBy(species.slot(thing, gene), species.understood(slot, ordinary[slot]));
    }

    private double likeness(int thing, int other) {
        double clues = species.clues().likeness(thing, memory[thing], other, ordinaryMemory[other]);
        return IMPORTANCE_OF_CLUES * clues + (1.0 - IMPORTANCE_OF_CLUES) * likenessOfFacts(thing, other);
    }

    private double likenessOfFacts(int thing, int other) {
        double alike = 0.0;
        int compared = 0;
        for (int gene = 0; gene < species.genes().size(); gene++) {
            double own = leftIn(values, species.slot(thing, gene));
            double others = leftIn(ordinary, species.slot(other, gene));
            if (!Double.isNaN(own) && !Double.isNaN(others)) {
                alike += 1.0 - species.genes().get(gene).distance(own, others);
                compared++;
            }
        }
        return compared == 0 ? 0.0 : alike / compared;
    }

    private double leftIn(double[] from, int slot) {
        return pruned.contains(slot) ? Gene.ABSENT : species.understood(slot, from[slot]);
    }

    interface PrunedSlots {
        boolean contains(int slot);
    }
}
