# 0008 — Recipes follow their ingredients

**Status: accepted for the recipes slice (issue #29).**

## Context

Recipes are the last facts of build step 5. The [mod description](../mod-description.md#crafting) proposes that recipes belong to the ingredients, that a station only decides how you craft, and that mixed ingredients craft nothing before hybrids exist. Until now crafting ignored versions, so it turned layer items into vanilla ones.

## Decision

- The version of the ingredients picks the recipes. One mixin in `RecipeManager` does this for every station.
- Recipes get genes in the same engine as numbers ([decision 0006](0006-dna-for-facts-and-versions.md)). A gene that isn't a number stores the position of its value in the list of all vanilla values.
- Recipes are read and written as data in Minecraft's own format, so data packs are included.
- Nothing new is saved. Items already carry their version, and recipes are computed from it.

## Alternatives considered

- **Recipes of the place you craft in.** Simpler to explain, but it breaks the rule that things keep their home layer's rules.
- **Let mixed ingredients use the version with the most ingredients.** Friendlier now, but results would change once hybrids arrive in step 7.
- **Remove recipes without a replacement.** By layer 300 only 5% would be left, and nothing could be crafted there.
- **A mixin at every station.** More code, and easy to miss one.

## Consequences

- Vanilla sticks don't combine with layer planks until step 7. Since [decision 0022](0022-hybrids-are-versions-with-a-family-tree.md) they do.
- Changing recipes in a data pack also changes what layers borrow.
- Recipes on clients, such as the recipe book, stay vanilla.
