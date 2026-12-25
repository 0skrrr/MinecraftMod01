# DNA for sounds

Every layer changes what blocks, items and mobs sound like. Versions and the way a layer mutates are described in [DNA and versions](dna.md). The reasons for this part are in [decision 0021](../decisions/0021-sounds-are-pieces-from-vanilla.md).

These sounds belong to the thing. A layer 300 plank sounds like layer 300 in the Overworld too. The pitch, reach and background noise of a whole layer are [world rules](dna-world-rules.md).

## Genes

| Thing | Gene | Changes |
|---|---|---|
| Block | Break, step, place, hit, fall | Each of the five sounds of its surface, one by one |
| Block | Noise | What it sounds like when it does something: a door that opens, a lever, a crackling furnace |
| Block | Pitch | All of its sounds, half to double |
| Item | Consume | Eating or drinking it |
| Item | Equip | Putting it on |
| Item | Break | When its durability runs out |
| Item | Strike | Hitting something with it |
| Item | Noise | What it sounds like when used: an axe on a log, a bow, a bucket |
| Item | Pitch | All of its sounds, half to double |
| Mob | Footsteps | What its steps sound like |
| Mob | Silence | How long it is quiet between two cries, a quarter to four times |

The voice and pitch of mobs are described in [DNA for creatures](dna-creatures.md).

- **Every sound is a vanilla one.** Glass can break like wood and be walked on like netherrack.
- **Noises come in families,** such as "chest" with open, close and locked. A door with the noise of a chest opens with a chest's opening sound. If a family has no such noise, one of its others is used, always the same one.
- **The place has the last word on pitch.** Minecraft limits every sound to half or double pitch, after the pitch of the thing and that of the layer.
- **Warnings stay.** A creeper always hisses like a creeper.
- **Sounds that are very loud or never end** are never given to anything else: portals, thunder, goat horns and flying with elytra.
- **Music discs, note blocks, music and menus** don't change.

## How a layer mutates

Each gene is removed with a 1% chance per layer and then [guessed](dna.md#guessing) from the most similar things. The four other sounds of a block say a lot about the fifth, so shallow layers nearly always guess right. When a layer doesn't recognise the thing any more, it [imagines](dna.md#imagining) any sound. In one of ten cases that is silence.

This is how often a sound is not the vanilla one:

| Layer | Blocks | Items | Footsteps of mobs |
|---|---|---|---|
| 1 | 0.1% | Almost never | 0.4% |
| 10 | 1% | 1 to 2% | 7% |
| 30 | 6% | 4 to 11% | 20% |
| 100 | 33% | 30 to 45% | 58% |
| 300 | 87%, of which a tenth is silent | 85 to 91% | 95% |

## How it is built

| Part | Job |
|---|---|
| `SoundLibrary` | The sounds a gene can choose from, sorted by id |
| `NoiseFamily` | Groups the game's sounds by their name, such as `block.chest.open` and `block.chest.close` |
| `BlockSoundGenes`, `ItemSoundGenes` | The genes and their vanilla values |
| `SurfaceSound`, `ItemSound` | The sounds a block or an item has by itself |
| `Surface`, `Surfaces` | All sounds of one block, read from the game. Since Minecraft 26.4 they are data and can be silent, so there is a `Surfaces` for older versions and one for 26.4 |
| `BlockSounds`, `ItemSounds` | What changed for one block or item |
| `SoundDna` | The changed sounds of each version, computed when first heard |
| `SoundBehaviours` | Called by the mixins |

**Whoever plays a sound changes it.** The server tells clients the changed sound, and a client that plays a sound by itself, such as the player's own steps, computes the same one. No packet is needed.

**A noise finds its thing in two ways.** Noises of blocks are recognised by their name, and belong to the block at the place they come from. While an item is used, it is remembered on the thread, and every noise of items that is played meanwhile is its own.

**The loaders differ** in the five surface sounds. NeoForge asks a block for them together with the position, so `IBlockStateExtensionMixin` covers all. Vanilla doesn't, so Fabric has a mixin at each place that asks.

The sounds of layer 300 take about 110 ms for blocks and 75 ms for items, once, when the first one is heard.

## Known limits

- On Fabric, a sniffer digs with the vanilla sound of the ground.
- Sculk that spreads is placed with its vanilla sound.
- What a projectile sounds like when it lands doesn't change.
- Vibrations don't change, so sculk sensors still notice a silent step.
- Families are found by name. Sounds of other mods take part if they are named like Minecraft's.
