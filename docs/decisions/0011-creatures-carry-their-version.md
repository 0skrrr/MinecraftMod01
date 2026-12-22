# 0011 — Creatures carry their version

**Status: accepted for the entities slice (issue #38).**

## Context

A layer 31 cow has to stay a layer 31 cow in layer 32, after a restart, and in its calves. [Decision 0006](0006-dna-for-facts-and-versions.md) left entities for step 6. Unlike blocks they move between dimensions, make other entities, and exist in many copies that can differ from each other.

## Decision

- **Every entity carries its version, always.** Blocks only get a note when they are an exception, because they don't move by themselves. An entity without a saved version would change when it goes through a rift.
- **New entities take the version that is active on the thread,** and otherwise the ordinary version of the place. [Decision 0010](0010-fire-and-fluids-follow-what-spreads-them.md) already uses this for fire and fluids. Young, small slimes and projectiles then need no code of their own.
- **Bodies change through the game's attributes,** as modifiers that aren't saved. An entity saves only its version, so a change to the engine also reaches creatures in existing worlds.
- **Modifiers are proportional** where the game gives individuals different values, such as health and speed.
- **Size and speed are invented, other numbers are borrowed.** All creatures have the same size value, and speed values mean different things for walking, swimming and flying creatures.
- **Voices and drops are whole sets from another creature,** not single sounds or items. A cow that hurts like a zombie and dies like a bee would only sound broken.
- **Warnings stay.** A silent creature can be frightening, but a creeper without its hiss would only be unfair.
- **The ender dragon doesn't change,** because its fight depends on exact sizes and phases.

## Alternatives considered

- **Save the changed numbers in the entity,** as with items. It is less code, but a later change of the engine could never reach those creatures.
- **Send versions to clients** so that they can compute bodies themselves. It isn't needed while attributes do the job. Changed models and textures will need it.
- **Give drops the version of the place.** It is how it worked before, but then a layer 31 cow would give vanilla beef in the Overworld.

## Consequences

- Each saved entity gets about 30 bytes larger, also in worlds where nobody has used a rift.
- Mobs from other mods take part, because everything is read from their attributes, sounds and loot tables. Adding or removing mods can change which voice or loot table a creature gets.
- Mutated creatures drop other creatures' loot. Some layer has cows that drop totems, and finding it is a reward for exploring.
