# 0004 — Layers copy structures by asking the Overworld's generator

## Context

Every layer has to contain the Overworld's villages, monuments and other structures at the same coordinates, with the loot their chests would have. Players reach most layers long before they explore the matching part of the Overworld, and generating Overworld chunks just to copy them would cost far more than a layer itself.

## Decision

- A layer's chunk generator asks the Overworld's generator which structure starts begin in each chunk, the same call the Overworld makes for itself, and stores them in the layer's own chunk.
- Minecraft's normal world generation steps then reference and place those structures in the layer.
- While the pieces are placed, they see the Overworld's ground height from its noise, and their mobs are added as mobs of the layer ([decision 0028](0028-structure-mobs-come-with-the-structure.md)).
- Each structure stands in a hall cut out of the hallways, or, if it is sealed underground, in solid planks.

## Alternatives considered

- **Copying blocks from generated Overworld chunks.** Exact, including changes players made, but it generates Overworld chunks nobody visits and makes layers depend on the Overworld being loaded. Players' changes are handled separately, by tracking what they place.
- **Writing an own structure placer.** It would have to imitate every vanilla and modded structure type, and would drift from vanilla with every update.
- **Placing structures without halls,** straight into the hallways. Villages and monuments would be cut into pieces by walls and floors, and nobody could see them as a whole.

## Consequences

- A copy follows the world generation of the Minecraft version and data packs in use, not the blocks that are really in the Overworld.
- Structures from other mods and data packs are copied too, as long as they use Minecraft's structure system.
- The mod overrides `createStructures`, `createReferences` and `applyBiomeDecoration` in its generator, and calls the protected constructor of `WorldGenRegion` through an accessor. A Minecraft update that changes these breaks the build or the copies.
