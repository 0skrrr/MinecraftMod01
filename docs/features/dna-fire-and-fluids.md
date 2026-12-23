# DNA for fire and fluids

Every layer changes how a fire burns and how water and lava flow. Versions and the way a layer mutates are described in [DNA and versions](dna.md), and the library of actions in [DNA for behaviour](dna-behaviour.md). The reasons are in [decision 0010](../decisions/0010-fire-and-fluids-follow-what-spreads-them.md).

Vanilla fire, soul fire, water and lava change. Fluids from other mods don't.

## Genes

| Thing | Gene | Vanilla | Limits |
|---|---|---|---|
| Fire | Time between two attempts to spread | 30 ticks | 10 to 90 ticks, plus the usual 0 to 9 |
| Fire | How fast it spreads | 1 | A quarter to 4 times |
| Fire | How fast it burns blocks away | 1 | A quarter to 4 times |
| Fire | What it burns | Everything flammable | Nothing, or only one of: wool, leaves, logs, crops, glass, terracotta, ice, stone bricks, concrete powder, walls, copper |
| Fire | What it leaves behind | Nothing | Nothing, or a block from the list below |
| Fire, soul fire | Whether it is waterproof | No | Yes or no |
| Fire, soul fire | What it does to you | Burns | The actions for "touch" |
| Water, lava | Time between two steps | 5, 30 ticks | 2 to 60 ticks |
| Water, lava | Height lost per block | 1, 2 | 1 to 4, which reaches 7, 3, 2 or 1 blocks |
| Water, lava | How far it looks for a hole to flow into | 4, 2 blocks | 1 to 4 blocks |
| Water, lava | Whether two sources make a third | Yes, no | Yes or no |
| Water, lava | What it does to you | Puts out fire, burns | The actions for "touch", without crumble and echo |
| Lava | What a source becomes next to water | Obsidian | Nothing, or a block from the list below |
| Lava | What flowing lava becomes next to water | Cobblestone | Nothing, or a block from the list below |
| Lava | What water below falling lava becomes | Stone | Nothing, or a block from the list below |

**Blocks they can leave behind:** sand, gravel, clay, mud, snow, moss, tuff, calcite, dripstone, smooth basalt and prismarine. None of them are valuable, none of them burn, and all of them stop a fluid.

Each gene is removed with a 1% chance per layer. The gap is [guessed](dna.md#guessing), but there is little to compare with: fire only has soul fire, and water only has lava. So water that lost its speed is mistaken for lava and turns slow. Later layers [imagine](dna.md#imagining) more and more, so water and lava don't become copies of each other. In layer 100 they have about half of their genes in common, and in layer 300 a little less. What fire burns and leaves behind has nothing to compare with at all and is always imagined.

A few things follow from this:

- **A waterproof fire** keeps burning in the rain, and fluids flow around it. A bucket emptied onto it still replaces it.
- **Lava without a reaction** stays next to water, and neither flows into the other sideways. Without the third reaction, lava stops above the water.
- **Fire with "nothing" as fuel** goes out like fire on bare stone, but burns forever on netherrack.
- **What a fluid does to you** depends on the fluid at your feet, so standing in eight blocks of water at once doesn't count eight times.
- **Vanilla numbers follow the game.** Lava that never mutated is still fast in the Nether, and still follows the game rules for making sources.

## Limits that keep it safe

- Water and lava never reach further than vanilla water, and never search further for holes than vanilla water.
- Fire spreads at most 4 times as easily and 3 times as often. The game rule for how close a player has to be still applies.
- A fire never leaves something behind that it could burn, also when a data pack or another mod makes that block flammable. Otherwise it could go on forever.

## Versions

Fire and fluids have notes like [placed blocks](dna.md#placed-blocks), so layer 31 fire keeps spreading as layer 31 fire in layer 32.

| Where it comes from | Version |
|---|---|
| A bucket, flint and steel or fire charge, also from a dispenser | The item's |
| Spread or flowed from somewhere | The version it spread from |
| Fire lit by lava | The lava's |
| Lightning, explosions, fireballs | The ordinary version of the place |
| Ice that melts, water that freezes | Kept |
| Lava that becomes a block | Kept by the block |
| What a fire leaves behind | The fire's |
| A bucket filled by a player | The fluid's |
| Water inside a waterlogged block | Always the ordinary version of the place, because the note belongs to the block |

Where two versions meet, each block of fluid keeps the version that reached it first.

A vanilla lighter or bucket makes vanilla fire and water in a layer too.

## How it is built

| Part | Job |
|---|---|
| `Fuel`, `BehaviourLibrary` | What fires can burn and what can be left behind |
| `FireGenes`, `FluidGenes` | The genes and their limits |
| `FireRules`, `FluidRules` | What one fire or fluid does in one version |
| `LayerElements` | All of these rules for one version. "Element" means fire or fluid in the code |
| `ActiveElements` | The version that is spreading right now on this thread |
| `ElementSpreading` | Runs a piece of the game's code as the version at a position, or as the version of an item |
| `FireBehaviours`, `FluidBehaviours` | Called by the mixins. They answer with the rules of the active version |
| `NoteTracker` | Gives new fire and fluids the active version |
| `FluidInteractionRegistryMixin` | Lava meeting water on NeoForge, which replaced the vanilla method |

The game asks most questions without a position, such as "how much height does lava lose?" or "can this block burn?". That is why a mixin around every tick first makes the version at that position active. New fire and fluids placed during that tick get the same version.

Clients don't decide when a note ends, except when a block becomes air. The server sends a note just before the block itself, so on a client the note belongs to the block that is about to arrive.

Finding the active version takes about 50 ns per tick of a fluid block, where the tick itself takes about 30,000 ns. The rules of layer 300 take about 0.3 ms to compute, once.

## Known limits

- Fluids can't flow upwards or prefer a direction.
- A bucket filled by a dispenser or from a cauldron, and a bucket with a fish in it, is vanilla.
- Other mods' fluids keep their own behaviour, but they do carry a version.
- Mobs avoid fire and lava as usual, even when it is harmless.
