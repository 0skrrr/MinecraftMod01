package dev.oskrrr.backrooms.features.dna;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

final class RecipeGenes {
    static final Gene<RecipeFacts> COUNT = Gene.whole("recipe.count", 1, 99, RecipeFacts::count);
    static final Gene<RecipeFacts> COOKING_TIME = Gene.whole("recipe.cooking_time", 1, 1200, RecipeFacts::cookingTime);

    private final Map<String, Choice> choices;
    private final Species<RecipeFacts> species;

    RecipeGenes(List<RecipeFacts> recipes) {
        this.choices = readChoices(recipes);
        List<Gene<RecipeFacts>> genes = new ArrayList<>(List.of(COUNT, COOKING_TIME));
        choices.values().forEach(choice -> genes.add(choice.gene()));
        this.species = new Species<>(genes, recipes.stream().collect(Collectors.toMap(RecipeFacts::id, recipe -> recipe)));
    }

    Species<RecipeFacts> species() {
        return species;
    }

    Optional<JsonObject> changedData(RecipeFacts recipe, Dna<RecipeFacts> dna) {
        Map<String, JsonElement> chosen = new HashMap<>();
        recipe.choices().keySet().forEach(name -> chosen.put(name, choices.get(name).valueIn(dna, recipe)));
        double count = dna.valueOf(recipe, COUNT);
        double cookingTime = dna.valueOf(recipe, COOKING_TIME);
        boolean isUnchanged = chosen.equals(recipe.choices())
                && Double.compare(count, COUNT.readVanilla(recipe)) == 0
                && Double.compare(cookingTime, COOKING_TIME.readVanilla(recipe)) == 0;
        return isUnchanged ? Optional.empty() : Optional.of(recipe.changedTo(chosen, count, cookingTime));
    }

    private static Map<String, Choice> readChoices(List<RecipeFacts> recipes) {
        Map<String, List<JsonElement>> options = new TreeMap<>();
        recipes.forEach(recipe -> recipe.choices().forEach((name, value) -> options.computeIfAbsent(name, _ -> new ArrayList<>()).add(value)));
        Map<String, Choice> choices = new TreeMap<>();
        options.forEach((name, values) -> choices.put(name, Choice.between(name, values)));
        return choices;
    }

    private record Choice(Gene<RecipeFacts> gene, List<JsonElement> options) {
        static Choice between(String name, List<JsonElement> values) {
            List<JsonElement> options = values.stream().distinct().sorted(Comparator.comparing(JsonElement::toString)).toList();
            Map<JsonElement, Integer> positions = new HashMap<>();
            options.forEach(option -> positions.put(option, positions.size()));
            Gene<RecipeFacts> gene = Gene.choice(name, options.size(), recipe -> {
                Integer position = positions.get(recipe.choices().get(name));
                return position == null ? Gene.ABSENT : position;
            });
            return new Choice(gene, options);
        }

        JsonElement valueIn(Dna<RecipeFacts> dna, RecipeFacts recipe) {
            return options.get((int) dna.valueOf(recipe, gene));
        }
    }
}
