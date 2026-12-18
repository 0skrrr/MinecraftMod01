# Player builds

Work in progress for issue #16. Every block a player places is remembered, so the layer below can copy it. The copying itself isn't built yet.

## What counts as placed

- **Placed by hand.** Any block a player places from an item, in any dimension. Doors, tall plants and beds count as both of their halves. Blocks placed by a dispenser don't count.
- **Moved blocks stay placed.** Pistons carry the mark along with the block. Sand, gravel and other falling blocks carry it while they fall, even if the world is saved and closed in mid-air.
- **Changed blocks stay placed.** Dirt that turns to grass, a stripped log or rusting copper is still the player's block.
- **Removed blocks are forgotten.** The mark goes when the block becomes air, a fluid or fire, whatever the cause.

Not tracked yet: water and lava from buckets, fire from flint and steel, and the head of an extended piston. The copying step has to rebuild the piston head from its base. Blocks placed before the mod had tracking are unknown to it.

## How it is stored

`PlacedBlocks` holds one chunk's placed positions as a sorted array of packed ints: chunk-local x and z in the low 8 bits, the absolute y above them. That costs 4 bytes per placed block.

Each dimension has one saved file, `placed_blocks`, with the records of all its chunks. It is separate from the chunks so that a layer can look up the blocks above it without loading the chunk above. The cost is that the whole file is rewritten at a save after any change.

Each chunk's record starts with a format version. A version the mod doesn't know loads as empty instead of being misread, and the next save then overwrites it. A future format therefore has to convert older versions when loading, and opening a world with an older mod version loses its records.

The records belong to the server thread. World generation runs on other threads, so the copying step must not read them directly from there.

## Where removal is noticed

`LevelChunkMixin` listens to the one method every block change in a loaded chunk goes through, so explosions, fluids and commands are covered without a hook for each. World generation writes to a different chunk class and never reaches it.
