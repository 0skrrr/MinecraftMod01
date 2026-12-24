# 0019 — Copied mobs are read when they are copied

**Status: accepted for copying mobs out of builds (issue #55).**

## Context

A layer copies what players built, and the mobs they keep there belong to it. Placed blocks are [recorded](0005-player-builds-copied-from-saved-chunks.md), but mobs walk around, breed and die, and nothing marks a cow as belonging to someone.

## Decision

- **Nothing is recorded.** Mobs are read from the world above at the moment a layer chunk is copied, like the contents of a chest.
- **Minecraft decides which mobs are kept.** The mod asks the same questions the game asks before it removes a mob that is far from every player.
- **Placed blocks decide where a build is,** either right beside the mob or on all four sides of it.
- **A copy is a new individual.** It gets a new identity and forgets places in the world of the original.
- **A copy is moved rather than hurt.** It stands at the same coordinates if it can, and otherwise at the nearest sensible place.

## Alternatives considered

- **Track every mob a player bred, tamed or led somewhere.** It would tell a wild cow from an owned one, but it needs hooks for many ways to get an animal, and builds from before the update would stay empty.
- **Copy every mob in the chunk.** Simpler, but it would bring the zombies of that night and the wild animals nearby.
- **Follow the walls block by block to find closed rooms.** More exact, but an open gate changes the answer, and it needs the blocks of several chunks.
- **Copy mobs at a fixed height and give pens a floor.** The floor would be a block nobody placed, and the next layer would copy it.
- **Generate a trader's trades again.** The copy would then follow its layer's trades, but it would lose the trades that made a player keep that villager.

## Consequences

- A wild cow that stands right beside a torch is copied too.
- The first visit to a chunk near a build also costs a read of the entity file, on the server thread.
- Mobs from other mods take part without any code for them.
