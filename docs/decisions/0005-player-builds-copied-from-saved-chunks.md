# 0005 — Player builds are copied from the saved chunks above

## Context

Every block a player places turns up in the layer below. Unlike structures, builds can't be worked out from the seed. The layer above may be unloaded when its blocks are needed, and layers between may never have been visited.

## Decision

Record only the positions of placed blocks, in one file for the whole world. When a layer chunk is first generated, read the blocks at those positions from the nearest visited layer above, from memory or from its region file.

## Alternatives considered

- **Save the blocks and their contents with the positions.** Reading would be simpler, but every chest would be stored twice and the second copy would have to follow each change to the first.
- **Load the layer above.** A layer can't safely be loaded in the middle of world generation, and keeping every visited layer loaded costs memory.
- **Copy every difference from the generated terrain.** This would need no tracking, but the Overworld would have to be generated a second time to compare, and it would also copy what mobs, fire and water changed.

## Consequences

- Blocks placed before tracking existed are never copied.
- The first visit to a chunk with a build costs a chunk read on the server thread.
- The file of positions grows with everything players build and every layer chunk they visit.
