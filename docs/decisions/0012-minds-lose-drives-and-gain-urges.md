# 0012 — Minds lose drives and gain urges

**Status: accepted for the minds slice (issue #40).**

## Context

The mod description wants layers to change what a creature wants and how it finds its way. Minecraft has no data for either. Most mobs have a list of goals written in code, some have a brain with activities, and all of them plan paths with a cost for each kind of ground.

## Decision

- **Nine drives instead of single goals.** The game has over a hundred kinds of goals. Grouped into drives such as fear and company, a lost one is something a player can notice, and every creature has the same genes.
- **Lost drives are filled from a library of urges** that is shared by all creatures. That is how a cow can start to hunt.
- **Urges are goals for every mob, also for those with a brain.** Minecraft runs the goals of a mob with a brain too, its list is only empty. One implementation then works for both.
- **The path costs are answered differently instead of overwritten.** Mobs change their own costs while they live, for example a wolf that follows its owner through water.
- **The first slice is limited to what a mob does by itself.** What it does to others when it hits them needs the action library of blocks and comes later.

## Alternatives considered

- **Take the goals of another creature,** as with voices and drops. Most goals only work with the class they were written for, and would crash in another mob.
- **Remove lost goals from the list.** Goals that Minecraft adds later would come back.
- **Replace the brain.** Each brain is a web of memories and behaviours that depend on each other, and removing single ones can leave a mob stuck.
- **A gene for each goal.** It gives finer changes, but hardly any would be visible.

## Consequences

- With 18 more genes, a creature in layer 1 changes more often than before: about 1 in 4 kinds of mobs has a changed gene instead of 1 in 12. Not every change can be noticed, such as a zombie that lost its love.
- The numbers that creatures borrow from each other shift in existing worlds, because the choice of who to borrow from looks at all genes.
- New urges are one goal class and one line in `Urge`. Adding one changes which urge an existing layer gives, because the library is longer.
