# 0016 — Gifts change one by one

**Status: accepted for the slice about bartering and gifts (issue #48).**

## Context

Piglins, villagers, cats and a few animals hand out items without a fight or a trading screen. Minecraft describes this with loot tables of two types, `barter` and `gift`. There are 22 of them. The piglins' table has 19 gifts, and most of the others have one to four.

## Decision

- **The version of the giver decides,** as with [trades](0014-trades-follow-the-trader.md).
- **Every single gift has genes, and a list only has one** for how many gifts you get at once. Lists don't copy each other as a whole.
- **All tables of the two types take part,** also eggs, scutes, sniffers and pandas. They use the same types and the same code in the game, so leaving them out would need an extra rule.
- **Tables are changed at the moment they are rolled,** in one place, by swapping their content.

## Alternatives considered

- **Let whole lists copy each other,** as trade sets do. This was built and tried first. Because most lists are short, piglins gave only arrows in layer 100 and only golden axes in layer 300, and so did eight of the other lists. With single gifts, a layer 300 piglin still has a dozen different things to give.
- **Give creatures another creature's table,** as with [drops](0011-creatures-carry-their-version.md). It has the same problem, and nothing new would ever appear in a list.
- **Build a changed copy of the table** and roll that instead. NeoForge attaches its own rules to the original table by name, and a copy would lose them.
- **Hook bartering and each kind of gift by itself.** More places to maintain, and gifts from other mods would be missed.

## Consequences

- Nothing new is saved. Changes to the engine apply to the next gift.
- Some layers have animals that produce valuable things forever, slowly. Finding one is a reward for exploring.
- Other loot, such as chests and fishing, can get genes in the same place later.
