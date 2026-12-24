# 0007 — Mutated textures are painted into the game's own atlases

**Status: proposed (issue #27).** The painting style is a first pick and waits for 0skrrr.

## Context

Every layer damages the pictures of blocks and items, and one room can show blocks from many layers ([decision 0006](0006-dna-for-facts-and-versions.md)). Minecraft draws all blocks of a chunk section from one big picture, the atlas, which is put together once when resources load. There is no end to the layers, so their pictures can't be prepared in advance.

## Decision

- **Pictures are painted at runtime** on each client, from the textures of the player's own game and resource packs. Nothing is sent and nothing from Mojang is in the jar.
- **The blocks atlas and the items atlas get one extra empty sprite.** Mutated sprites are painted into that space when something with that version is first drawn. The model stays the same and only points to another spot in the atlas.
- **The gene is the texture, not the block.** Stairs and planks of one layer share a texture in vanilla, so they share the mutated one too.
- **A layer wipes small patches,** about 1% of the picture, and repaints them from what is left of the same picture. This follows the mod description, "in the style of the remaining texture".
- **Nothing about pictures is saved.** They follow from the seed, the version and the texture's name, so the style can change without breaking worlds.

## Alternatives considered

- **Single pixels instead of patches.** Looks like fine noise instead of damage.
- **Patches borrowed from other blocks as well,** like the numbers do. Colourful around layer 100 and confetti at layer 300, which loses the look of the building. It also needs every texture of a layer to paint one of them.
- **A separate atlas for mutated sprites.** Each chunk section would have to be drawn once more per atlas, and every render type would need a twin.
- **A new resource reload per layer.** Takes seconds and still can't show two layers at once.

## Consequences

- The blocks atlas grows, with vanilla textures by estimate from 2048×2048 to 4096×2048, which takes about 22 MB more video memory with mip levels.
- The space is limited to about 1,000 usual block sprites and 570 item sprites. See [DNA for textures](../features/dna-textures.md#limited-space).
- Renderers that replace Minecraft's own chunk building, such as Sodium, need their own support. Sodium has it, see [DNA for textures](../features/dna-textures.md#sodium-and-shader-packs).
