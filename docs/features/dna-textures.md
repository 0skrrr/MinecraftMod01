# DNA for textures

Every layer damages the pictures of blocks, fluids and items a little and paints over the holes. Versions and numbers are described in [DNA and versions](dna.md). The reasons are in [decision 0007](../decisions/0007-textures-painted-into-the-games-atlases.md).

## How a layer paints

A picture is treated as a grid of 16 cells per side, whatever its resolution. A 64×64 resource pack therefore gets the same patches as vanilla, only sharper.

1. **Prune.** Patches of 1 to 4 cells per side are wiped. On average that is 1% of the picture per layer, so about 4 in 10 textures change in one layer.
2. **Fill.** For each patch the painter looks at 8 random places in what is left of the same picture. Places whose surroundings look like the surroundings of the hole are more likely to be copied into it.

Layer N paints on layer N−1's picture. A `1-31,33` block goes through layers 1 to 31 and then 33.

- Every draw comes from the hashed world seed, the layer and the texture's name, so all players see the same picture.
- All frames of an animation get the same patches, so lava still flows.
- Opaque pictures stay opaque. Pictures with holes, such as glass, doors and items, can lose or gain see-through parts.
- A layer that would make a picture completely invisible is skipped.
- Pictures stop changing below layer 10,000, like the numbers.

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
| `Patch`, `CellGrid`, `ColorDistance` | A piece of the grid, the wiped cells, and how alike two colours are |
| `SpareSprite`, `SpareSpace` | The empty sprite in the atlas, and who gets which spot in it |
| `PaintedSprites` | The painted sprites of one atlas |
| `AtlasBrush` | Draws them into the atlas on the graphics card |
| `Look`, `Looks` | The appearance of one version, and the entry point for the mixins |
| `PaintedModel`, `PaintedPart` | A block model that uses painted sprites |

Chunks are built on several threads. A sprite is painted on the thread that needs it first and queued. The queue is drawn into the atlas on the render thread right after the finished chunks are uploaded, so a chunk never appears before its sprites. Items are drawn at the start of the frame.

The atlas closes its pictures when resources reload. Painting and closing take the same lock, because reading a closed picture would crash the game.

Models from other mods that use NeoForge's extra vertex normals, vertex colours or model data lose them on a mutated texture. Vanilla models have none.

## Known limits

- Some things drawn with entity textures don't change yet: chests, beds, signs, banners, shulker boxes and shields. Creatures and worn armour do, see [DNA for how creatures look](dna-looks.md).
- Blocks held by endermen, in minecarts and in block displays look vanilla.
- A block brought from another layer shows the ordinary look of the layer while it falls or is pushed, because clients aren't told its version until it lands.
- Shapes and models don't change.
- The first view of something at layer 10,000 takes about 25 ms per texture. At layer 300 it is a few milliseconds.
- Tested without Sodium or other mods that replace chunk rendering.
