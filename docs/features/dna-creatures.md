# DNA for creatures

Every layer changes the bodies, voices and drops of its mobs, [how they look](dna-looks.md), what goes on in their [minds](dna-minds.md), what they do on [contact](dna-contact.md) and when you [use](dna-use.md) them, what they [trade](dna-trades.md), and what they [give away](dna-gifts.md). Every entity also remembers which layer it comes from. Versions and the way a layer mutates are described in [DNA and versions](dna.md). The reasons for this part are in [decision 0011](../decisions/0011-creatures-carry-their-version.md).

A "creature" is anything alive except players and the ender dragon, so armor stands count too. Boats, arrows and other entities carry a version too, but it only changes [how they look](dna-looks.md).

## Genes

| Gene | Changes | Limits |
|---|---|---|
| Size | Model and hitbox | Half to double in layer 1, 1/16 to 16 times in layer 300, see [Giants and dwarfs](#giants-and-dwarfs) |
| Speed | Walking and flying speed | Half to double |
| Health | Maximum health | 1 to 100 |
| Strength | Damage of its attack | 1 to 20 |
| Sight | How far it notices and follows | 8 to 64 blocks |
| Steadiness | How hard it is to push | 0 to 1 |
| Voice | Which creature it sounds like | Any creature with a full voice, or silence |
| Pitch | How high its voice is | Half to double |
| Footsteps | What its steps [sound](dna-sounds.md) like | Any creature's steps, or silence |
| Silence | How long it is quiet between two cries | A quarter to four times |
| Drops | What it leaves when it dies | Any creature's loot table, or nothing |

Each gene is removed with a 1% chance per layer and then [guessed](dna.md#guessing) from the most similar creatures. A donkey that lost its size is measured by a horse or a mule.

- **Real sizes and speeds are compared,** such as 1.4 blocks for a cow. A speed stays within half to double of the creature's own, and a size within the limits of its layer.
- **Growing and shrinking are equally likely.** The guess says how much the size changes, and a coin says in which direction. A zombie that is mistaken for something half as tall becomes half or double its size. Without the coin, tall creatures would nearly always shrink and short ones nearly always grow, because most others are shorter or taller than they are. The whole creature changes: skin, model and hitbox.
- **A value outside the limits never changes and is never taken over,** so wardens and withers keep their health and nobody gets it from them.
- **Voices and drops are nearly always wrong,** because hardly two creatures share them. A cow that lost its voice sounds like the animal most similar to a cow.
- **A creature that isn't recognised any more** gets an [imagined](dna.md#imagining) value. Half of its lost voices and drops become nothing at all.

A few things follow from this:

- **A creature that grew doesn't suffocate where it used to fit.** It breathes where its head would be at its usual size. Otherwise big villagers would die in their own houses and only the small ones would be left. `EntitySuffocationMixin` does this.
- **Differences between individuals stay.** Genes change size, speed, health and strength in proportion. A big slime still has more health than a small one, and a fast horse stays faster than a slow one.
- **A voice is the ambient, hurt and death sound.** Warnings, such as a creeper's hiss, always stay. A creature that never made an ambient sound doesn't start to.
- **A loot table keeps its own conditions,** so some tables give nothing to another creature. A table that a data pack or command gave to one creature is left alone.
- **What shearing gives** doesn't change yet.

### Giants and dwarfs

The deeper the layer, the further a size can go. The limit doubles about every 100 layers:

| Layer | Smallest | Largest |
|---|---|---|
| 1 | 1/2 | 2 times |
| 100 | 1/4 | 4 times |
| 200 | 1/8 | 8 times |
| 300 and below | 1/16 | 16 times |

- **Extremes stay special.** Some kinds in layer 300 are more than eight times or less than an eighth of their size, but most are in between.
- **Giants need room.** A mob starts at no more than double its size. Every 5 seconds it grows as far as there is room around it, until it has its full size or is 32 blocks long. In a hallway it stays small, and in a village's hall it becomes a giant. It never shrinks back.
- **Giants step over what is in their way.** The larger they are, the higher they can step.
- **Giants find their way** as if they were at most 5 blocks large, because the search for a path takes much longer for large bodies. They can get stuck between houses.
- **A copy grows again.** A giant that comes along with a [build](player-builds.md#mobs) starts small in its new layer.

## Versions

Every entity carries its version, also when it is the ordinary one of the place it is in. It is saved with the entity as `backrooms:version`, such as `1-31,33` or `vanilla`.

| Where an entity comes from | Version |
|---|---|
| Spawned, summoned or generated | The ordinary version of the place |
| Young, small slimes, projectiles and anything else a creature makes by itself | The creature's |
| A creature that turns into another, such as a villager into a zombie villager | Kept |
| A thrown egg, a bucket with a creature in it, an armor stand, boat, minecart, painting or item frame | The item's |
| A spawn egg | The item's, or the ordinary version of the place if the egg has none |
| Goes through a rift, passage or portal, or is saved and loaded | Kept |
| A bee in a hive, a parrot on a shoulder | Kept |
| A copy in a [player build](player-builds.md#mobs) | The original's, mutated by the layer that copies it |
| From before this feature | The ordinary version of the place where it is first loaded |

Whatever a creature drops, lays, gives, sells or gets sheared for has its version too. So does fire it lights, such as with a blaze's fireball.

To see a creature of any layer anywhere, summon it with its version:

```
/summon minecraft:cow ~ ~ ~ {"backrooms:version":"1-300"}
```

## How it is built

| Part | Job |
|---|---|
| `VersionedEntity`, `EntityVersions` | Every entity's version: at birth, from an item, when saved and loaded |
| `CreatureGenes`, `BodyGene` | The genes, their limits, and how each changes the game's attributes |
| `SizeRange`, `CreatureGrowth` | How large a mob of a layer can be, and how it grows into its room |
| `Voice`, `Cry`, `Utterance` | A creature's three sounds, which of them a sound is, and one sound with its pitch |
| `CreatureRules`, `LayerCreatures` | What changed for one creature, and for all creatures of one version |
| `CreatureBehaviours` | Called by the mixins for bodies, sounds and drops |
| `LootVersions` | Finds the version of whatever is dropping loot |

**Bodies are attribute modifiers** called `backrooms:mutated`. The game sends attributes to clients by itself, so clients don't compute them. They use a creature's version for [right-clicks](dna-use.md#how-it-is-built) and for [looks](dna-looks.md#how-it-is-built). The modifiers aren't saved, except `backrooms:room`, which says how far a giant has grown. They are computed again when the creature loads, before its health is read, so health above the vanilla maximum survives.

**The version that is active on the thread** also decides the version of new entities. While a creature from elsewhere ticks, its version is active, as with [fire and fluids](dna-fire-and-fluids.md#how-it-is-built). A creature that is at home needs no active version.

**Voices are found by name.** Minecraft calls sounds `entity.<creature>.<sound>`, so creatures from other mods that follow this take part as well.

A tick takes about 10 ns longer for a creature that is at home and 120 to 160 ns longer for one from elsewhere. The creatures of layer 300 take about 30 ms to compute, once.

## Known limits

- Hallways have no natural mobs. They come from [copied structures](copies.md#mobs), from [player builds](player-builds.md#mobs), from outside, from spawn eggs or from commands.
- Creatures that move by jumping or swimming in their own way, such as slimes, squids and rabbits, follow the speed gene only partly or not at all.
- Reinforcements that a zombie calls while a player hits it have the ordinary version of the place.
- A boat, minecart, armor stand, painting or item frame gives back an item without a version. The same goes for a wither's nether star.
- [Invented creatures](inventions.md#creatures) keep their usual size.
- Twenty-four giants in one hall took about 4 ms more per tick.
- A creature that grew can get stuck where it used to fit, and its head can stick into the ceiling.
