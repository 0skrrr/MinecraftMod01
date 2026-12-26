# 0018 — Gaps are filled by guessing the original

**Status: accepted (issue #52).** It replaces the filling step of [decision 0006](0006-dna-for-facts-and-versions.md) and the "always invented" rule of [decision 0010](0010-fire-and-fluids-follow-what-spreads-them.md).

## Context

A gap used to be filled with the value of a random thing that looked a bit similar, or with something invented. Oak planks could get the hardness of obsidian in layer 1. 0skrrr asked for gaps to be filled by really trying to guess how a thing was before: not only its looks, but also its behaviour, its numbers and everything else it does.

## Decision

- **Guess from the things that are most alike.** Things are compared by the words of their id, a few traits such as the sound of a block, and the genes that are left. The most similar one decides.
- **Never look up the original.** Guesses use only what is left in the layer before. So mistakes happen, and deeper layers build on them.
- **Layers forget.** Each layer forgets each clue with the same chance as it removes genes. The more is forgotten, the more often a gap is imagined like before.
- **The game's own code is compared by what it does.** "As usual" says nothing, so the engine compares a known meaning: nothing, a piece of the library, or the class that holds the code. A thing gets its own code back only if the guess means the same.
- **Sizes and speeds are compared as real values.** Compared with vanilla, every creature would have size 1 and every guess would be perfect.
- **A coin decides whether a size grows or shrinks** (issue #98). The guess only says by how much. Real heights alone made tall creatures shrink and short ones grow. Speed keeps its guess.
- **One engine for everything.** Fire, fluids and body parts use it too, although they have little to compare with.

- **Pictures take the pattern from others and the colours from themselves.** That way a door stays brown when it is guessed from a white one.

## Alternatives considered

- **Restoring the original with some chance.** Simple, but it isn't a guess, and its mistakes would make no sense.
- **An AI model.** It could guess more freely, but it would have to run on every player's computer with exactly the same result.
- **Guessing without forgetting.** Tried on paper. Names never change, so layer 300 would still look like layer 10, and nothing strange would be left.
- **Rare words count more.** Tried. It made oak logs more similar to oak planks than to birch logs, and more guesses were wrong.
- **Rewriting the game's code.** Ruled out by [decision 0002](0002-everything-as-data.md). Behaviour is still built from the library.

- **Copying pixels from similar pictures.** It would paint white spots into brown planks.
- **Comparing pictures with the relatives of the same layer.** That is what the engine does for facts, but here one texture would need hundreds of others to be painted first.

## Consequences

- Shallow layers are much closer to vanilla. In layer 1, 90% of the lost hardness values come back exactly, where it was 15%. Layer 300 is about as strange as before.
- Existing layers change, because versions are computed and not saved. Numbers that are already written on items stay as they are.
- Losing what happens on landing now means normal fall damage. Before, it meant none.
- Adding a gene now also needs a meaning if it holds "as usual". Without one, things count as doing the same.
- Deep layers take about twice as long to compute as before, still once per version.
