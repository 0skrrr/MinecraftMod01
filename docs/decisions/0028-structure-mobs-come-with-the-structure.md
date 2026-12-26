# 0028 — Structure mobs come with the structure

**Status: accepted (issue #91).**

## Context

Copied villages, monuments and mansions were empty. Their mobs can come from two places: the Overworld's real mobs, or the structure itself, which adds its mobs while Minecraft places it. Mobs in [player builds](0019-copied-mobs-are-read-when-they-are-copied.md) are already copied from the real ones, and builds often stand in villages.

## Decision

- **The structure adds its mobs to the layer,** in the same step that places its blocks. They are born in the layer and have its version.
- **A mob remembers the place where its structure made it.** That is how a layer recognises a mob that would come both with a build and with a structure.
- **The choice between the two uses only the mob and its chunk,** never what other chunks did.
- **Spawning around structures follows Minecraft's rules,** by no longer overriding them.

## Alternatives considered

- **Copy the real mobs of the Overworld.** The dead would stay dead, but the Overworld part would have to be generated first, and most layers are reached long before that.
- **Keep a saved list of every home that was copied.** It would rule out twins completely, but whichever chunk is generated first would win, so a villager moved to a trading hall could be lost.
- **Leave out a structure's mobs wherever a build is near.** One torch would empty a village.

## Consequences

- Every mob generated with a structure saves one extra position, also in the Overworld.
- A named, owned or traded-with mob that wandered inside its village can have a stranger of the same kind at its old home.
- Structures from other mods bring their mobs without any code for them.
