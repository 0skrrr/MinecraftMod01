# 0010 — Fire and fluids follow what spreads them

**Status: accepted for the fire and fluids slice (issue #36).**

## Context

Layer 31 fire has to keep spreading as layer 31 fire in layer 32. A placed block gets its version from an item, but fire and fluids place themselves, one block at a time. The game's code for them also asks many questions without saying where the fire or fluid is, so a mixin can't look up the version there.

## Decision

- **The version that spreads is active on the thread.** A mixin around each tick of fire, water and lava makes the version at that position active until the tick ends. Buckets, lighters and dispensers do the same with the version of the item.
- **New fire and fluids take the active version** in the one method that all block changes go through. No place that spreads something has to be found one by one.
- **The game's own code keeps running.** Genes only change its numbers and answers. Only touching and lava reactions can be replaced.
- **Numbers are invented instead of borrowed,** because there is almost nothing to borrow from.
- **Fuels are short lists of blocks,** not single flammable blocks and not natural stone, dirt or sand. A fire that eats stone would have no end.

## Alternatives considered

- **Write our own spreading** with an "every few ticks" action from the library. It is closer to the mod description, but it would copy much of the game's fire and fluid code and break with other mods that change it.
- **Look at the neighbours to guess the version** of a new fire or fluid. It is wrong wherever two versions meet.
- **Pass the version along as an extra argument.** The methods in between belong to the game, and NeoForge has different ones.

## Consequences

- Entities that spread or leave things behind can use the same active version in the next slice.
- Code that spreads fire or fluids without a tick, such as an explosion, gives the ordinary version of the place.
- Adding, removing or reordering fuels or leftovers changes what existing layers do, as in [decision 0009](0009-behaviour-from-a-shared-library.md).
