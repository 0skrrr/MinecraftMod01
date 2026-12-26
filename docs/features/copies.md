# Copied structures

Every [layer](layers.md) contains the Overworld's structures at the same coordinates: villages, outposts, monuments, temples, strongholds, ancient cities and the rest. This is the first half of points of interest. The second half is [player builds](player-builds.md).

Nothing is read from the Overworld's saved chunks. A layer asks the Overworld's own world generator where its structures are and what they look like, so a village turns up in a layer even if nobody has been near it in the Overworld. Why it is done this way is in [decision 0004](../decisions/0004-structures-from-the-overworld-generator.md).

## What you find

| Kind of structure | Examples | What it looks like in a layer |
|---|---|---|
| Standing in the open | Villages, outposts, temples, igloos, shipwrecks, monuments, mansions, ruined portals | A large dark hall around the structure. Its floor follows the shape and the ground of the Overworld's land, but [flatter](wear.md) with every layer, see [Ground](#ground) |
| Underground but open | Ancient cities | A hall with a flat floor at the city's own level |
| Sealed in rock | Strongholds, trial chambers, trail ruins | Built into solid planks where hallways would be. Like in the Overworld, you have to dig to find them |

Left out: mineshafts, because they are everywhere and would hollow out every layer, and buried treasure, which is a single chest in the ground. Both are listed in the structure tag `backrooms:not_copied`, so a data pack can change the list.

- **Chests keep their loot.** A copied chest gets the same loot table and the same seed as the original, so it holds the same items until something changes them. Mutation will, in a later step.
- **Everything that lives there comes along.** Villagers, cats, iron golems, witches, evokers and the rest, see [Mobs](#mobs). Spawner blocks are copied like any other block.
- **Only the structure is copied.** What grows around it in the Overworld isn't: the sculk spreading through an ancient city, trees, mushrooms and vines. Layers have no biome decoration.
- **Monuments are dry.** A layer has no sea, so the water around and inside a monument is air.

## Wear

The deeper the layer, the less a copy looks like the original. Its land and its buildings get flatter, houses slide out of line and single blocks lose their place. See [Wear](wear.md).

## Mobs

A structure brings the same mobs to its copy as it brings to the Overworld when it is generated: the villagers, cats, golems and farm animals of a village, the witch and cat of a swamp hut, the elder guardians of a monument, the illagers of a mansion. Things that aren't mobs but belong to the structure, such as armor stands and item frames, come too.

- **They belong to the layer.** A villager of layer 200 has layer 200's body, looks, mind and trades, see [DNA for creatures](dna-creatures.md). What it wears and carries has the layer's version, like the items in a chest.
- **They are new individuals.** The copy is made from the structure, not from the Overworld, so a villager that died up there is alive down here.
- **They stand where the structure puts them.** One that grew too large for its room moves to the nearest place where it fits, like the [mobs of player builds](player-builds.md#mobs).
- **A structure keeps attracting its mobs.** Pillagers spawn around an outpost, and witches and cats at a swamp hut, by Minecraft's own rules. Guardians need water, and [monuments are dry](#what-you-find), so only the elder guardians are there.
- **Nobody is copied twice.** A village can also hold blocks a player placed, and then its villagers would come along with the [build](player-builds.md#mobs) as well. See [No twins](#no-twins).

### No twins

A mob that is generated with a structure remembers where, as `backrooms:home`. When a layer chunk is copied:

| The mob in the layer above | What happens |
|---|---|
| Is in the chunk of its home, in a build | It is copied, and the structure doesn't add its own |
| Has walked to another chunk of the same structure | It isn't copied. The structure adds a new one at its home |
| The same, but it has a name, an owner or trading experience | It is copied, and the structure adds a new one as well |
| Lives outside its structure | It is copied where it lives, and the structure adds a new one |

A chunk can't know what other chunks will copy, so the choice depends only on the mob itself.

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
| `CopyRegion` | The world that structure pieces see while they are placed: it answers height questions with the Overworld's land and hands entities to `StructureMobs` |
| `StructureMobs`, `StructureResident` | Adds a structure's mobs to a layer, and keeps them from being copied twice |
| `LandWear`, `FlatterTerrain`, `StructureWear` | What [wear](wear.md) does to the land, the pieces and the blocks of a structure |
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

- Mobs from before the mod remembered homes have none, so they can turn up twice if their village also has player builds.
- Layer chunks that were already generated stay without mobs.
- Cats, wandering traders, patrols and raids that Minecraft adds to the Overworld later don't come to layers.
- The ground is chosen per biome, not by the Overworld's surface rules, so details such as a desert's sandstone layers, terracotta bands in badlands or grass under snow are simplified.
- Pieces that settle far below their saved position, such as an igloo's basement, can cut into the hallways under the hall.
- Strongholds and trial chambers have no way in except digging.
