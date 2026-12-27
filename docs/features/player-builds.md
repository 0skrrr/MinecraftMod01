# Player builds

Every block a player places is remembered, and the [layer](layers.md) below copies it to the same coordinates, or [near them](wear.md) in deep layers, together with the [mobs](#mobs) that live there. This is the second half of points of interest. The first half is [copied structures](copies.md).

## What counts as placed

- **Placed by hand.** Any block a player places from an item, in the Overworld or in a layer. Doors, tall plants and beds count as both of their halves. Blocks placed by a dispenser don't count.
- **Moved blocks stay placed.** Pistons carry the mark along with the block. Sand, gravel and other falling blocks carry it while they fall, even if the world is saved and closed in mid-air.
- **Changed blocks stay placed.** Dirt that turns to grass, a stripped log or rusting copper is still the player's block.
- **Fluids and fire count too.** Water and lava a player empties from a bucket, and fire lit with flint and steel or a fire charge. Water poured into a block such as a slab only waterlogs it, so it counts only if the block itself was placed.
- **Removed blocks are forgotten.** The mark goes when the block becomes air or a flowing fluid, or when it turns into a fluid or fire it wasn't before, such as a plank that catches fire. A placed fire that burns on, or lava that becomes obsidian, keeps its mark.

Not tracked yet: the head of an extended piston, so extended pistons are copied as retracted ones. Fluids and fire from dispensers don't count, like blocks from dispensers. Blocks placed before the mod had tracking are unknown to it.

## How a build is copied

- **Copied once.** A chunk of a layer takes its copy when it is first generated. Later changes above don't reach it.
- **From the nearest visited layer above.** Layer 9 copies from layer 2 if layers 3 to 8 were never visited at that place. If nobody has been in any layer there, it copies from the Overworld. A layer that was visited before the build existed counts as visited, so nothing from higher up passes through it.
- **Copies count as placed**, so they carry on into the next layer down.
- **Contents come along.** Chests keep their items, signs their text. The items get the version of the layer that copies them, see [DNA](dna.md). So do bees inside a hive.
- **Builds wear down.** In deep layers a build is lower, and some of its blocks are out of place, see [Wear](wear.md). A build copied from layer 100 to layer 300 only gets the wear between the two.
- **Fluids flow and fire burns.** A copied water or lava source, waterlogged blocks included, starts flowing as soon as the layer chunk is loaded, and copied fire starts burning.
- **Fire is only copied on a placed block.** A fire lit on natural ground would stand on the layer's wooden hallway floor and could burn down a large part of the layer. A fire on a placed block, such as a netherrack fireplace, is copied together with what it stands on.
- **The lowest and highest block of the world are skipped**, because they are the layer's bedrock.

If the chunk above can't be read, the error is logged and the layer is generated without the build.

## Mobs

Mobs that live in a build are copied with it, when the chunk they stand in is copied.

**Which mobs.** Both have to be true:

- **The game would never remove them by itself.** That covers animals, villagers, golems, pets, named mobs, fish from a bucket, and anything on a leash or in a boat or minecart. A zombie that happens to stand at the door isn't copied.
- **They are in the build.** Either their cell gets a hall because of a placed block, or there are placed blocks in all four directions within 24 blocks, at about their height. The second rule is for animals in the middle of a wide pen. Layers have no animals of their own, so in a layer every kept mob within two chunks of a build counts.

**What a copy is like.**

- **The version of the layer.** A layer 31 cow kept in layer 32 is "1-31,33" in layer 33. What it wears and carries is mutated in the same way as the items in a chest. See [DNA for creatures](dna-creatures.md).
- **The same individual.** It keeps its name, owner, age, colour and profession, and the same share of its health.
- **A trader keeps the trades it knew.** The goods get the copy's version, but the price stays payable with ordinary items. Trades it learns later are those of its own layer.
- **Its own life.** A copy forgets the bed, workplace and meeting point of the original, because those are in another world. If the copy kept them, its death would free the bed of the original. It then finds the copied bed and workplace by itself.
- **Nobody is tied up.** Leads, boats and minecarts aren't copied. A copy doesn't arrive burning or falling.

**Where it stands.** The land under a build isn't copied, so a pen on natural ground hangs in the air. A copy first tries the original spot, then up to two blocks higher, then straight down to the storey's floor, and only then other places in the chunk. A copy that grew too large for its room ends up below it. Swimmers need water and are left out if there is none. Nobody is put into lava or solid material.

Not copied: armor stands, item frames, paintings, boats, minecarts and other things that aren't mobs. The mobs of generated structures come with [their structure](copies.md#mobs).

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

Mobs aren't recorded at all. They are read from the world above at the moment of copying: from memory if they are loaded, otherwise from the entity region files. `SourceWorld` does this for blocks and mobs. A chunk above that never finished generating still holds its own copied mobs, so those are read too.

## Threads

Records are changed only on the server thread, but world generation reads them from others. That is why the maps are concurrent and a chunk's positions are replaced as a whole array.

The chunk above is read on the server thread, through the executor of the layer's own chunk source. The server's general task queue would deadlock: while the server waits for a layer chunk, it runs only that chunk source's tasks. Reading there also means a layer can't be loaded or unloaded while its region file is open for reading.

Copied fluids and fire get a scheduled tick in the new chunk, the same way world generation starts a spring. Blocks are written straight into the chunk's sections, so nothing else would wake them up.

Structures are placed after the hallways and would overwrite a build inside them. The generator therefore remembers the build's blocks before structures are placed and puts them back afterwards.

Copied mobs wait in the unfinished chunk as saved data, and Minecraft wakes them when the chunk is finished. They get their place in the last step before that (`CopiedMobs.settle`), because structures can still change the blocks around them until then. Their size is measured earlier, on the server thread, and travels with them as `backrooms:needed_space`.

In the same step `CopiedWorkplaces` registers copied beds, workstations, bells and hives with Minecraft. Blocks written straight into a chunk's sections aren't registered until the chunk is saved and loaded again, and villagers and bees wouldn't find them.

## Known limits

- Where a build gets lower, two chests above each other can become one. Only the contents of the lower one stay.
- Chunks are copied one by one. A mob that walks into the next chunk between two copies can turn up twice or not at all.
- A copied trader's trades don't mutate, only their goods.
- A copied pen on natural ground has no floor, so its animals stand below it and can walk away.

## Where removal is noticed

`LevelChunkMixin` listens to the one method every block change in a loaded chunk goes through, so explosions, fluids and commands are covered without a hook for each. World generation writes to a different chunk class and never reaches it.
