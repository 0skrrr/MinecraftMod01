# DNA for trades

Every layer changes what villagers and wandering traders offer. Versions and the way a layer mutates are described in [DNA and versions](dna.md), and how a creature gets its version in [DNA for creatures](dna-creatures.md#versions). The reasons for this part are in [decision 0014](../decisions/0014-trades-follow-the-trader.md).

## Which trades count

**Trades belong to the trader, not to the place.** A layer 31 villager offers layer 31's trades in every dimension, and an Overworld villager in layer 31 offers vanilla ones. What you buy has the trader's version.

**Traders take payment from any layer.** An emerald is an emerald.

**A trader keeps what it has offered.** Minecraft rolls offers when a trader first needs them and each time it reaches a new level, and saves them. They also survive a bite by a zombie and the cure.

## Genes

Minecraft stores trades in two steps, and both have genes. A trade is one line in the trading screen. A trade set lists the trades that a profession picks from at one level.

| Thing | Gene | Limits | Filled by |
|---|---|---|---|
| Trade | What it wants | Anything that some trade wants | Borrowing |
| Trade | How much it wants | 0 to 64 | Borrowing |
| Trade | Second payment | Anything that some trade wants, or nothing | Library |
| Trade | How much of the second payment | 1 to 16 | Inventing |
| Trade | Goods | The goods of any other trade | Borrowing |
| Trade | Amount of goods | 1 to 64, and at most one stack | Borrowing |
| Trade | Uses before it has to restock | 1 to 16 | Borrowing |
| Trade | Experience for the trader | 1 to 30 | Borrowing |
| Trade | How strongly the price reacts to demand and reputation | 0 to 0.5 | Borrowing |
| Trade set | Which trades it holds | Those of any other trade set | Borrowing |
| Trade set | How many it offers | 1 to 5 | Inventing |

The ways of filling are described in [DNA for creatures](dna-creatures.md#genes). Each gene is removed with a 1% chance per layer. In a test world with 387 trades and 68 trade sets, this many were different from vanilla:

| Layer | Trades | Trade sets |
|---|---|---|
| 1 | 22 | 1 |
| 10 | 148 | 7 |
| 100 | 378 | 57 |
| 300 | 387 | 65 |

A few things follow from this:

- **Goods bring their enchantments, potions and dyes along,** because those only fit the item they were written for.
- **A price of 0 makes a trade vanish,** unless its goods set a price themselves, as enchanted books do.
- **Deep layers have fewer professions.** Trade sets copy each other, so in layer 300 of the test world only 14 different ones were left.
- **Treasure maps stay with their trade.** Finding the place on a map takes up to two seconds, in which the server stands still. If every profession could sell maps, that would happen all the time.
- **Which village a trade belongs to doesn't change,** such as the boats that fishermen only buy in some biomes.

## How it is built

| Part | Job |
|---|---|
| `JsonFacts` | One trade or trade set as data, read with Minecraft's own format |
| `JsonNumber`, `JsonChoice` | A gene for a number in that data, and one for a part that is swapped as a whole. [Recipes](dna-recipes.md) use `JsonChoice` too |
| `TradeGenes`, `StockGenes` | The genes of trades and of trade sets, and writing changed values back |
| `TradeVersions` | The entry point. Each `Level` holds one in its `LevelDna`, read when a mutated trader first needs offers |
| `TradeBehaviours` | Called by the mixin for the trade set and for the version of the goods |
| `AbstractVillagerMixin` | All offers of villagers and wandering traders are rolled in one method, so this one place covers them |

Clients get the offers from the server and need no versions.

**Mutated trade sets never allow the same trade twice.** With that setting, Minecraft rolls until it has enough offers. If no trade can give one, it would roll forever. Vanilla doesn't use the setting, but data packs can.

Reading all trades takes about 100 ms, once per dimension with a mutated trader. A version's trades take 20 to 60 ms in layer 300 and half a second in layer 10,000, once. Vanilla traders only cost a check of their version.

## Known limits

- Traders that made their offers before this feature keep them.
- What piglins give for gold, and the gifts of villagers and cats, don't change yet. They have the version of the creature.
- A trader can want more of an item than fits in one stack of a layer's version. Items of another version can still pay.
- A trade can want and give the same item.
- Trades that other mods add in code instead of data don't change, but their goods get the version if they are added in the same place.
