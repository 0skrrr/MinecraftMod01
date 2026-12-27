# DNA for lamps

Every layer changes how lamps shine. Versions and the way a layer mutates are described in [DNA and versions](dna.md). The reasons for this part are in [decision 0024](../decisions/0024-lamps-colour-the-eye-and-switch-the-world.md).

A lamp is any block that gives light in vanilla, from torches to glowing mushrooms. Fire, lava and other fluids are not lamps: they have [genes of their own](dna-fire-and-fluids.md). An [invented block](inventions.md) that glows shines like its material.

These habits belong to the lamp. A layer 300 lantern shines like layer 300 in the Overworld too. The colour of all light in a layer is a [world rule](dna-world-rules.md), and how bright a lamp is has always been a gene of the block.

## Genes

| Gene | Choices |
|---|---|
| Colour | As usual, white, or one of the 12 colourful dyes at full strength |
| Flicker | Steady, faulty, trembling, breathing or fading |
| Shining time | Always, mostly, rarely, by day, at night, with company or in private |

| Flicker | What it does |
|---|---|
| Faulty | Steady, with two short dips now and then |
| Trembling | Up to 10% darker, all the time |
| Breathing | Down to 45% and back, every 6 seconds |
| Fading | Slowly down to 30%, then back at once, every 12 seconds |

| Shining time | When the lamp is lit |
|---|---|
| Mostly | 18 of every 24 seconds |
| Rarely | 6 of every 24 seconds |
| By day, at night | When it is bright or dark outside. In the Nether and the End it is always night |
| With company | A player is within 10 blocks |
| In private | No player is within 5 blocks |

- **Colour and flicker are what the player sees.** They change the light of the whole view, depending on the lamps that light the place where the player is. The world itself doesn't change.
- **Shining times are real.** A lamp that is out gives no light, so monsters can spawn there, and plants stop growing.
- **A lamp that lost its light has no habits.** Layers also forget how bright a lamp is, and most blocks to guess from are dark. That is why deep layers have few working lamps.

## How a layer mutates

Each gene is removed with a 1% chance per layer and then [guessed](dna.md#guessing) from the most similar lamps, so wall torches help to remember torches. When a layer doesn't recognise the lamp any more, it [imagines](dna.md#imagining) a habit. It imagines white in 1 of 10 cases, steady in 3 of 10 and always lit in 5 of 10.

This is how many lamps are not like in vanilla:

| Layer | Colour | Flicker | Shining time | Still give light |
|---|---|---|---|---|
| 1 | 1% | 0.2% | Almost never | 100% |
| 10 | 2% | 2% | 1% | 98% |
| 30 | 10% | 7% | 5% | 93% |
| 100 | 42% | 28% | 18% | 63% |
| 300 | 91% | 63% | 44% | 18% |

## Crops in the dark

In vanilla, a crop in the dark stays until something changes next to it. Then it breaks, and that breaks its neighbours too. Lamps that stopped giving light would clear whole fields this way: the wheat rooms of the hallways, village farms and copied farms of players. In layer 300, about 250 wheat seeds lay around after 50 seconds.

So crops in layers survive without light. `CropBlockMixin` changes the one check that all crops share, and `CropLight` decides. Everything else is like in vanilla:

- Crops still need light to grow.
- Crops still break without farmland, and when somebody breaks them.
- In the Overworld, crops still need light to survive, even if they came from a layer.

## Flickering and photosensitive players

- **No flicker flashes more than twice in a second.** Three is the limit that accessibility guidelines give. A test checks every kind.
- **Steady Lamps** in the accessibility settings turns flicker off. Minecraft's own Hide Sky Flashes does the same, so players who already use it are safe without knowing this mod.
- Colours and shining times stay, because the server decides about them. A lamp never goes out for less than 6 seconds because of the time alone.

## How it is built

| Part | Job |
|---|---|
| `LampGenes`, `LampHabits`, `LampDna` | The genes, what they mean for one lamp, and the habits of each version |
| `Flicker` | How strong a lamp is at a moment |
| `ShiningTime` | If a lamp is lit at a moment |
| `Lamps`, `LampChunk` | Knows the lamps near players and switches them |
| `LampGlow`, `GlowMix` | Mixes the colour and strength of the lamps around the player |
| `LightColours`, `ShaderPackLight`, `ShaderPackTint` | The same light for [shader packs](#shader-packs) |
| `SteadyLights` | The setting. It is saved in Minecraft's own `options.txt` |

**Switching.** Server and clients each look at every chunk within 4 chunks of a player, one tenth of them per tick. A lamp that should be out is put into a set, and the light engine is asked to check that block again. `LevelDna.lightEmissionAt` answers 0 for every lamp in the set. Both sides use the same rules, so no packet is needed, and they agree within half a second. Lamps farther away stay as they were.

**Finding lamps.** A chunk is searched when a player comes near, when a lamp or a version in it changes, and otherwise every 30 seconds. At most 64 lamps in a chunk go out. The others stay lit.

**The view.** Once per tick the client adds up the lamps whose light reaches the player: their light at that place is how much they count. A lamp behind a wall is left out, because the place is darker than the lamp would make it. The result goes into Minecraft's lightmap. Colours blend in over about a second, and flicker is shown at once.

**The loaders differ** in how they ask for the light of a block. See [DNA and versions](dna.md).

In layer 160, with 8,900 lamps nearby of which 1,000 switch, this takes about 0.1 ms per tick and up to 1 ms while they switch.

## Shader packs

Shader packs calculate their own light and never read Minecraft's lightmap. The mod therefore tints the colour of every vertex, which all packs multiply with the texture. The reasons are in [decision 0025](../decisions/0025-shader-packs-get-the-light-through-vertex-colours.md). The same tint carries the light of a layer from the [world rules](dna-world-rules.md).

| Part | Job |
|---|---|
| `LightColours` | What Minecraft's lightmap is made of: darkness, lamps and sky |
| `ShaderPackLight` | Remembers these colours with and without the DNA, once per tick |
| `ShaderPackTint` | Adds the tint to a vertex shader |
| `TransformPatcherMixin` | Gives every shader that Iris has rewritten to `ShaderPackTint` |
| `CommonUniformsMixin` | Sends the colours to the graphics card |

- **Blocks, water, creatures, items, particles and signs** get the tint, each corner by the block light and sky light that reach it. Things without block light, such as the sky, clouds and beacon beams, don't, and neither do shadows.
- **Steady Lamps works here too,** because the tint starts from the finished lightmap.
- **Iris stays optional.** The mixins have a config of their own, `backrooms.iris.mixins.json`, in which nothing is required. Without Iris, the log has harmless warnings about classes that weren't found.
- **After an Iris update, look at a coloured lamp with any pack.** A moved hook fails silently and the light looks like the pack made it. Iris 1.12 for Minecraft 26.3 collects the colours for a whole frame in one place, so `CommonUniformsMixin` hooks into another method there.

### What shader packs can't show

- **Packs with strongly coloured torches** mix their colour with the colour of the lamp. In Sildur's Vibrant Shaders, where all torches are deep orange, a purple lamp looks red and a cyan lamp green.
- **Light never gets brighter than in the pack.** A layer that glows in the dark gets its hue, but a pack that keeps caves black still shows black.
- **Parts of a pack that ignore the vertex colour** stay as they are, such as the water of packs that paint it in one fixed colour.
- **Terrain drawn by mods for far views,** such as Distant Horizons, has its own shaders and stays as it is.
- **Shader packs that aren't loaded by Iris** stay as they are.

## Known limits

- The colour and flicker of nearby lamps also tint distant lights, because Minecraft has one lightmap for the whole view.
- Flames of torches keep burning while the torch gives no light.
- A lamp held in the hand has no light, like in vanilla.
- Lamps don't switch while no player is near, so monster farms far away keep the light they had.
