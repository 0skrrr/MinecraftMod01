# Copied structures

Every [layer](layers.md) contains the Overworld's structures at the same coordinates: villages, outposts, monuments, temples, strongholds, ancient cities and the rest. This is the first half of points of interest. The second half is [player builds](player-builds.md).

Nothing is read from the Overworld's saved chunks. A layer asks the Overworld's own world generator where its structures are and what they look like, so a village turns up in a layer even if nobody has been near it in the Overworld. Why it is done this way is in [decision 0004](../decisions/0004-structures-from-the-overworld-generator.md).

## What you find

| Kind of structure | Examples | What it looks like in a layer |
|---|---|---|
| Standing in the open | Villages, outposts, temples, igloos, shipwrecks, monuments, mansions, ruined portals | A large dark hall around the structure. Its floor follows the shape and the ground of the Overworld's land, see [Ground](#ground) |
| Underground but open | Ancient cities | A hall with a flat floor at the city's own level |
| Sealed in rock | Strongholds, trial chambers, trail ruins | Built into solid planks where hallways would be. Like in the Overworld, you have to dig to find them |

Left out: mineshafts, because they are everywhere and would hollow out every layer, and buried treasure, which is a single chest in the ground. Both are listed in the structure tag `backrooms:not_copied`, so a data pack can change the list.

- **Chests keep their loot.** A copied chest gets the same loot table and the same seed as the original, so it holds the same items until something changes them. Mutation will, in a later step.
- **No mobs.** Villagers, guardians, witches and other creatures from the structure are left out for now, and the layer doesn't spawn the mobs a structure normally attracts. Spawner blocks are copied like any other block.
- **Only the structure is copied.** What grows around it in the Overworld isn't: the sculk spreading through an ancient city, trees, mushrooms and vines. Layers have no biome decoration.
- **Monuments are dry.** A layer has no sea, so the water around and inside a monument is air.

## Halls

A hall covers every cell within 16 blocks of a structure piece, on every storey the structure needs.

- **The ground** meets the hallway floor of the *entrance storey* at the hall's walls, the storey whose floor is nearest the structure's ground. Over 16 blocks it slopes to the height of the Overworld's land, and under the structure it matches the structure's own ground, the way Minecraft flattens land under a village house.
- **Entrance storey:** corridors and room doors that met the hall's cells now open straight into it.
- **Higher storeys:** those openings become balconies, each with a ladder down to the ground. Lower storeys open onto dirt.
- **Rooms the hall cut through** are filled with planks, and so are staircases and drops that touch a hall. They no longer move anyone.
- **Arriving** through a rift inside a hall puts you on the nearest floor below, so a rift never drops you 30 blocks.

## Ground

The ground in a hall is made of what the Overworld has there. The mod asks the Overworld's biome source which biome lies at the hall's ground, without generating any chunk, and looks the biome up in the biome tags `backrooms:hall_ground/<name>`:

| Tag | Top | Below |
|---|---|---|
| `sand` | Sand | Sandstone |
| `red_sand` | Red sand | Terracotta |
| `snow` | Snow block | Dirt |
| `gravel` | Gravel | Stone |
| `stone` | Stone | Stone |
| `deepslate` | Deepslate | Deepslate |
| `moss` | Moss block | Stone |
| `mycelium` | Mycelium | Dirt |
| `mud` | Mud | Mud |
| `podzol` | Podzol | Dirt |
| Any other biome | Grass block | Dirt |

The first tag in this order that holds the biome wins. A data pack can move biomes between the tags. The biome is read at the height of the ground, so an ancient city's hall gets the deep dark's deepslate, and a monument's hall the ocean floor's gravel or sand. Biomes are remembered for the last 65,536 spots of 4×4×4 blocks, like the land's height.

## How it is built

| Part | Job |
|---|---|
| `StructureCopier` | Asks the Overworld's generator for the structures that start in a chunk, and records which chunks each one reaches |
| `OverworldTerrain`, `Terrain` | The height of the Overworld's land and sea floor at any spot, from its noise, without generating chunks |
| `CopyRegion` | The world that structure pieces see while they are placed: it answers height questions with the Overworld's land and refuses entities |
| `Site`, `SiteHeight`, `PieceGround` | Which cells and storeys a structure takes, and where its ground is |
| `HallwayMap`, `CellUse` | For every cell and storey: ordinary hallway, part of a hall, or solid |
| `OverworldGround`, `GroundCover` | Which blocks the Overworld's land is made of at a spot, from its biome |
| `HallBuilder` | Fills a hall's ground, walls, ceiling and ladders |

### Why it is built this way

- **Starts are copied, then Minecraft places them.** The layer's generator copies the Overworld's structure starts into the layer's own chunks. Minecraft's normal steps then reference them, save them and place them, so the mod doesn't need a structure placer of its own. `/locate` doesn't find copies, because a layer never plans structures itself.
- **Loot matches because the seed matches.** Minecraft seeds each chunk's decoration from the world seed, the chunk and the structure's position in the registry. The layer runs the same step with the same values.
- **Pieces need the Overworld's ground.** Some structures look up the ground while they are placed: village paths, shipwrecks, ocean ruins, desert temples. In a layer the answer would be the bedrock ceiling, so `CopyRegion` answers with the hall's own ground, or with `OverworldTerrain` outside halls. A village path then lies exactly on the hall's ground, also where that ground was levelled for a house.
- **Heights are sampled every 4 blocks** and blended in between, and kept for the last 65,536 samples. Asking the noise for every column would make a chunk several times slower.
- **Temples are measured over their whole footprint.** Desert and jungle temples, igloos and swamp huts sit on the *lowest* ground under them. The hall's lowest storey is chosen from that same lowest point, or the hall would raise the ground and the temple would sit higher than in the Overworld.
- **A hall never depends on chunk order.** `Site` uses only the structure's start, its pieces and the Overworld's noise. Pieces that move up or down while they are placed, such as shipwrecks, are measured from the ground under them instead of from their saved position, because that position changes after the first chunk is built.
- **A hall reaches at most 7 chunks from its structure's start.** A chunk only sees structures that start within 8 chunks, and building a cell needs to know its neighbours.

## Known limits

- The ground is chosen per biome, not by the Overworld's surface rules, so details such as a desert's sandstone layers, terracotta bands in badlands or grass under snow are simplified.
- Pieces that settle far below their saved position, such as an igloo's basement, can cut into the hallways under the hall.
- Strongholds and trial chambers have no way in except digging.
