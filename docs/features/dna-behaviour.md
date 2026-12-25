# DNA for behaviour

Every layer changes what a few blocks do. Versions and the way a layer mutates are described in [DNA and versions](dna.md). The reasons for this part are in [decision 0009](../decisions/0009-behaviour-from-a-shared-library.md).

This page covers blocks. [Fire and fluids](dna-fire-and-fluids.md), [creatures](dna-creatures.md), [contact with creatures](dna-contact.md) and [using creatures](dna-use.md) have pages of their own, and so do [world rules](dna-world-rules.md).

## Triggers

What a block does is a trigger, an action from the library, and a setting for that action.

| Trigger | When it happens |
|---|---|
| Step | Every tick while something stands on the block. Sneaking avoids it, as with magma |
| Land | Something falls onto the block |
| Touch | Every tick while something is inside the block's space, such as in a flower, on a carpet or on a slab |
| Use | A player right-clicks the block. Sneaking with an item in hand skips it, as with a crafting table |

## The library

| Action | Setting | Step, touch | Land | Use |
|---|---|---|---|---|
| Hurt | 0.5 to 3 damage | Yes | Yes | Yes |
| Set on fire | 1 to 6 seconds | Yes | Yes | Yes |
| Freeze, like powder snow | 60 to 200 ticks | Yes | Yes | Yes |
| Poison, wither, regeneration, levitation, slow falling, blindness, darkness, invisibility, hunger, glowing | 2 to 12 seconds | Yes | Yes | Yes |
| Teleport, like a chorus fruit | 2 to 12 blocks | Yes | Yes | Yes |
| Crumble: the block breaks and drops | 10 to 100% chance | Yes | Yes | Yes |
| Echo: the block's footstep sound, from behind you | 3 to 12 blocks away | Yes | Yes | Yes |
| Launch upwards | Speed 0.35 to 0.9 | Yes | | Yes |
| Slow down | To 20 to 90% speed each tick | Yes | | |
| Speed up | By 10 to 60% each tick | Yes | | |
| Bounce | 30 to 100% of the falling speed | | Yes | |
| Scale fall damage | 0 to 2.5 times | | Yes | |
| Open a crafting table, stonecutter, loom, cartography table, grindstone, smithing table, anvil or ender chest | | | | Yes |

Rules that keep it safe:

- **Once per second.** While something stands on or in a block, only launching, slowing down and speeding up run every tick. Everything else runs once every 20 ticks per creature.
- **Speeding up stops** at 0.8 blocks per tick.
- **Only players make blocks crumble,** and only where they may build. Unbreakable blocks never crumble.
- **Only living things are affected,** so dropped items aren't destroyed.
- **An effect that is still active isn't renewed.** Renewing it every second could keep poison from ever hurting.
- **No night vision,** because Minecraft makes the screen flicker during its last 10 seconds.
- **Falls shorter than 1 block** only bounce or change fall damage.

## Genes

Each block has two genes per trigger: the action, and a strength from 0 to 1 that picks a point between the action's limits.

1. **Prune.** Each gene is removed with a 1% chance per layer.
2. **Fill.** A removed gene is [guessed](dna.md#guessing) from the most similar blocks. Stairs that lost what happens when you step on them ask other stairs, and those say: nothing special. A layer that no longer recognises the block [imagines](dna.md#imagining) an action: nothing at all in half of the cases, otherwise a random one.

So behaviour starts to go wrong slowly. Almost no block changes in layer 1, about 4% per trigger in layer 30, 30% in layer 100 and more than 75% in layer 300.

- **Vanilla blocks start with what they really do** where the library has it: magma, slime, beds, hay, honey, cactus, cobwebs, wither roses, and the blocks whose menus are in the library. A changed strength makes magma hurt more.
- **Everything else starts with "as usual",** which runs the game's own code. It can be lost or replaced but not tuned. A chest can stop opening, or open a crafting table instead.
- **Blocks with the same code are guessed right.** A birch door that is mistaken for an oak door still works as a door. A chest that is mistaken for a barrel gets nothing from it, because it can't run the barrel's code, so the next most similar block is asked.
- **A gene that never mutated runs the game's own code,** so unchanged blocks behave exactly like vanilla.
- **Sleeping strengths:** a block without an action still has a strength, spread evenly between blocks. It has no effect until the block gets an action.
- **Losing "land" leaves normal fall damage.** Only a scaled fall or a bounce changes it.
- **Never changed:** unbreakable blocks such as portals and command blocks.

A block follows its own version, so a layer 300 block in the Overworld still behaves like in layer 300.

## How it is built

| Part | Job |
|---|---|
| `features/behaviours` | The library. It knows nothing about DNA, so fire, fluids and creatures use it too |
| `Action`, `Trigger`, `Behaviour` | One action with its limits, when it runs, and an action with its strength |
| `Cause`, `Encounter` | What an action comes from, a block or a creature, and whom it affects |
| `BehaviourLibrary` | The actions each trigger can get |
| `VanillaBehaviours` | What vanilla blocks do, in terms of the library |
| `BorrowedMenus` | Menus that work at any block. The vanilla ones close unless they stand at their own block |
| `OwnCode` | Finds out which class of the game holds the code a block runs, to tell whether two blocks do the same |
| `ActionGenes` | The pair of genes for an action and its strength, for blocks, fire, fluids and creatures |
| `BehaviourGenes` | These genes for every trigger of a block |
| `LayerBehaviours` | The changed behaviours of one version's blocks |
| `BlockBehaviours` | Called by the mixins. It runs a changed behaviour, or says that the game should run its own |
| `EntityBehaviourMixin`, `EntityBounceMixin`, `BlockStateBehaviourMixin` | The places where the game steps, lands, bounces, touches and uses |

Behaviours have their own `Species` and engine, separate from the numbers. Adding actions therefore never changes a block's hardness.

A player's own computer decides how they move, so launching, slowing, speeding up and bouncing run on both sides. Both compute the same DNA, so no packet is needed. Everything else runs only on the server.

Minecraft 26.3 calculates bounces off floors and walls together. The mod only replaces the upward part there, so a thing still bounces off a wall like in vanilla.

A lookup takes about 20 to 60 ns. The behaviours of layer 300 took up to 190 ms to compute, once, the first time they were needed.

To add an action, add it to `Action` and to the lists in `BehaviourLibrary`. This changes which actions existing layers get.

## Known limits

- Behaviour that isn't mapped can only be lost or replaced. Growing, burning, redstone and what mobs do with a block don't change yet.
- "Touch" never happens on full blocks, because nothing can be inside them.
- Spectators see the vanilla menu of a block.
- Pressure plates, tripwires and hoppers that lose "touch" no longer notice things on them.
