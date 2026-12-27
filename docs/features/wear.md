# Wear

Copies of copies lose their shape. The deeper a [layer](layers.md) is, the flatter its land and buildings are, the more blocks are out of place, and the more of them are tilted or have an odd size. Hallways, [copied structures](copies.md) and [player builds](player-builds.md) all take part. The reasons are in [decision 0029](../decisions/0029-wear-is-computed-from-the-depth.md).

## What wears down

| Wear | Chance per layer | Layer 1 | Layer 10 | Layer 100 | Layer 300 |
|---|---|---|---|---|---|
| Height differences of the land that are left | | 99% | 90% | 37% | 5% |
| Height of buildings that is left | | 99.7% | 97% | 72% | 37% |
| Houses that slid away, up to 8 blocks | 0.5% | 0.5% | 5% | 39% | 78% |
| Blocks turned another way | 0.2% | 0.2% | 2% | 18% | 45% |
| Blocks replaced by a copy of a neighbour | 0.2% | 0.2% | 2% | 18% | 45% |
| Blocks that moved up to 2 blocks in every direction | 0.15% | 0.15% | 1.5% | 14% | 36% |
| Blocks drawn tilted or in another size | 0.1% | 0.1% | 1% | 10% | 26% |

A chance is only an attempt. A block doesn't move if there is no room, and many blocks have only one way to face.

### Land and buildings get flatter

Every hill comes closer to one level, and so does every hole. That level is the hallway floor nearest to a village or outpost, and for other structures the height of the land at their middle. By layer 300 the land under a village is nearly flat.

Buildings keep their height for longer. Their rows of blocks move down towards the ground, and rows that land on the same height become one. In layer 300 a wall of six blocks is two blocks high.

- When two blocks land on the same spot, one with contents wins, such as a chest or a sign. Otherwise the upper one does.
- Two chests above each other can become one. The contents of the lower one stay.
- Half a door that lost its other half disappears.
- What is on the ground or below it stays where it is.

### Blocks lose their place

- **Whole houses slide.** Pieces of villages and outposts move up to 8 blocks to the side, and stand on the ground they find there.
- **Single blocks drift.** They swap places with whatever is there, or move into free space. Doors, beds, double chests, fluids and fire stay. So does everything that would fall off, such as plants, torches and carpets, and the block that holds it.
- **Blocks turn.** A log lies down, or a chest faces the wall. Doors turn as one. Beds, double chests, stems with a melon or pumpkin and whatever hangs on a wall don't.
- **Blocks spread.** A full block without contents becomes a copy of one next to it, so materials run into each other.

The [staircases and drops](hallways.md#passages) of the hallways never change, because players need them to travel.

### Blocks look crooked

A crooked block is drawn tilted by up to 45 degrees around any axis, or in another size. Small tilts are far more common than large ones, and both only reach their limits in layer 300.

- **Full blocks still fill their place,** so nobody can look through a wall. They get as large as the tilt needs, and up to one and a half times that.
- **Other blocks,** such as flowers and torches, become half to double their size.
- **Only the picture changes.** You still stand on, bump into and click on an ordinary block. That keeps the way free and mobs able to find it.
- Stairs, slabs, carpets, doors and beds stay straight. So does everything that Minecraft draws in its own way, such as chests, signs and banners.

It depends on where a block is, not on the block. If you dig up a crooked block and place it elsewhere, it is straight there.

## How it is built

| Part | Job |
|---|---|
| `Wear`, `WearKind` | How strong each kind is between two layers, and the dice for every position |
| `BlockWear`, `WornBlock` | Flattens, moves, spreads and turns a list of blocks |
| `Turning`, `Partner`, `Support` | How a block can turn, which blocks belong together, and which ones hold others |
| `WornPiece`, `WornGrid` | A piece of hallway that is prepared once and then worn down in many places |
| `LandWear`, `FlatterTerrain` | Flatter land, and structure pieces that sink or slide with it |
| `StructureWear`, `CopyRegion` | The wear of what a structure has placed in a chunk |
| `WearGround` | The ground under a build: the ground of a hall, or the floor of a storey |
| `Crookedness`, `CrookedModel`, `CrookedPart` | The tilted and resized pictures |

- **Everything is computed from the depth,** the position and the hashed world seed. Layer 300 doesn't need layers 1 to 299.
- **Copies of copies add up.** A build that layer 300 copies from layer 100 gets only the wear between the two. Each spot rolls one number per kind of wear, and it counts if it lies between the chances of the two layers.
- **Blocks stay in their chunk,** because a chunk is made without its neighbours. Only whole houses cross the border, since they move before any chunk is made.
- **A player's marks move along.** A drifted block of a build still counts as placed, so the next layer copies it from its new place.
- **Crooked pictures are made while a chunk is drawn,** in the same step that picks a block's mutated texture. Sodium goes through that step as well.

### Speed

Wear adds about a tenth to the time a new chunk of layer 300 takes. Twelve areas of 100 chunks took 57 seconds together, and 53 without wear, on a server with four slow cores. Three things keep it small:

- Whether something happens to a block is one hash of its position. The dice are only rolled for the details.
- Pieces of hallways are arranged in a grid once, and every room starts with a copy of that grid.
- Two equal blocks don't swap places.

## Known limits

- Parts of the world that were already generated keep their shape. Crooked blocks appear there too.
- Strongholds and other structures that are sealed in don't get flatter or slide. Their blocks do move, turn and spread.
- Large tilted blocks can poke into each other or through a thin wall.
- Things that hang on a wall, such as item frames, can fall off in a building that got lower.
- Two different blocks never melt into one new block. A block only takes over the look and kind of its neighbour.
