# Player builds

Every block a player places is remembered, and the [layer](layers.md) below copies it to the same coordinates. This is the second half of points of interest. The first half is [copied structures](copies.md).

## What counts as placed

- **Placed by hand.** Any block a player places from an item, in the Overworld or in a layer. Doors, tall plants and beds count as both of their halves. Blocks placed by a dispenser don't count.
- **Moved blocks stay placed.** Pistons carry the mark along with the block. Sand, gravel and other falling blocks carry it while they fall, even if the world is saved and closed in mid-air.
- **Changed blocks stay placed.** Dirt that turns to grass, a stripped log or rusting copper is still the player's block.
- **Removed blocks are forgotten.** The mark goes when the block becomes air, a fluid or fire, whatever the cause.

Not tracked yet: water and lava from buckets, fire from flint and steel, and the head of an extended piston. Extended pistons are therefore copied as retracted ones. Blocks placed before the mod had tracking are unknown to it.

## How a build is copied

- **Copied once.** A chunk of a layer takes its copy when it is first generated. Later changes above don't reach it.
- **From the nearest visited layer above.** Layer 9 copies from layer 2 if layers 3 to 8 were never visited at that place. If nobody has been in any layer there, it copies from the Overworld. A layer that was visited before the build existed counts as visited, so nothing from higher up passes through it.
- **Copies count as placed**, so they carry on into the next layer down.
- **Contents come along.** Chests keep their items, signs their text. The items get the version of the layer that copies them, see [DNA](dna.md). Mobs and other entities are left out.
- **The lowest and highest block of the world are skipped**, because they are the layer's bedrock.

If the chunk above can't be read, the error is logged and the layer is generated without the build.

## Halls around builds

A build gets every cell (8 by 8 blocks) that has a placed block in it or within 2 blocks of it. If such a cell belongs to a room, the whole room is cleared. The doors and arches of the rooms and corridors stay where they were, so a hall has the same ways in as what it replaced.

Each storey keeps its floor. The solid gap above a storey is opened only in cells where the build reaches into it, so a tall tower is visible through every storey without leaving a deep hole.

Where a copied structure already has a hall, the build simply stands in it. In the solid material around sealed structures, builds are buried and have to be dug out.

## How it is stored

`PlacedBlocks` holds one chunk's placed positions as a sorted array of packed ints: chunk-local x and z in the low 8 bits, the absolute y above them. That costs 4 bytes per placed block.

The whole world has one saved file, `placed_blocks`, with the records of all layers. It has to be readable while a layer is unloaded, so it can't belong to the layer. The cost is that the whole file is rewritten at a save after any change.

A generated layer chunk always has a record, even without builds. That record is how a deeper layer knows the chunk was visited. It also remembers which cells became halls, because the builds above may change afterwards and the answer must not.

Only positions are recorded. The blocks and their contents are read from the chunk above when they are needed: from memory if it is loaded or about to be unloaded, otherwise from the region file. An unloaded layer is not loaded for this.

Each chunk's record starts with a format version. A version the mod doesn't know loads as empty instead of being misread, and the next save then overwrites it. A future format therefore has to convert older versions when loading, and opening a world with an older mod version loses its records.

## Threads

Records are changed only on the server thread, but world generation reads them from others. That is why the maps are concurrent and a chunk's positions are replaced as a whole array.

The chunk above is read on the server thread, through the executor of the layer's own chunk source. The server's general task queue would deadlock: while the server waits for a layer chunk, it runs only that chunk source's tasks. Reading there also means a layer can't be loaded or unloaded while its region file is open for reading.

Structures are placed after the hallways and would overwrite a build inside them. The generator therefore remembers the build's blocks before structures are placed and puts them back afterwards.

## Where removal is noticed

`LevelChunkMixin` listens to the one method every block change in a loaded chunk goes through, so explosions, fluids and commands are covered without a hook for each. World generation writes to a different chunk class and never reaches it.
