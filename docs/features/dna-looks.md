# DNA for how creatures look

Every layer changes the skins and the body parts of its creatures. Versions and the way a layer mutates are described in [DNA and versions](dna.md), painting in [DNA for textures](dna-textures.md), and size in [DNA for creatures](dna-creatures.md). The reasons for this part are in [decision 0017](../decisions/0017-looks-are-guessed-from-the-same-creature.md).

A creature here is every entity with a model of its own: mobs, armor stands, boats, minecarts, arrows, end crystals and so on. The ender dragon and players never change.

## Skins

A skin is painted like the [picture of a block](dna-textures.md#how-a-layer-paints), and holes are guessed from skins with a similar name, such as a white horse from a brown one. There are three differences:

- **Patches are 1 to 4 pixels per side** of the vanilla skin. That is the same size in the world as on a block. A resource pack with sharper skins gets the same patches, only sharper.
- **The outline stays.** A skin never gains or loses see-through pixels, and the unused parts of the picture are never copied into the used ones. Otherwise most creatures would be full of holes after 100 layers.
- **The gene is the picture, not the creature.** Two creatures that share a skin in vanilla share the mutated one too.

Glowing eyes, wool, collars, saddles, a villager's clothes and a charged creeper's shell are pictures of their own and change as well.

**Worn armour follows the item, not the wearer.** A layer 31 chestplate looks like layer 31 on a vanilla zombie and on a player.

## Body parts

Each part of the model that draws something has three genes. Each is removed with a 1% chance per layer.

A lost gene is first [guessed](dna.md#guessing) from the most similar parts of the same creature: a left leg from a right leg. That usually gives back the ordinary shape. A layer that no longer recognises the part imagines one:

| Gene | What is imagined |
|---|---|
| Looks | Half the time nothing. Otherwise another part of the same creature, of the same kind if there is one: a leg for a leg, an ear for an ear. A part that has no relatives, such as the head, can become any other part |
| Stretch | Half to double along one direction. Most land close to the original |
| Tilt | Up to 45° around one axis. Most land close to the original |

- **The largest part never vanishes.** No creature becomes invisible, and one made of a single part, such as a slime, only stretches and tilts.
- **What hangs on a lost part stays.** A goat without a head keeps its horns, floating where they were.
- **What sits on a part moves with it:** armour, wool, clothes and held items.
- **Parts are recognised by their name,** such as `left_hind_leg`. Clothes and armour use the same names as the body, so they follow without extra rules. A part a model has twice under one name changes once.

The hitbox doesn't change. It only follows the [size gene](dna-creatures.md#genes).

To see a creature of any layer anywhere:

```
/summon minecraft:cow ~ ~ ~ {"backrooms:version":"1-300"}
```

## How it is built

| Part | Job |
|---|---|
| `PartGenes`, `AxisChange` | The genes, and one number that says which axis changes and how much |
| `PartGuess` | What a lost part becomes when it isn't recognised any more |
| `Anatomy`, `PartShape`, `BodyShape` | The parts of a creature, and what changed for one and for all of them |
| `Body` | The parts of one model. Puts them into the changed shape and back |
| `CreatureLooks`, `DrawnCreature` | Know which creature is being drawn |
| `PaintedSkins`, `PaintedSkin`, `SkinPainter` | The painted skins, one of them, and the painting itself |
| `SkinLibrary` | Reads skins, and knows the names of all of them |
| `TexturedType` | Makes a copy of the game's draw settings with another picture |

**Clients compute everything.** They get the version of an entity from the server, as for [right-clicks](dna-use.md#how-it-is-built), now also for things that aren't alive. Dropped items and experience orbs are left out, because they have no model of their own. The world seed and the version decide the rest, so all players see the same.

**Minecraft draws creatures in two steps.** First it collects what to draw, then it draws everything sorted by picture. `EntityRenderDispatcherMixin` remembers the creature during the first step, and `SubmitNodeCollectionMixin` gives everything it collects the painted skin and the changed shape. That one place covers all creatures and their clothes. `ModelFeatureRendererMixin` bends the model right before it is drawn and straightens it afterwards, because all cows share one model.

**Skins are painted in the background,** in about 10 to 300 ms at layer 300 and one or two seconds at layer 10,000. Until then the creature has its vanilla skin. At most 512 painted skins are kept. They are dropped when resources reload, when the player changes dimension, or when the least used one has to make room.

Drawing a mutated creature takes about 1 µs longer per model. A vanilla creature only takes a check of its version.

## Known limits

- A creature can show its vanilla skin for a moment when a player sees its kind for the first time.
- Parts can stick into the ground or into each other, or float, because hitboxes and legs know nothing about the new shape.
- A stretched part can disappear at the edge of the screen, because the game only checks whether the hitbox is in view.
- A young animal whose model has other parts than the adult one can look different from its parents.
- Heads worn as a helmet, shields, banners, tridents (also thrown ones) and trims on armour don't change. Neither do chests, beds, signs and shulker boxes.
- Things drawn without an entity model stay as they are, such as a guardian's beam and the experience orb.
- Parrots on a shoulder look vanilla.
- Models that another mod draws in its own way don't change shape.
