package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.features.behaviours.Action;
import dev.oskrrr.backrooms.features.behaviours.Behaviour;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public record Idea(Map<Trait, Double> traits) {
    private static final double CHANCE_OF_NO_ACTION = 0.5;

    public Idea {
        traits = new EnumMap<>(traits);
    }

    public double strengthOf(Trait trait) {
        return traits.get(trait);
    }

    public <P> P pick(Trait trait, List<P> choices) {
        return choices.get((int) (strengthOf(trait) * choices.size()));
    }

    public Optional<Behaviour> behaviour(Trait action, Trait strength, List<Action> library) {
        double left = (strengthOf(action) - CHANCE_OF_NO_ACTION) / (1.0 - CHANCE_OF_NO_ACTION);
        return left < 0.0
                ? Optional.empty()
                : Optional.of(new Behaviour(library.get((int) (left * library.size())), strengthOf(strength)));
    }
}
