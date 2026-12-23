# DNA for contact

Every layer changes what its creatures do to others when they hit or touch them. Versions and the way a layer mutates are described in [DNA and versions](dna.md), the library of actions in [DNA for behaviour](dna-behaviour.md), and the bodies of creatures in [DNA for creatures](dna-creatures.md). The reasons for this part are in [decision 0013](../decisions/0013-contact-uses-the-shared-library.md).

## Triggers

| Trigger | When it happens | To whom |
|---|---|---|
| Hit | A creature does damage in any way: a bite, an arrow, a fireball or an explosion | Whoever got hurt |
| Touch | The bodies of a creature and a player meet, at most once per second per creature | Only players |

- **A hit needs damage.** A blocked hit, and a hit on a player in creative mode or in a peaceful world, does nothing extra.
- **Thorns are not a hit,** neither those of armour nor those of a guardian.
- **Riding is not touching.** Otherwise a changed horse could never be ridden.

## Actions

| Action | Setting | Hit | Touch |
|---|---|---|---|
| Set on fire, freeze, teleport, launch, echo | As for [blocks](dna-behaviour.md#the-library) | Yes | Yes |
| Poison, wither, regeneration, levitation, slow falling, blindness, darkness, invisibility, hunger, glowing, slowness, speed, weakness, mining fatigue | 2 to 12 seconds | Yes | Yes |
| Throw away: pushes the victim away | Power 0.5 to 2. A normal hit has 0.4 | Yes | Yes |
| Pull closer: pushes the victim towards the creature | Power 0.5 to 1.5 | Yes | Yes |
| Hurt | 0.5 to 3 damage, less with armour | | Yes |
| Drain: the creature heals itself | 1 to 6 health | Yes | |
| Disarm: a player drops what they hold | 10 to 50% chance | Yes | |

The echo is the sound of footsteps on the ground the creature stands on, from behind you.

Hurting by touch counts as a hit too, so such a creature also does whatever its hits do. A hit never hurts a second time, because Minecraft ignores damage right after other damage, and because [strength](dna-creatures.md#genes) already covers it.

## Genes

Each creature has an action and a strength for both triggers, which work like the [genes of blocks](dna-behaviour.md#genes): each is removed with a 1% chance per layer, and half of the removed actions become nothing.

In a test world with 90 kinds of creatures, this many did something new or different:

| Layer | Hit | Touch |
|---|---|---|
| 1 | 0 | 0 |
| 10 | 5 | 4 |
| 100 | 24 | 30 |
| 300 | 42 | 51 |

**Hits that already do something start with that,** so it can be lost, replaced or tuned: the poison of bees, cave spiders and pufferfish, the hunger of husks, the wither effect of wither skeletons and withers, and the levitation of shulkers. The fire of a burning zombie can be lost or replaced but not tuned.

**Touches start "as usual".** For most creatures that is nothing. Slimes, magma cubes and pufferfish hurt players they touch, and a layer can take that away.

## How it is built

| Part | Job |
|---|---|
| `Cause` in `features/behaviours` | What an action comes from: a block with its position, or a creature |
| `CreatureActions` | Actions that need a creature: throw away, pull closer, drain and disarm |
| `ContactGenes`, `Contact` | The genes, and what changed for one kind of creature |
| `ContactBehaviours` | Called by the mixins for hits and touches |
| `RestingTouch` | Remembers on each creature when it may act on a touch again |
| `VenomousHitMixin`, `PufferfishMixin`, `ZombieMixin` | Hold back what the game's own hits do once that has changed |

**All hits pass one place,** the method in which a living thing takes damage. The damage says who caused it, so arrows and explosions need no code of their own.

**Only the server knows the version of a creature.** A player's own computer decides how they move, so launching, throwing and pulling are sent to it like normal knockback. For blocks both sides compute the same instead.

**Nothing runs while no player is near,** except for hits. A player asks once per tick for each creature within a block, as the game already did.

## Known limits

- Creatures don't affect each other by touch. A slime that became harmless for players still hurts iron golems, and a pufferfish still stings other mobs.
- Effects of an arrow itself, such as the slowness of a stray, stay. They belong to the arrow.
- How iron golems, hoglins, goats and ravagers throw their victims stays.
- What happens when you use a creature, such as milking a cow, doesn't change yet.
