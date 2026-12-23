# 0013 — Contact with creatures uses the shared library

**Status: accepted for the contact slice (issue #42).**

## Context

The mod description wants blocks, creatures and fire to share one library of building blocks, so that a behaviour can turn up where it never was. Until now, every action in the library expected a block. What a mob does to its victim is written in code in Minecraft: each mob has its own attack, and some add an effect.

## Decision

- **An action gets a cause,** which is either a block with its position or a creature. Most actions only need the victim. The few that need a block or a creature ask for it, and do nothing without it.
- **Two triggers: hit and touch.** Everything a creature does damage with is a hit, found where the victim takes the damage.
- **Creatures have lists of their own.** Crumbling and opening menus make no sense for them. Slowing down and speeding up are effects here, because a player's computer can't predict what a creature does.
- **Touch affects only players.** Minecraft already looks for creatures around each player, so it costs nothing extra.
- **A touch works at once and then rests for a second.** Blocks act on a fixed beat, which a short bump would mostly miss.
- **Vanilla hits with an effect start with that effect** from the library, like magma and cacti do for blocks.

## Alternatives considered

- **A separate library for creatures.** Fire, freezing, teleporting and all effects would exist twice.
- **Let one mob run the attack of another.** An attack only works with the class it was written for, as with [goals](0012-minds-lose-drives-and-gain-urges.md).
- **Touch between all creatures.** A herd whose touch burns or hurts would kill itself, and crowds would cost far more.
- **Send versions of creatures to clients** so that they can predict movement. It isn't needed for contact, because knockback is already sent.

## Consequences

- Mobs from other mods take part, because their damage and touch pass the same places. Effects that their own hits add stay, even when the layer took the hit's action away.
- With 4 more genes, the numbers that creatures borrow from each other shift in existing worlds, as with [minds](0012-minds-lose-drives-and-gain-urges.md).
- Using a creature, the counterpart of using a block, can become a third trigger later.
