# 0020 — World rules are guessed from biomes

**Status: accepted for the world rules slice (issue #57).**

## Context

Gravity, hunger, breath, light and sound belong to a layer and not to a thing in it. [Decision 0018](0018-gaps-are-filled-by-guessing-the-original.md) asks for gaps to be guessed from the things that are most alike, but there is only one layer to look at, and no list of world rules to compare it with.

## Decision

- **A layer is a place, and so is every biome.** A biome together with its dimension has the same rules: light, fog, sounds, whether water evaporates. That gives 65 places to guess from.
- **Rules the game doesn't store are the same everywhere.** Gravity or appetite are 1 in every biome. They are guessed right until the layer forgets what it is, and then imagined within limits.
- **What the game knows as an environment attribute stays one.** The mod adds a layer on top instead of changing each place that reads it.
- **Everything else is a factor** on the number the game computes.
- **Limits come from playing, not from the engine.** A layer nobody can move in is not strange but broken.

## Alternatives considered

- **Compare the layer only with the three vanilla dimensions.** Too few to guess from, and all layers would look like one of them.
- **Always imagine, as fire and fluids do.** Gravity would be wrong in one of a hundred worlds in layer 1 already, and the guess that was asked for would be missing.
- **Change gravity through the attribute of each creature.** It is how [bodies](0011-creatures-carry-their-version.md) work, but items, arrows and falling sand have no attributes, and every creature would have to be updated when it changes layers.
- **Air you can't breathe on land.** A player who falls into such a layer would die without a way to prevent it, and can't know before.
- **Gravity up to double.** A jump would reach less than 0.8 blocks and players would be stuck in the first hole.

## Consequences

- Shallow layers mostly differ in light, fog and sound. Strange gravity or hunger starts to turn up around layer 30.
- Existing layers get new rules, because rules are computed and not saved.
- Biome mods and data packs change what layers guess.
- Adding or removing a gene changes the others, as in every species of the engine.
