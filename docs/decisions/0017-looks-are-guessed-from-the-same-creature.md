# 0017 — Looks are guessed from the same creature

**Status: accepted for the slice about looks (issue #50).**

## Context

A layer 300 cow already had another size, voice and mind, but it still looked like a vanilla cow. Models are fixed in the game's code and shared by all creatures of a kind, and a skin is one picture for all of them. One room can hold cows from many layers. 0skrrr also asked for gaps to be filled by guessing how something was before.

## Decision

- **Clients compute looks from the version,** which they already get from the server ([decision 0015](0015-clients-know-the-version-of-creatures.md)). Entities that aren't alive send it now too.
- **Lost parts are guessed from the parts that are left of the same creature,** and from the same kind of part first. A leg becomes another leg.
- **Three genes per part.** Stretch and tilt each change only one axis.
- **Guesses about stretch and tilt lean towards the original,** and only a few are far off.
- **The largest part always stays.** An invisible zombie would only be unfair, like a creeper without its hiss ([decision 0011](0011-creatures-carry-their-version.md)).
- **Skins keep their outline.**
- **Changes are applied where the game collects what to draw,** not in each creature's own code. New creatures and those from other mods take part without extra work.
- **Worn armour follows the version of the item,** because things keep their home layer's rules.

## Alternatives considered

- **Seven genes per part,** one for each axis. Tried first. Hardly a part was left as it was by layer 30, and layer 300 could not get any stranger.
- **Parts from other creatures,** such as a cow with a chicken's head. More striking, but it isn't a guess about a cow. It also needs the other creature's skin, and which skin it has depends on its variant. Possible later.
- **Any part for any part.** Tried first. It turned legs into heads and heads into tails without a reason.
- **A changed copy of each model per version.** Every creature builds its model in its own way, and the code that moves it expects exactly that model.
- **Skins with holes, as with doors and glass.** After 100 layers most creatures would be see-through.
- **Painting before the creature is drawn.** It would freeze the game for up to half a second at deep layers.

## Consequences

- Nothing about looks is saved, so a better guess can replace this one without breaking worlds. Only `PartGuess` and `PicturePainter` decide how a gap is filled.
- The server sends a small message for each mutated boat, arrow or minecart a player starts to see.
- Mods that replace how entities are drawn can need their own support.
