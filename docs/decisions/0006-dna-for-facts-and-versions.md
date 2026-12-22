# 0006 — DNA for facts, and versions

**Status: accepted for the first slice (issue #23).**

## Context

Build step 5 starts the mutation engine. Every layer damages the facts of the things in it, such as numbers, textures and recipes, and fills the gaps ([decision 0002](0002-everything-as-data.md)). Things keep their home layer's rules wherever they go, so the game has to know which version of a thing it is looking at. Versions change what is saved in a world, so they have to exist from the first mutation on. Adding them later would break saved worlds.

## Decision

### DNA

- Each block, item and entity type has **DNA**: a list of named **genes** with a value and allowed limits, for example `block.hardness` between 0 and 50, or `item.max_stack_size` between 1 and 99.
- Vanilla DNA is read from the player's own game when the server starts. Nothing is copied into the jar.
- The first slice covers **numbers only**. Textures and recipes follow as later slices of step 5, with the same model.

| Thing | Genes in the first slice |
|---|---|
| Block | Hardness, explosion resistance, friction, speed factor, jump factor, light emission |
| Item | Max stack size, max damage, food nutrition, food saturation |

### Pruning and filling

- **Pruning:** in each layer, each gene of each thing is removed with the mutation chance, 1% by default.
- **Filling:** the filler sees only the genes that are left. A removed gene gets a value drawn from the same gene of other things in that layer, weighted towards things whose remaining genes look similar. To stay fast it looks at 8 random candidates, not at all of them. It never sees the original value, so the result can be anything another block or item has.
- **Deterministic:** every random draw is seeded from the world seed, the layer, the thing's id and the gene's name. The server and every client get the same answer without sending it.
- Layer N mutates layer N−1's DNA, never vanilla's directly.
- **Out of reach:** a value outside the limits, such as bedrock's hardness, is not a gene. It never changes and is never borrowed.
- **A floor:** numbers stop changing below layer 10,000, so that no layer number can freeze the server.

### Versions

- A **version** is the list of layers that mutated a thing, stored as runs, such as "1 to 31, then 33". The DNA of a version is vanilla DNA run through each layer in the list. Results are cached per thing and version.
- Nothing from the Overworld carries a version. No version means vanilla.
- **Items** carry their version in a data component, `backrooms:version`. Items with different versions then differ in their components, so they don't stack, which is the quiet clue the mod description asks for.
- **Item facts are written as vanilla components.** Max stack size, max damage and food are already components in vanilla, so the mod sets them on the stack when it gets its version. No lookup is needed when the item is used.
- **Items get a version where they come from.** Loot rolled in a layer (block drops, chests, mob drops, fishing) gets that layer's ordinary version. An item brought from elsewhere keeps its own. Items in copied chests get the version of the copying layer added to their own.
- **Blocks** in a layer are that layer's ordinary version unless noted otherwise. The first slice applies block genes through mixins that ask for the DNA of the layer the block is in. Brought-in blocks with their own version need a per-chunk note, like the placed-blocks record, and come in the next slice.
- **Entities** follow in step 6, when they get behaviour.

## Alternatives considered

- **Store mutated DNA instead of versions.** Saves the work of recomputing, but a world would grow with every thing in every layer, and a change to the engine could never fix existing worlds.
- **Fill gaps with random values inside the limits.** Simpler, but deep layers would turn into noise quickly. Borrowing from other things keeps values that make sense in Minecraft, such as a stack size of 16 or 64.
- **Apply item facts through mixins.** It would work, but vanilla already reads these facts from components, so setting the components is less code and saves correctly on its own.

## Consequences

- An item's version is saved with it, so items stay correct when moved between layers, worlds or loaders.
- Changing the engine changes what existing versions look like. That is fine before 1.0, but later the engine needs its own version number in the seed.
- Block lookups such as hardness and friction get one extra cache lookup in layers. They have to stay fast, see the performance targets.
- Brought-in blocks keep vanilla's or their home layer's facts through a per-chunk note, saved in its own file for all dimensions. See [DNA](../features/dna.md#placed-blocks).
