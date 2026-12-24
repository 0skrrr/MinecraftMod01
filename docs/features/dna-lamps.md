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
| `SteadyLights` | The setting. It is saved in Minecraft's own `options.txt` |

**Switching.** Server and clients each look at every chunk within 4 chunks of a player, one tenth of them per tick. A lamp that should be out is put into a set, and the light engine is asked to check that block again. `LevelDna.lightEmissionAt` answers 0 for every lamp in the set. Both sides use the same rules, so no packet is needed, and they agree within half a second. Lamps farther away stay as they were.

**Finding lamps.** A chunk is searched when a player comes near, when a lamp or a version in it changes, and otherwise every 30 seconds. At most 64 lamps in a chunk go out. The others stay lit.

**The view.** Once per tick the client adds up the lamps whose light reaches the player: their light at that place is how much they count. A lamp behind a wall is left out, because the place is darker than the lamp would make it. The result goes into Minecraft's lightmap. Colours blend in over about a second, and flicker is shown at once.

**The loaders differ** in how they ask for the light of a block. See [DNA and versions](dna.md).

In layer 160, with 8,900 lamps nearby of which 1,000 switch, this takes about 0.1 ms per tick and up to 1 ms while they switch.

## Known limits

- The colour and flicker of nearby lamps also tint distant lights, because Minecraft has one lightmap for the whole view.
- Flames of torches keep burning while the torch gives no light.
- A lamp held in the hand has no light, like in vanilla.
- Lamps don't switch while no player is near, so monster farms far away keep the light they had.
