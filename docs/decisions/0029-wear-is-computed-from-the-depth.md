# 0029 — Wear is computed from the depth

**Status: accepted (issues #100, #101, #102, #103).**

## Context

Blocks stood at the same coordinates in every layer, so layer 300 had the shape of the Overworld. Deep layers should be flatter, with blocks out of place, crooked blocks, and mobs that are enormous or tiny. A layer is often the first one somebody visits, so its look can't depend on the layers above being generated.

## Decision

- **Wear is a formula of the depth, the position and the seed.** A copy between two layers rolls between the chances of both, so the result is as worn as if every layer in between had copied it.
- **Land loses 1% of its height differences per layer, buildings a third of that.**
- **Whole houses slide, single blocks drift.** Houses move before any chunk is made, and blocks never leave their chunk.
- **Crooked blocks exist only in the picture.** Which block is crooked follows from its position, so nothing is saved or sent.
- **Full blocks are made large enough to fill their place** when they are tilted.
- **The limits of a mob's size widen with depth,** from double in layer 1 to 16 times in layer 300. The coin that decides between growing and shrinking stays.
- **Giants start small and grow into the room they have.**

## Alternatives considered

- **Move blocks in 3D noise, like melting wax.** It tears buildings apart, and what is meant is less difference in height, not more.
- **Flatten buildings as fast as land.** Nothing would be left of a village in layer 300.
- **Real tilted hitboxes.** Minecraft's collisions know only upright boxes, and pathfinding relies on them.
- **Giants with their full size from birth.** They would be stuck in the ceiling of nearly every hallway.
- **Letting two blocks melt into a new one.** It needs its own textures and rules for every pair.

## Consequences

- Chunks that were generated before this keep their shape, but show crooked blocks.
- Two chests above each other can become one, and one of them loses its contents.
- Mobs have other sizes than before in the same world, because the limits changed.
- A click hits the upright block, also where the picture of a neighbour covers it.
