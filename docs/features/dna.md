# DNA and versions

Every layer changes a few facts about the blocks and items in it. This page covers numbers and versions. Pictures are described in [DNA for textures](dna-textures.md), what blocks do in [DNA for behaviour](dna-behaviour.md), how fire burns and fluids flow in [DNA for fire and fluids](dna-fire-and-fluids.md), the bodies of mobs in [DNA for creatures](dna-creatures.md), what mobs want in [DNA for minds](dna-minds.md), what they do when used in [DNA for using creatures](dna-use.md), what traders offer in [DNA for trades](dna-trades.md), what creatures give away in [DNA for bartering and gifts](dna-gifts.md), how they look in [DNA for how creatures look](dna-looks.md), what everything sounds like in [DNA for sounds](dna-sounds.md), how lamps shine in [DNA for lamps](dna-lamps.md), and the rules of the place itself in [DNA for world rules](dna-world-rules.md). The reasons are in [decision 0006](../decisions/0006-dna-for-facts-and-versions.md) and, for the way gaps are filled, in [decision 0018](../decisions/0018-gaps-are-filled-by-guessing-the-original.md).

## Genes

| Thing | Gene | Limits |
|---|---|---|
| Block | Hardness | 0 to 50 |
| Block | Explosion resistance | 0 to 1200 |
| Block | Friction | 0.1 to 0.99 |
| Block | Speed factor, jump factor | 0.1 to 2 |
| Block | Light emission | 0 to 15 |
| Item | Max stack size | 1 to 99 |
| Item | Max damage | 1 to 4096 |
| Item | Food nutrition, food saturation | 0 to 20 |

**A thing whose vanilla value is outside the limits doesn't have that gene.** That keeps bedrock and barriers unbreakable, and nothing can turn unbreakable by being mistaken for them.

Three more rules keep the game working:

- Items with durability have no stack size gene, because Minecraft doesn't allow both.
- Bundles have no stack size gene, because a stack of bundles would duplicate whatever is put into it.
- Friction stays below 1, because anything above it would speed things up forever.

Light emission is one number per block, the light of its brightest state. Dimmer states are scaled with it, so a redstone lamp that is off stays dark. A block that never glowed glows in all its states once it gets light.

## How a layer mutates

For each thing, layer N does this to what layer N−1 left:

1. **Prune.** Each gene is removed with a 1% chance.
2. **Forget.** Each [clue](#clues) about the thing is forgotten with a 1% chance, and never comes back.
3. **Fill.** Each gap is filled by [guessing](#guessing) what was there. The more clues are forgotten, the more often the layer [imagines](#imagining) something instead.

The engine never looks up the original value. It only knows what is left of the thing, and what is left of all the others.

Every draw is a hash of the hashed world seed, the layer, the thing's id and the gene's name, so nothing depends on the order things are registered or looked up in.

- **The seed is the hashed one** that Minecraft makes for biome blending, so the real seed stays secret. The server sends it once, in `WorldSeedPayload`, before a player enters the world. After that, clients compute the same blocks for themselves. Up to Minecraft 26.3 the game sent this number too, but 26.4 stopped, so the mod does it on every version.
- **Looking at 40 things instead of all** keeps deep layers cheap. Layer 300 takes 40 to 145 ms per kind of thing and layer 10,000 up to a second, once.
- **Mutation stops below layer 10,000.** Layers there still have their own versions, but the numbers stay those of layer 10,000. Otherwise a command with layer 2,000,000,000 would freeze the server.

### Clues

Clues say what kind of thing something is. Birch planks have the words `birch` and `planks` of their id, and the traits "breaks with the sound of wood" and "is a plain block".

| Thing | Traits besides the words of its id |
|---|---|
| Block | Its class in the game's code, the sound it breaks with |
| Item | Its class in the game's code |
| Creature | Its category, such as monster or animal |
| Place | The sky, skylight, ceiling and time of its dimension |
| Recipe | Its station |
| Trade, gift, fire, fluid | None |

A thing has at most 64 clues. That is far more than any vanilla thing has.

### Guessing

The engine compares the thing with up to 40 others that still have the lost gene: the 24 whose clues are most like its own, and 16 random ones. It takes the value of the most similar one. 40% of the similarity are the clues both have in common, and 60% are the genes that are left.

So birch planks that lost their hardness ask oak planks, and usually get the right answer. How often a gap in layer 1 is filled with exactly what was there, in a test world:

| What was lost | Right |
|---|---|
| Hardness, explosion resistance | 90% |
| Light | 95% |
| Stack size | 98% |
| [What a block does](dna-behaviour.md) | 97% |
| Bodies and minds of [creatures](dna-creatures.md) | 80% |
| [Trades](dna-trades.md) | 77% |

Mistakes make sense too: a cherry door is mistaken for a cherry sign, and an oak fence for another fence.

**Mistakes add up.** Layer 100 guesses from what layer 99 believed, so a wrong idea spreads to everything similar. This is how much is still as in vanilla:

| Layer | Numbers of blocks | What blocks do | Creatures | Trades |
|---|---|---|---|---|
| 30 | 97% | 85% | 90% | 92% |
| 100 | 88% | 54% | 63% | 72% |
| 300 | 71% | 11% | 18% | 39% |

Numbers of blocks stay high because many blocks share the same ones.

**The game's own code counts as an answer.** Most behaviour isn't in the [library](dna-behaviour.md#the-library) and is only known as "as usual". Putting that back would be cheating, so the engine compares what it means instead, such as "runs the code of doors". A door that lost it gets it back only if the most similar thing also runs the code of doors.

Pictures are guessed too, in [their own way](dna-textures.md#guessing-a-hole).

### Imagining

A layer imagines when it doesn't recognise the thing any more, or when nothing it looks at has a value to offer. The chance to recognise it is the share of clues that are left: about 90% in layer 10, 37% in layer 100 and 5% in layer 300.

| Gene | What is imagined |
|---|---|
| Most numbers | The value of a random other thing |
| Numbers that are the same for nearly all things | A random value within the limits |
| Actions, voices, loot tables and other pieces from a library | Nothing at all in half of the cases, otherwise a random piece |

## Versions

An item's version is stored in the `backrooms:version` component as text, such as `1-31,33`. An item without it is vanilla. A history holds at most 64 runs; after that a copy keeps the version it had. Mixing versions makes a [hybrid](hybrids.md), whose version starts with its parents.

| Where an item comes from | Version |
|---|---|
| Loot rolled in layer 3: block drops, chests, fishing | `1-3` |
| Dropped, given or sold by a creature | [The creature's](dna-creatures.md#versions) |
| Carried in from somewhere else | Unchanged |
| Crafted, smelted or cut from `1-3` ingredients | `1-3`, see [DNA for recipes](dna-recipes.md) |
| Crafted from different versions | A [hybrid](hybrids.md) of them |
| A chest in the Overworld, copied by layer 3 | `1-3` |
| A `1-31` item in a layer 32 chest, copied by layer 33 | `1-31,33` |

Copies go through every layer between the source and the copy, even if nobody visited the layers in between. Items inside copied shulker boxes and bundles are changed too, and stacks are cut to the new maximum.

The new numbers are written as vanilla components. A number that no longer matches the item's old version was set by something else, such as a data pack, and is left alone. Wear is kept in proportion when durability changes.

## Placed blocks

A placed block keeps the version of the item it was placed from, in every dimension. An item without a version places a vanilla block, also inside a layer. All six block genes follow the block's own version, and breaking it gives back an item of that version.

| What happens to the block | What happens to its version |
|---|---|
| Pushed or pulled by a piston | Moves along |
| Sand, gravel or an anvil falls | Travels with it, also through a save or into another layer, and onto the item if it breaks |
| Changes into another block, such as dirt into grass | Kept |
| Becomes air | Forgotten |
| Is replaced by a fluid or fire | Forgotten. The [fluid or fire](dna-fire-and-fluids.md#versions) has its own version |
| Another block is placed into it, such as a second slab | The last placed one wins, because a block has one version |
| Copied by a deeper layer | Mutated further: a `1-31` block in layer 32 is `1-31,33` in layer 33, and a vanilla block in layer 5 is `6` in layer 6 |

### Notes

Only exceptions are stored. A block without a note is the ordinary version of the place it stands in, which is vanilla outside the layers.

The notes of all dimensions are in one saved file, `block_versions`. Per chunk it lists each version with the packed positions of its blocks, about 4 bytes per block. An Overworld block in a layer is noted as `vanilla`. The file is separate from [`placed_blocks`](player-builds.md) because notes also exist in the Nether and the End and for blocks a dispenser places, and because the format of `placed_blocks` then stays as it is. Like that file, it is rewritten as a whole at a save after a change, and it has to be readable while a layer is unloaded.

### Clients

Clients predict digging, movement and light, so they need the notes too. A chunk's notes are sent just before the chunk. Changes are collected during a tick and sent just before the tick's block changes. A client also notes blocks it places or removes itself, without waiting for the server.

### Light and drops

The light engine runs on another thread, so notes are kept in concurrent maps. Every change of a note makes the engine check that spot again. That way the order of block change and note change doesn't matter.

A player's broken block is removed before its drops are rolled. The version of a removed block therefore stays known until the changes of that tick are sent.

While drops are rolled, a vanilla block's item briefly carries an empty version, so that it isn't mistaken for loot of the layer. It is taken off before the item appears.

## How it is built

| Part | Job |
|---|---|
| `Gene`, `BlockGenes`, `ItemGenes` | What can mutate, the limits, and how to read the vanilla value |
| `Species` | All blocks or all items with their vanilla genes, sorted by id |
| `Clues`, `Relatives` | What each thing is recognised by, and which things have most of it in common |
| `Guesser` | Fills one gap, by guessing or by imagining |
| `MutationEngine` | Prunes, forgets and fills, and remembers the last 32 versions |
| `Version` | The list of layers that mutated a thing, and the mix it started from if it is a [hybrid](hybrids.md) |
| `LevelDna` | The entry point. Each `Level` holds one, computed when first needed |
| `LayerBlocks` | The changed facts of one version's blocks |
| `LayerElements` | The changed fire and fluids of one version |
| `LayerItems` | Gives items their version and numbers |
| `LayerCreatures`, `EntityVersions` | The changed creatures of one version, and the version of every entity |
| `WorldRules` | The changed rules of a layer itself |
| `CopiedData` | Finds the items and creatures in the saved data of a copied block or mob |
| `BlockNotes`, `WorldNotes` | The noted versions of one dimension, and the saved file with all of them |
| `NoteTracker` | Notes, moves and forgets versions when blocks change |
| `NoteChanges`, `NoteSync`, `ClientNotes` | Bring the notes to clients |
| `CopiedNotes` | Notes the versions of blocks copied into a layer |

`LevelDna.of` works on anything that knows its level: a `Level`, a chunk, or the client's `RenderSectionRegion`. Everything else counts as vanilla. A lookup first checks for a note at the position. Where a dimension has no notes, that is a check for an empty map.

### Differences between the loaders

NeoForge asks a block state for its friction and light together with the position, so one mixin on `IBlockStateExtension` covers both. Vanilla has no such place, so Fabric has a mixin at each spot that reads them. Those live in each loader's own module and mixin config. Everything else is shared.

`BlockLightEngineMixin` targets a lambda by its compiled name, `lambda$propagateLightSources$0`. Check it when updating Minecraft. The game refuses to start if it no longer matches.

## Known limits

- The head of an extended piston and blocks carried by endermen have no note and follow the layer they are in.
- Blocks placed before this feature have no note and also follow the layer they are in.
- An unusual version has to run through all its layers the first time it is seen. That is fast in normal play but takes most of a second at layer 10,000.
- Gear that mobs spawn with, and items from creative mode or commands, have no version.
- Chunks and copied chests from before this feature keep their saved light and items.
- The engine only knows English ids and the traits above. Things whose names have nothing in common, such as cobblestone and granite, are only compared by what is left of them.
- The 1% can't be changed yet, because the mod has no settings. The server will have to send it to clients when it can.
