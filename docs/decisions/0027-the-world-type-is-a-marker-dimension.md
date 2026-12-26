# 0027 — The world type is a marker in the list of dimensions

**Status: accepted for the Backrooms world type (issue #80).**

## Context

Players should choose for each world whether it has the Backrooms, with a world type in the creation screen. Minecraft forgets the type once a world is created. It saves only the dimensions that the type listed, with the way each one is generated. The mod has to recognise its worlds from that, on every loader and Minecraft version, and removing the mod shouldn't lock a player out of a world.

## Decision

- The world type lists the three normal dimensions and a fourth one, `backrooms:backrooms`. Its presence means that the world has the Backrooms.
- The marker uses only things from vanilla: the Overworld's dimension type and an empty flat world. Minecraft can read it without the mod.
- While the mod is installed, the marker never runs. It is taken out of the list just before Minecraft creates its dimensions.
- A world without the marker that already has a rift in the Overworld counts as a Backrooms world, so older worlds go on as before.

## Alternatives considered

- **Marking the Overworld's own generator,** with a biome list or a generator from the mod. It needs no extra entry, but the Overworld could no longer be read without the mod, so the world wouldn't open.
- **A file in the world save.** Clean to read, but the creation screen and the dedicated server would each need hooks to carry the choice there.
- **A game rule.** It could be changed later and combined with any terrain, but it isn't a world type, which is what Oskar asked for.

## Consequences

- Other data packs can offer the Backrooms with their own terrain by adding the same marker to a world type.
- Changing the name of the marker would switch the Backrooms off in existing worlds without rifts, so it has to stay.
- Without the mod, the marker runs as an empty dimension that nobody can reach without commands.
