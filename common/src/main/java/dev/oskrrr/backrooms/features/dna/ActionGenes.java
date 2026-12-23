package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.features.behaviours.Action;
import dev.oskrrr.backrooms.features.behaviours.Behaviour;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.ToDoubleFunction;

record ActionGenes<T>(List<Action> library, Gene<T> action, Gene<T> strength) {
    static <T> ActionGenes<T> of(String name, List<Action> library, Function<T, Optional<Behaviour>> vanilla, Function<T, String> id) {
        return of(name, library, vanilla, _ -> Gene.SHARED_CODE, id);
    }

    static <T> ActionGenes<T> of(
            String name, List<Action> library, Function<T, Optional<Behaviour>> vanilla, ToDoubleFunction<T> unmapped, Function<T, String> id) {
        Function<T, Optional<Behaviour>> tunable = thing -> vanilla.apply(thing).filter(behaviour -> behaviour.action().hasSetting());
        String strengthName = name + ".strength";
        long strengthHash = DnaRandom.hash(strengthName);
        return new ActionGenes<>(
                library,
                Gene.fromLibrary(
                        name + ".action", library.size(),
                        thing -> vanilla.apply(thing).map(behaviour -> valueOf(library, behaviour.action())).orElse((double) Gene.AS_USUAL),
                        thing -> vanilla.apply(thing).map(behaviour -> valueOf(library, behaviour.action())).orElseGet(() -> unmapped.applyAsDouble(thing))),
                Gene.<T>decimal(strengthName, 0.0, 1.0, thing -> tunable.apply(thing)
                        .map(Behaviour::strength)
                        .orElseGet(() -> sleepingStrength(id.apply(thing), strengthHash)))
                        .usuallyMeaning(thing -> tunable.apply(thing).map(Behaviour::strength).orElse(Gene.ABSENT)));
    }

    static double valueOf(List<Action> library, Action action) {
        return action == Action.NOTHING ? Gene.NOTHING : Gene.valueOfPiece(library.indexOf(action));
    }

    Action actionOf(double value) {
        return Gene.pieceOf(library, value).orElse(Action.NOTHING);
    }

    Optional<Behaviour> changed(T thing, Dna<T> vanilla, Dna<T> dna) {
        double value = dna.valueOf(thing, action);
        if (value == Gene.AS_USUAL) {
            return Optional.empty();
        }
        Action chosen = actionOf(value);
        double chosenStrength = dna.valueOf(thing, strength);
        boolean isSameAction = value == vanilla.valueOf(thing, action);
        boolean isSameStrength = !chosen.hasSetting() || chosenStrength == vanilla.valueOf(thing, strength);
        return isSameAction && isSameStrength ? Optional.empty() : Optional.of(new Behaviour(chosen, chosenStrength));
    }

    private static double sleepingStrength(String id, long strengthHash) {
        return DnaRandom.toUnit(DnaRandom.combine(strengthHash, DnaRandom.hash(id)));
    }
}
