# DNA for world rules

Every layer changes a few rules of the place itself, such as gravity, hunger and light. Versions and the way a layer mutates are described in [DNA and versions](dna.md). The reasons for this part are in [decision 0020](../decisions/0020-world-rules-are-guessed-from-biomes.md).

World rules stay with the place and affect everyone who is in that layer. An Overworld cow falls slowly in a layer with low gravity, and a layer 300 cow falls normally in the Overworld. Nothing carries a version of them, so a layer has exactly one set of rules.

## Genes

| Gene | Changes | Limits |
|---|---|---|
| Gravity | How fast everything falls: players, creatures, items, arrows, sand and particles | 0.2 to 1.25 times |
| Landing | Damage from falling | 0 to 2.5 times |
| Appetite | How fast you get hungry | 0 to 3 times |
| Healing | How much a full stomach heals | 0 to 3 times |
| Breath | How fast air runs out | 0.25 to 3 times |
| Air | As usual, thin, or not needed at all | |
| Pitch | How high or low all sounds are | Half to double |
| Earshot | How far sounds carry | 0.25 to 3 times |
| Torch hue | The colour of the light from torches and other blocks | Any hue |
| Glow | The light that is there without any torch | That of another place |
| Fog | The colour of the distance | That of another place |
| Clarity | How far away the fog closes | 32 to 2048 blocks |
| Ambience | The sound of the place, such as the hum of the Nether | That of another place, or silence |
| Dries water | Poured water evaporates, as in the Nether | Yes or no |
| Rushes lava | Lava flows far and fast, as in the Nether | Yes or no |
| Turns piglins | Piglins become zombified, as in the Overworld | Yes or no |

- **Lower gravity means softer falls.** A fall counts as much as the same fall with normal gravity over a shorter distance. Without that, a jump in a layer with low gravity would hurt.
- **In thin air, running takes your breath.** The bubbles appear and go down while you run. When they are gone you can only walk until you have caught your breath. It never hurts, and it only affects players.
- **Where air isn't needed,** nobody drowns.
- **Running out of air faster doesn't make drowning hurt more.** Only the time until it starts changes.
- **Music, menus and voices keep their pitch.** Jukeboxes don't.

## Limits that keep a layer playable

- You can always jump one block high. That is why gravity goes far down but only a little up: at 1.25 times a jump reaches 1.06 blocks.
- An ordinary jump never hurts, whatever the gravity.
- No rule hurts somebody who stands still in a hallway.
- The fog never comes closer than 32 blocks.

## How a layer mutates

Each gene is removed with a 1% chance per layer. The thing that has these genes is the **place**. To [guess](dna.md#guessing) what was there, a layer compares itself with the biomes of the game, each with the rules of its dimension.

- **Biomes agree about gravity, landing, hunger, breath and pitch.** So these are guessed right as long as the layer knows what kind of place it is. When it doesn't, it [imagines](dna.md#imagining) a value within the limits.
- **Biomes differ in light, fog and sound.** A layer has no light and no sound of its own, which no biome shares, so a loss there is nearly always filled with something wrong. The End and the Overworld are the most similar, so a layer that lost its darkness usually gets a faint glow and the cave noises.
- **Deeper down it takes after any place,** the Nether included.

This is how often a rule differs from an untouched layer, over 1000 worlds:

| Layer | Gravity, landing, hunger, breath, pitch and so on | Light, fog, ambience | Any rule at all |
|---|---|---|---|
| 1 | Almost never | 1% each | 4% |
| 10 | Less than 1% each | 9% each | 29% |
| 30 | 4% each | 26% each | 75% |
| 100 | 31% each | 50 to 60% each | Always |
| 300 | 87% each | 50 to 95% each | Always |

## How it is built

| Part | Job |
|---|---|
| `Place` | One biome with the rules of its dimension, and its traits: sky, skylight, ceiling and fixed time |
| `PlaceGenes` | The genes, their limits, and all places of the game |
| `WorldRules`, `Air` | The rules of one layer |
| `WorldBehaviours` | Called by the mixins |
| `WorldSounds` | Decides which sounds belong to the world, and changes them on the client |

**The game's own environment attributes do half of the work.** Minecraft describes light colours, fog, ambience, evaporation, lava and piglins as attributes of dimensions and biomes. `EnvironmentAttributeSystemMixin` adds the changed ones on top of a layer's own, and everything in the game that asks for them gets the right answer.

**Gravity has one place** that everything falls through, `Entity.getGravity`. The game also uses it to decide whether a player is flying illegally, so low gravity doesn't get anybody kicked.

**Server and clients compute the same rules** from the world seed and the biomes, which the server sends when a player joins. Only attributes that the game sends to clients are genes. A gene that only the server can read would change what the server guesses for all the others.

Computing the rules of layer 300 takes about 30 ms and of layer 10,000 about 120 ms, once per layer.

## Trying it out

```
/backrooms rift place floor ~ ~-1 ~ x 3 300
```

## Known limits

- Biomes from other mods count as Overworld biomes unless they have the game's Nether or End tag. Adding one changes what existing layers guess.
- Fishing hooks and a few particles with their own movement ignore gravity.
- Creatures don't run out of breath in thin air, and fish still can't live outside water.
- Starving, sleeping and respawning don't change.
- Minecraft limits every sound to half or double pitch, so sounds that are already high or low change less.
