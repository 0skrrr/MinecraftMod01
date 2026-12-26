# DNA for textures

Every layer damages the pictures of blocks, fluids and items a little and paints over the holes. Versions and numbers are described in [DNA and versions](dna.md). The reasons are in [decision 0007](../decisions/0007-textures-painted-into-the-games-atlases.md) and [decision 0018](../decisions/0018-gaps-are-filled-by-guessing-the-original.md).

## How a layer paints

A picture is treated as a grid of 16 cells per side, whatever its resolution. A 64×64 resource pack therefore gets the same patches as vanilla, only sharper.

1. **Prune.** Patches of 1 to 4 cells per side are wiped. On average that is 1% of the picture per layer, so about 4 in 10 textures change in one layer.
2. **Forget.** Each word of the picture's name is forgotten with a 1% chance, as with [other things](dna.md#clues).
3. **Fill.** Each patch is [guessed](#guessing-a-hole), or imagined once the name is forgotten. The colours always come from what is left of the same picture.

Layer N paints on layer N−1's picture. A `1-31,33` block goes through layers 1 to 31 and then 33.

- Every draw comes from the hashed world seed, the layer and the texture's name, so all players with the same resource packs see the same picture.
- All frames of an animation get the same patches, so lava still flows.
- Opaque pictures stay opaque. Pictures with holes, such as glass, doors and items, can lose or gain see-through parts.
- A layer that would make a picture completely invisible is skipped.
- Pictures stop changing below layer 10,000, like the numbers.

### Guessing a hole

The painter compares two kinds of sources and takes the one that would have painted the cells around the hole best:

- **Up to 8 pictures with a similar name and the same grid,** such as birch planks for oak planks. For a hole in the oak planks, the painter looks at the same spot of the birch planks, finds other cells of the birch planks with that colour, and copies what the oak planks have there. So the pattern comes from birch and the colours from oak.
- **16 random places in the picture itself.** That works for pictures without relatives and for even patterns.

When a layer doesn't recognise the picture any more, it imagines: it looks at 8 random places in the picture and picks one, more likely one whose surroundings fit.

This is how much of the wiped area looks exactly as it did in vanilla, for 200 textures each and 24 skins:

| Layer | Blocks | Blocks before | Items | Items before | Skins | Skins before |
|---|---|---|---|---|---|---|
| 1 | 66% | 32% | 86% | 42% | 89% | 79% |
| 30 | 62% | 33% | 78% | 39% | 87% | 76% |
| 100 | 50% | 31% | 64% | 38% | 79% | 72% |
| 300 | 34% | 31% | 42% | 36% | 73% | 72% |

"Before" is the painter that only imagined.

**The other pictures are the vanilla ones,** not those of the layer above. Otherwise painting one texture would mean painting all of its relatives first.

[Inventions](inventions.md#how-it-looks) get the colours of another block first and are painted afterwards.

## What follows which version

| What is drawn | Version |
|---|---|
| Placed blocks, fire and fluids, and the dust blocks give off | Their own |
| Water inside a waterlogged block | The ordinary version of the layer |
| Items in the inventory, in hand, on the ground and in frames | The item's own |
| Falling blocks and blocks pushed by a piston | The ordinary version of the layer |

## Limited space

The empty space in the atlas fits about 1,000 usual block sprites and 570 item sprites. A layer uses far fewer. All painted sprites are dropped when the player changes dimension, reloads resources or changes the render distance.

If the space ever fills up, sprites that don't fit look like vanilla, and all chunks are rebuilt with an empty space, at most once a minute. High anisotropic filtering and large resource packs make each sprite take more space, so it fills up sooner.

## How it is built

| Part | Job |
|---|---|
| `Picture`, `PicturePainter` | The pixels, and the painting itself. No client classes, so it is easy to test |
| `PictureLibrary`, `Sketch` | All pictures of an atlas or all skins by name, and one of them reduced to a colour per cell |
| `PictureRepair`, `CellSource` | Fills one hole, and a way to choose which cell is copied into another |
| `Patch`, `CellGrid`, `ColorDistance` | A piece of the grid, the wiped cells, and how alike two colours are |
| `SpareSprite`, `SpareSpace` | The empty sprite in the atlas, and who gets which spot in it |
| `PaintedSprites` | The painted sprites of one atlas |
| `Palette`, `Dye`, `Paint` | The colours of a block, for inventions, and all that decides how a sprite is painted |
| `AtlasBrush` | Draws them into the atlas on the graphics card |
| `Look`, `Looks` | The appearance of one version, and the entry point for the mixins |
| `PaintedModel`, `PaintedPart` | A block model that uses painted sprites |

Chunks are built on several threads. A sprite is painted on the thread that needs it first and queued. The queue is drawn into the atlas on the render thread right after the finished chunks are uploaded, so a chunk never appears before its sprites. Items are drawn at the start of the frame.

Painted animations, such as lava, are kept apart from the game's own list of animations. Other mods go through that list and expect every entry to come from the game's texture loading, and Sodium Extra crashed on ours. Each painted animation moves when its original does, so it stops when another mod stops the original. For that, `TextureAtlasMixin` has a low priority: it has to run inside the conditions that other mods put around the original.

The atlas closes its pictures when resources reload. Painting and closing take the same lock, because reading a closed picture would crash the game. The library reads its pictures only while painting, under that lock too.

Models from other mods that use NeoForge's extra vertex normals, vertex colours or model data lose them on a mutated texture. Vanilla models have none.

## Sodium and shader packs

Shader packs need Iris, and Iris needs Sodium. Sodium builds chunks with its own code, so the mixins for Minecraft's chunk building never run. The package `mixin/dna/sodium` has a twin for each of them:

| Mixin | Job | Twin of |
|---|---|---|
| `LevelSliceMixin` | Tells the chunk builder which layer it is in | `RenderSectionRegionMixin` |
| `ChunkBuilderMeshingTaskMixin` | Blocks and invented blocks | `SectionCompilerMixin` |
| `DefaultFluidRendererMixin` | Water and lava | `FluidRendererMixin` |
| `SodiumWorldRendererMixin` | Draws waiting sprites into the atlas before the terrain | `SectionRenderDispatcherMixin` |

- **Sodium stays optional.** The mixins have a config of their own, `backrooms.sodium.mixins.json`, in which nothing is required. Without Sodium, the log has four harmless warnings about classes that weren't found.
- **A new Sodium version can't stop the game from starting** by moving the places where the mixins hook in. Blocks would look vanilla again, so look at them after every Sodium update.
- **The build only compiles against Sodium.** Nothing of it is in the jar. For Minecraft 26.1 it uses the oldest version that runs on every release. The hooks are in the same places in 0.8.9, 0.9.2 and 0.9.4, for both loaders. On Minecraft 26.3 and 26.4, Sodium 0.9.4 needs Fabric Loader 0.20.1. With 0.19.3 it crashes at startup, also without this mod.

**Sodium Extra** can switch off the animations of water, lava, fire and other blocks. That works for painted ones too.

The colours of lamps and layers take another way, see [DNA for lamps](dna-lamps.md#shader-packs).

## Known limits

- Some things drawn with entity textures don't change yet: chests, beds, signs, banners, shulker boxes and shields. Creatures and worn armour do, see [DNA for how creatures look](dna-looks.md).
- Blocks held by endermen, in minecarts and in block displays look vanilla.
- A block brought from another layer shows the ordinary look of the layer while it falls or is pushed, because clients aren't told its version until it lands.
- Shapes and models don't change.
- The first view of something at layer 10,000 takes about 25 ms per texture. At layer 300 it is 1 to 2 milliseconds.
- Other mods that replace chunk rendering, apart from [Sodium](#sodium-and-shader-packs), show vanilla blocks.
