# Inventions

Layers don't only get things wrong. The deeper you go, the more they make up: blocks and items that never existed. Versions and the seed are described in [DNA and versions](dna.md). The reasons are in [decision 0022](../decisions/0022-inventions-grow-from-vanilla-ancestors.md).

## Slots

Minecraft can't register new blocks or items while a world runs, so the mod registers empty slots at startup. A layer puts its own inventions into them. The same slot is a cactus-coloured stair in one layer and something else in another, so a slot only means something together with its version.

| Slots | Kinds |
|---|---|
| 16 blocks | Two for each of 8 sounds: wood, stone, metal, glass, wool, grass, sand and gravel. One of the two is a full block, the other can have any shape |
| 16 items | All alike |

A slot without an invention is called "Nothing" and looks like dark oak planks. You only see one by using commands.

## How a layer invents something

1. **An idea.** In each layer, every empty slot has a 1% chance to get one. In layer 10 about 10% of the slots are filled, in layer 100 about 63% and in layer 300 about 95%.
2. **Deeper layers keep it.** Each trait of an idea has a 1% chance per layer to be thought up again, so an invention slowly turns into something else.

Every draw comes from the hashed world seed, the layer and the name of the slot. Server and clients work it out for themselves, and nothing is saved except the version.

## What an invention is made of

Everything is taken from things the game already has, as the invention's own version knows them. If iron blocks are weak in layer 40, an invention made of iron is weak too.

| Trait | Blocks | Items |
|---|---|---|
| Shape | The model and outline of one block | The model and stack size of one item |
| Colours | A solid block | A solid block |
| Name | Colours, then shape: "Cactus Bucket" | The same |
| Numbers and sounds | A material: a block with the slot's sound | A donor, together with its talent |
| Talent | | Eaten, wielded or worn like the donor, or nothing |
| [Behaviour](dna-behaviour.md) | On stepping, landing, touching and using. Each is nothing in half of the cases | On using and hitting. Each is nothing in half of the cases |

- **Shape and use don't have to match.** A bucket can be eaten, and a map can be a sword. That is the point.
- An item without a talent runs its behaviour on right-click, at most once every 3 seconds. Food runs it when it is eaten, and tools run it too, which wears them down by 1.
- Blocks turn towards the player when placed. They always drop themselves, however they are broken.
- Shapes that are two blocks high, beds, fluids and things drawn as entities, such as chests and shields, are never a shape. Neither are spawn eggs and the debug stick.

## Where you find them

| Where | What |
|---|---|
| Hallways | About 1 in 16 corridors and rooms has something in a corner. Two times out of three it is an invented block, otherwise a chest with 1 to 3 pieces of an invented item. Nothing is there if the layer has no invention of that kind |
| Crafting | The shape and the colours together, anywhere in the grid: a bucket and a cactus of layer 30 make layer 30's Cactus Bucket. A recipe the layer already has wins. Ingredients of different layers make a [hybrid](hybrids.md) |

Like all recipes, it belongs to the ingredients and not to the place. Ingredients that [store items](dna-recipes.md) are safe here too.

Layers generated before this change have none in their hallways.

## Commands

`/backrooms inventions [layer]` lists what a layer has invented. Click a name to get the command that gives it to you. Game masters only.

## How it looks

The pixels of the shape are sorted from dark to light, and so are the pixels of the colours block. The darkest pixels of the shape get the darkest colours, and so on. Then half of the shape's own contrast is added back, because a shape in the colours of concrete would otherwise be a single flat colour. Colours that depend on the biome, such as those of leaves, are dropped.

After that the picture is [mutated](dna-textures.md) like any other of that version. The new pictures share the empty space of the atlases with the other painted sprites.

## How it is built

| Part | Job |
|---|---|
| `Imagination`, `Idea`, `Trait` | Which slots have an idea in a version, and the raw numbers of its traits |
| `InventionSlots` | Registers the slots |
| `Ancestors` | What inventions can grow from: all shapes, colours, materials and donors |
| `BlockInvention`, `ItemInvention`, `Talent` | What an idea means for a slot |
| `LayerInventions` | All inventions of one version. `LevelDna.inventionsOf` remembers them |
| `InventedBlock`, `InventedBlockItem`, `InventedItem` | The registered things. They ask their version what they are |
| `InventionRecipe` | Makes an invention from its shape and colours |
| `HallwayFinds` | Places blocks and chests in the hallways |
| `Palette`, `InventedLooks` | Recolours pictures, and draws a slot with its ancestor's model |

`LayerBlocks` and `LayerBehaviours` treat an invention like a block with changed numbers and behaviours, so everything that asks for hardness, light or what happens when you step on something works without knowing about inventions. The slots themselves are not part of any species: nothing mutates them, and nothing guesses from them.

An invented stack carries its name, model and talent as vanilla components. A stack made by a command or another mod only has its version, and gets the rest once it is in an inventory.

## Known limits

- A block has one state besides its direction, so an invented fence doesn't connect and an invented trapdoor doesn't open.
- Clients and server have to know the same blocks and items. Adding or removing a mod changes what layers invent, also in existing worlds.
- Worn inventions look like the donor's armour on the body, without the new colours.
- Creatures are not invented yet.
