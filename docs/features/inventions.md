# Inventions

Layers don't only get things wrong. The deeper you go, the more they make up: blocks, items and creatures that never existed. Versions and the seed are described in [DNA and versions](dna.md). The reasons are in [decision 0022](../decisions/0022-inventions-grow-from-vanilla-ancestors.md).

## Slots

Minecraft can't register new blocks, items or creatures while a world runs, so the mod registers empty slots at startup. A layer puts its own inventions into them. The same slot is a cactus-coloured stair in one layer and something else in another, so a slot only means something together with its version.

| Slots | Kinds |
|---|---|
| 16 blocks | Two for each of 8 sounds: wood, stone, metal, glass, wool, grass, sand and gravel. One of the two is a full block, the other can have any shape |
| 16 items | All alike |
| 8 creatures | All alike |

A slot without an invention is called "Nothing" and looks like dark oak planks. You only see one by using commands. An empty creature slot vanishes at once.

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

## Creatures

| Trait | Where it comes from |
|---|---|
| Body | The model and hitbox of one mob, at most 2 blocks wide and 3 blocks high. It is as [tiny or giant](dna-creatures.md#giants-and-dwarfs) as that mob is in this version |
| Colours | A solid block. The name is made the same way: "Green Concrete Horse" |
| Numbers | A donor: health, speed, strength, sight, steadiness and step height of any mob, as that version knows it. Health stays below 100, strength below 20 and speed below a brisk walk |
| Voice | The ambient, hurt and death sound of another mob, at half to double the pitch |
| Drops | The loot of another mob, as that version knows it |
| Wishes | Three [urges](dna-minds.md), at the priorities of fear, hunting and company. Otherwise it strolls around |
| [Contact](dna-contact.md) | What happens when it hits you, when you touch it and when you [use](dna-use.md) it. Each is nothing in half of the cases |

- **All creatures walk on the ground.** One with the body of a fish or a bat does too.
- They are kept when you leave, like pets, and never spawn by themselves.
- The limbs are [mutated](dna-looks.md) the same way as those of the mob whose body it has.

## Where you find them

| Where | What |
|---|---|
| Hallways | About 1 in 16 corridors and rooms has something in a corner. Two times out of three it is an invented block, otherwise a chest with 1 to 3 pieces of an invented item. About 1 in 320 has an invented creature. Nothing is there if the layer has no invention of that kind |
| Crafting | The shape and the colours together, anywhere in the grid: a bucket and a cactus of layer 30 make layer 30's Cactus Bucket. A recipe the layer already has wins. Ingredients of different layers make a [hybrid](hybrids.md) |

Like all recipes, it belongs to the ingredients and not to the place. Ingredients that [store items](dna-recipes.md) are safe here too.

Layers generated before this change have none in their hallways.

## Commands

`/backrooms inventions [layer]` lists what a layer has invented. Click a green name to get the command that gives it to you, or a yellow one to get the command that summons it. Game masters only.

## How it looks

The pixels of the shape are sorted from dark to light, and so are the pixels of the colours block. The darkest pixels of the shape get the darkest colours, and so on. Then half of the shape's own contrast is added back, because a shape in the colours of concrete would otherwise be a single flat colour. Colours that depend on the biome, such as those of leaves, are dropped.

After that the picture is [mutated](dna-textures.md) like any other of that version. The new pictures share the empty space of the atlases with the other painted sprites.

## How it is built

| Part | Job |
|---|---|
| `Imagination`, `Idea`, `Trait` | Which slots have an idea in a version, and the raw numbers of its traits |
| `InventionSlots` | Registers the slots |
| `Ancestors` | What inventions can grow from: all shapes, colours, materials and donors |
| `BlockInvention`, `ItemInvention`, `Talent`, `CreatureInvention` | What an idea means for a slot |
| `LayerInventions` | All inventions of one version. `LevelDna.inventionsOf` remembers them |
| `InventedBlock`, `InventedBlockItem`, `InventedItem`, `InventedCreature` | The registered things. They ask their version what they are |
| `InventionRecipe` | Makes an invention from its shape and colours |
| `InventedRules` | Turns a creature's traits into the same rules a mutated mob has |
| `HallwayFinds` | Places blocks, chests and creatures in the hallways |
| `Palette`, `InventedLooks` | Recolours pictures, and draws a slot with its ancestor's model |

**A creature is drawn as its body.** `InventedCreatureRenderer` keeps one mob of that kind per creature, which is never in the world. It copies the position, the rotation and the walk, and lets the game draw that mob in the new colours. So every mob's own model, layers and animations work, except those that only play for its own actions. All these creatures share this renderer, but Minecraft 26.4 refuses to register the same object twice. `EntityRendererRegistration` therefore wraps it in a new one for each creature.

`LayerBlocks` and `LayerBehaviours` treat an invention like a block with changed numbers and behaviours, so everything that asks for hardness, light or what happens when you step on something works without knowing about inventions. The slots themselves are not part of any species: nothing mutates them, and nothing guesses from them.

An invented stack carries its name, model and talent as vanilla components. A stack made by a command or another mod only has its version, and gets the rest once it is in an inventory.

## Known limits

- A block has one state besides its direction, so an invented fence doesn't connect and an invented trapdoor doesn't open.
- Clients and server have to know the same blocks and items. Adding or removing a mod changes what layers invent, also in existing worlds.
- Worn inventions look like the donor's armour on the body, without the new colours.
- An invented creature can't be bred, tamed, ridden or put in a bucket, whatever its body looks like.
- Animations that belong to an action of the mob, such as a frog's tongue, don't play.
- A creature shows its body's own colours for a moment when a player first sees its kind, like all [painted skins](dna-looks.md).
