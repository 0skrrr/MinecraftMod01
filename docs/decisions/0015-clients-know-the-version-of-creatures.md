# 0015 — Clients know the version of creatures

**Status: accepted for the slice about using creatures (issue #46).**

## Context

Using a creature becomes the third trigger next to [hits and touches](0013-contact-uses-the-shared-library.md). Until now only the server knew the version of a creature. But Minecraft lets the player's computer run a right-click by itself first: it fills the bucket, sits the wolf down, and decides from the outcome whether the item in hand is used as well. If it guesses with vanilla rules, players see milk that doesn't exist, and a click can use both the mob and the item.

## Decision

- **The server sends the version of a creature to everyone who starts to see it,** and again if it changes. Vanilla creatures send nothing, so the Overworld costs nothing.
- **Clients only use it for right-clicks** and, since [decision 0017](0017-looks-are-guessed-from-the-same-creature.md), for looks. Bodies, sounds, contact and minds stay with the server, as in [decision 0011](0011-creatures-carry-their-version.md).
- **The client decides whether a mob answers, the server does what it answers.** Both compute the same DNA from the version.
- **One gene for all of using,** not one for milking, shearing and riding each. In Minecraft all of that is one method per mob.
- **Feeding stays.** Otherwise about 60% of the animals in layer 100 couldn't breed.
- **Giving milk and carrying a player are actions of their own,** so they can turn up at any mob.
- **Menus can belong to a creature.** They close when it dies or walks away.

## Alternatives considered

- **Correct the client afterwards** by sending the inventory again. It fixes the bucket but not a sitting wolf, and the item in hand would still be used too.
- **Never guess for creatures.** Every right-click on every mob would feel late, also in vanilla worlds.
- **Let a mob run what another mob does when used.** That code only works with the class it was written for, as with [goals](0012-minds-lose-drives-and-gain-urges.md).

## Consequences

- Changed models and textures of creatures can use the same message, because they need the version on the client too.
- With 2 more genes, the numbers that creatures borrow from each other shift in existing worlds, as with contact.
- Milk of a layer's cow now has that layer's version. It can be crafted with that layer's wheat, and no longer with vanilla wheat until hybrids exist.
