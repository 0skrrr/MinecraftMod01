# Player builds

Work in progress for issue #16. Every block a player places is remembered, so the layer below can copy it.

## How placed blocks are stored

`PlacedBlocks` holds one chunk's placed positions as a sorted array of packed ints: chunk-local x and z in the low 8 bits, the absolute y above them. A sorted array keeps lookups fast and costs 4 bytes per placed block.

Saved data starts with a format version. Data with an unknown version loads as empty instead of being misread, so the format can change later without breaking saved worlds.

Blocks moved by pistons or falling stay tracked at their new position.

Not built yet: hooking it to block events, saving it with chunks, and copying into the layer below.
