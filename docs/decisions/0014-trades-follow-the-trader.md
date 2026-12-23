# 0014 — Trades follow the trader

**Status: accepted for the trades slice (issue #44).**

## Context

The [mod description](../mod-description.md#the-mutation-engine) lists trades among the things that mutate. Since Minecraft 26.1, trades are data like recipes: each trade is one file, and a trade set says which trades a profession picks from at each level. A trader rolls its offers once, when it first needs them, and saves them.

## Decision

- **The version of the trader picks the trades.** A layer 31 villager sells layer 31's trades in every dimension, as [creatures carry their version](0011-creatures-carry-their-version.md).
- **Trades get genes in the same engine as recipes,** and are read and written in Minecraft's own format, so data packs take part. Trade sets have genes too, so a whole profession can change what it deals in.
- **What a trader wants as a second payment comes from a library.** Few trades have one, so borrowing it would almost never add one.
- **Goods are one gene,** together with their enchantments, potions or map. Those only fit the item they were written for.
- **Traders accept payment from any layer.** They look at the item, not at its version, as the game already does.
- **Only new offers change.** What a trader has already offered stays, because the game saves it and players rely on it.

## Alternatives considered

- **Only accept payment of the trader's version,** as crafting does with its ingredients. A layer 5 villager could then only be paid with layer 5 emeralds, and those are so rare that nobody would ever trade there.
- **Mutate each trader by itself.** Two farmers of one layer would follow different rules, and nothing could be learned about a layer.
- **Change offers after they were rolled.** It would reach existing traders, but enchantments and prices are already mixed into one item by then.
- **Let a trade set lose all its trades.** A villager without trades at one level can never reach the next, so by layer 300 almost no profession would trade at all.

## Consequences

- Nothing new is saved. Changes to the engine reach a trader only when it gets new offers.
- Some layers sell good things for almost nothing, or give more emeralds than they take. Finding such a trader is a reward for exploring, and the number of uses limits it.
- Emeralds of any layer are worth the same.
