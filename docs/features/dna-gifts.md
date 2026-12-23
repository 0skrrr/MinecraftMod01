# DNA for bartering and gifts

Every layer changes what its creatures give away: what piglins throw back for gold, what villagers throw to a hero of the village, and what a cat brings when its owner wakes up. Versions and the way a layer mutates are described in [DNA and versions](dna.md), and how a creature gets its version in [DNA for creatures](dna-creatures.md#versions). The reasons for this part are in [decision 0016](../decisions/0016-gifts-change-one-by-one.md).

## Which gifts count

Minecraft keeps a list for everything a creature hands out by itself, and all of these lists take part:

- Piglins, for a gold ingot
- Villagers to a hero of the village, one list per profession, plus those for children and for villagers without a job
- Cats in the morning
- Chickens laying eggs, armadillos and growing turtles losing scutes, sniffers digging, and pandas sneezing

**Gifts belong to the giver, not to the place.** A layer 31 piglin barters by layer 31's list in every dimension, and an Overworld piglin in layer 31 by the vanilla one. What it gives has its version.

**Piglins take gold from any layer,** as [traders](dna-trades.md#which-trades-count) do with emeralds.

## Genes

| Thing | Gene | Limits | Filled by |
|---|---|---|---|
| Gift | What it is | Any other gift | Borrowing |
| Gift | Smallest amount | 0 to 64 | Borrowing |
| Gift | Largest amount | 1 to 64, and at most one stack | Borrowing |
| Gift | How likely it is compared to the others in its list | 1 to 40 | Borrowing |
| List | How many gifts you get at once | 1 to 3 | Inventing |

The ways of filling are described in [DNA for creatures](dna-creatures.md#genes). Each gene is removed with a 1% chance per layer. In a test world, this many of the 94 gifts and 22 lists were different from vanilla. A list counts if anything in it changed:

| Layer | Gifts | Lists |
|---|---|---|
| 1 | 3 | 2 |
| 10 | 17 | 7 |
| 100 | 75 | 21 |
| 300 | 88 | 22 |

A few things follow from this:

- **Gifts bring their enchantments and potions along,** because those only fit the item they were written for.
- **A gift with an amount of 0 is nothing.** The gold is gone all the same. Vanilla fletchers already have such gifts.
- **A list never gets longer or shorter.** A piglin always chooses between 19 things, a mason always has one.
- **Conditions stay in their place.** Each kind of chicken still has its own egg, whatever that egg has become.
- **Treasure maps stay with their gift,** for the same reason as with [trades](dna-trades.md#genes). Vanilla has none, but data packs can.
- **Pandas still rarely sneeze anything out.** The chance of nothing isn't an item, so it doesn't change.

## How it is built

| Part | Job |
|---|---|
| `Gift` | One gift read from the game's data, and writing changed values back |
| `GiftList` | One list, and finding the gifts in it, also inside groups |
| `GiftGenes` | The genes of a gift |
| `GiftVersions` | The entry point. Each `Level` holds one in its `LevelDna`, read when a mutated creature first gives something |
| `GiftBehaviours` | Called by the mixin. Finds the giver and its version |
| `LootTableMixin` | Swaps the content of a list at the moment it is rolled |

**The mixin sits where every loot table is rolled,** and only acts on tables of the types `gift` and `barter`. Because the table itself stays, the extra rules that other mods attach to it still apply, and gifts from data packs take part. For all other loot, it only compares the type.

**`/reload` is followed.** It replaces all loot tables, and the gifts are then read again. Trades can't be reloaded, so they don't need this.

**Two sets of registries are needed.** The tables come from the server's reloadable registries, but they can only be written as data with the server's normal ones. With the reloadable ones, enchantments count as foreign and the piglins' list can't be read.

Clients need nothing, because everything is decided on the server.

Reading all gifts takes 30 to 130 ms, once per dimension with a mutated giver. A version's gifts take 5 to 40 ms down to layer 300 and half a second in layer 10,000, once. A single barter takes a few microseconds, as in vanilla.

## Known limits

- Amounts the engine can't read, such as those with a bell curve in data packs, stay with their gift and don't change by themselves.
- How often creatures give something doesn't change, and neither does what piglins want.
- What shearing and brushing give doesn't change yet.
- In very deep layers, gifts have copied each other so often that some lists hold only one thing. In layer 10,000 of the test world, piglins gave nothing but poppies.
