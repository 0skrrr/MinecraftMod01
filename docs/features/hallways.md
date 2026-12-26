# Hallways and passages

Every [layer](layers.md) is filled from bottom to top with endless mansion hallways. Some staircases and shafts in them lead to other layers, and these are called passages.

## What a layer looks like

| Part | Size |
|---|---|
| Cell | 8×8 blocks: one piece of corridor, or part of a room |
| Storey | A hallway 11 blocks high, floor and ceiling included, and 10 blocks of solid planks above it. There are 18 of them, with floors from y -59 up |
| Region | 6×6 cells on one storey, planned as one unit |

Bedrock closes the layer at y -64 and y 319. Dark oak planks fill the space between the bedrock and the lowest floor, and the gap between one storey and the next.

Everything except the [staircases](#staircases) and drops is made of the woodland mansion's own structure pieces: corridor floors, carpets, walls, doors and 40 kinds of rooms. The mod reads them from the player's copy of the game when a layer loads, so its jar contains no Mojang files, and a data pack that changes the mansion changes the hallways too.

Apart from a rare [invented creature](inventions.md#creatures) there are no mobs, and the chests in the mansion rooms are empty. Some corners hold a block or a chest with something the layer [invented](inventions.md). The Overworld's structures are copied into the hallways too, see [Copied structures](copies.md).

Deeper layers [wear down](wear.md): blocks of rooms and corridors are out of place, turned, tilted or have an odd size.

## Passages

| Kind | Where it leads | How it works |
|---|---|---|
| Ordinary stairs | One storey up or down in the same layer | No change of layer |
| Stairs down, stairs up | The next layer | The same staircase exists at the same coordinates in both layers, so you can go back |
| Drop | 2 to 5 layers down | A black shaft. You arrive in the matching landing room and can't climb back up. The landing costs half a heart, because the part you fell before the switch doesn't count |

All staircases look alike. You switch layers about halfway along the stairs, where neither door is in sight. Going up from layer 1 leads to the surface of the Overworld, see [Safe arrival](#safe-arrival).

Each region has one passage between every storey and the next, and most of them are ordinary stairs.

## Staircases

The mansion's own staircases climb 11 blocks in one straight flight, which fills their whole room. That is too short to cross the gap between storeys, so `Staircase` builds one from the same materials. It has the same size and the same doors, but folds into five short flights with landings between them. A wall separates the flights, so nobody can fall off.

## Safe arrival

Rifts and passages arrive at the same coordinates they started from. If that spot is inside a block, `HallwayArrival` tries one and two blocks higher, and then the middle of the nearest corridor. A player who was moved sideways arrives standing still, because the old speed makes no sense in a new place. Speed and fall distance carry over in all other cases.

Going up to the Overworld works differently, because what is on the surface there is unknown. `OverworldArrival` takes the nearest safe column within 16 blocks of the staircase, and otherwise the nearest one within 16 blocks of the world spawn. Lava, fire, magma, cactus, powder snow, blocked spots and empty columns are not safe. Water is, so you can come up swimming in an ocean. If nothing is safe around the world spawn either, the staircase doesn't lead anywhere and you stay in layer 1.

## How it is built

| Part | Job |
|---|---|
| `HallwayGrid` | Converts between blocks, cells, storeys and regions |
| `StoreyPlanner`, `StoreyPlan` | Decide what is in each cell of one region and storey |
| `Passage`, `PassageKind`, `PassagePose` | Decide which passage a region has, where it stands and where it leads |
| `PieceLibrary`, `PieceBlocks`, `CellPiece` | Load the mansion pieces, turn them and cut them into cells |
| `Staircase` | The folded staircase between two storeys |
| `DropShaft` | The entrance and landing of a drop. The mansion has no such room, so the mod builds its own |
| `HallwayGenerator`, `HallwayBuilder`, `HallwayPlans` | Fill chunks, and remember the plans of the last 256 regions |
| `HallwayMap`, `CellUse` | Decide whether a cell is hallway, part of a [hall](copies.md#halls) or solid |
| `WearGround` | The ground that builds sink towards, see [Wear](wear.md) |
| `ChunkBlocks` | Collects the blocks of a whole chunk before they are written |
| `SectionBlocks` | Collects the blocks of one chunk section and packs them |
| `HallwayPassages`, `HallwayArrival` | Move players through passages and find them a place to stand |
| `LayerTravel` | The one way into another layer, shared by rifts and passages |

### Planning a storey

1. Place the passages that touch this storey.
2. Pick one corridor opening on each of the four sides.
3. Connect the openings and all passage doors with corridors.
4. Add corridors until every free cell touches one.
5. Fill the remaining cells with rooms, each with a door to a corridor.

Because of steps 3 to 5, every room and corridor in a layer can be reached on foot.

### Why it is built this way

- **Nothing is stored.** A plan depends only on the world seed, the layer, the region and the storey. Two layers agree on a shared staircase because both compute it from the same numbers, without loading each other.
- **Regions don't look at their neighbours' plans.** The opening between two regions comes from a random number that both sides compute, so any region can be built alone and in any order.
- **Passages can't collide.** Each passage slot belongs to one layer in every eight, and only that layer can start a passage there. A passage reaches at most five layers, so it ends before the next one can start.
- **Passages above and below each other can't overlap.** Slots on even storeys use the west half of a region, and slots on odd storeys use the east half.
- **Stairs switch at two different heights.** You go down below 11.5 blocks and up above 13 blocks, measured from the lower floor. With a single height, jumping on that step would bounce you between layers.
- **Drops switch just above the landing,** at 5.5 blocks. The fall before the switch does no damage, so switching higher up would make the landing hurt more.
- **Blocks are written straight into the chunk.** Minecraft's own structure placement updates neighbours and light block by block, which is far too slow for a full world. Air is skipped because new chunks already are air.
- **Each 16×16×16 section is collected first and packed once.** Minecraft stores a section as a list of the blocks it uses plus small numbers pointing into that list. Adding blocks one by one makes it rebuild the whole section each time the list outgrows its size, and that took 59% of the time in a profile. `SectionBlocks` avoids this and made filling a chunk about three times faster.
- **The generator is not registered.** Layers are never in the world's saved list of dimensions, so Minecraft never has to write the generator to a file.

### Speed

Measured on an Apple laptop with the test client running alongside:

| What | Time |
|---|---|
| Filling one chunk with hallways, on a background thread | 3 to 4 ms, or 7 ms while the game is still warming up |
| 144 new chunks in a layer | 2.2 to 2.5 s, against 4.8 to 5.4 s in the Overworld |
| First arrival in a layer that isn't loaded yet | 70 to 140 ms on the server |

### Pieces that are left out

| Piece | Reason |
|---|---|
| Secret rooms (`*_s*`) | They have no door, and contain diamond blocks, spawners or TNT |
| `1x2_a3` | Contains lava, which would set the wooden hallways on fire |
| `1x2_a6` | Has a plank wall right behind its only door, so nobody could get in, or out after arriving inside |

`MansionPiecesTest` checks that every piece in use exists, fits its cells, is open behind its door and holds nothing harmful. If it fails after a Minecraft update, the mansion has changed.
