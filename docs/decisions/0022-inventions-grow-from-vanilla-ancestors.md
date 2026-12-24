# 0022 — Inventions grow from vanilla ancestors

**Status: accepted (issue #60).**

## Context

Layers that no longer recognise things should invent new blocks, items and recipes. They have to look new, have to be playable, can't be drawn by hand, and the server and every client have to agree on them without sending anything.

## Decision

- **A fixed pool of slots, filled per version.** A slot plus a version is an invention. This way inventions travel, stack and get copied like everything else.
- **An invention is a combination of vanilla things.** One gives the shape, one the colours, one the numbers. Nothing is made of random pixels or random numbers.
- **It exists because of its version, not because of its layer.** It is worked out from the same runs of layers as every other mutation, so a brought or copied invention stays what it was.
- **Ideas survive.** A layer inherits the inventions of the layer above and changes them slowly, instead of starting over.
- **Blocks come in kinds.** Minecraft decides per registered block whether it hides its neighbours and what it sounds like, and doesn't ask for a position. So those two things belong to the slot.
- **The ancestors are the recipe.** A player who looks at the thing and reads its name can work out how to make it.
- **Pictures are recoloured on the client** while the game runs, from the player's own resource packs. The mod ships no picture.

- **Creatures are one kind of mob in the code.** It has its own simple brain and borrows everything else: the body from one mob, the numbers, voice and drops from others. On the client a stand-in of the body's kind is drawn in its place.

## Alternatives considered

- **Creatures that really are the mob they look like,** with other numbers. That is what [mutated mobs](0011-creatures-carry-their-version.md) already are, and their goals can't be mixed freely.
- **Registering blocks and items while the world runs.** Registries are frozen, and every client would have to be told. The [dimensions](0003-dimensions-at-runtime.md) already need this trick and it is the most fragile part of the mod.
- **One slot that stores what it is in its data.** A single block with a block entity could be anything, but thousands of block entities are slow, and hiding neighbours would never work.
- **Random recipes.** Nobody could find them without a list, and the mod explains nothing in the game.
- **Names of made-up syllables.** They would hide the recipe and could form rude words.
- **More slots.** 16 blocks, 16 items and 8 creatures fill up slowly and still give deep layers more than anyone will find on one visit. Adding slots later is safe, removing them isn't.

## Consequences

- Names and looks give away the recipe, which is meant.
- The items and blocks of installed mods become ancestors too.
- Changing the order or the rules of the ancestor lists changes the inventions of existing worlds.
