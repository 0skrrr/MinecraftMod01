# 0021 — Sounds are pieces from vanilla

**Status: accepted for the sounds slice (issue #61).**

## Context

Sounds should mutate like everything else. Textures do it [pixel by pixel](0007-textures-painted-into-the-games-atlases.md), so the obvious counterpart would be to damage the sound files themselves.

## Decision

- **A gene picks one of the game's sounds.** The sound itself stays whole. What is wrong is that a door opens like a chest.
- **Each sound of a block is a gene of its own.** Breaking and stepping can go wrong separately, and what is left helps to guess the rest.
- **Noises are mistaken family by family,** so that opening and closing still fit together.
- **Silence is rare.** Half of the lost [behaviours](0009-behaviour-from-a-shared-library.md) become nothing. For sounds it is one in ten.
- **Sounds have species of their own,** apart from the numbers and behaviours of blocks and items, so that changing the list of sounds never changes a block's hardness. Mobs have theirs together with the voice they already had.

## Alternatives considered

- **Damaging the sound files.** A step that crackles sounds like a broken speaker rather than like another material. Every client would have to keep changed copies of the audio of each version, and the server would have to say which version a sound comes from. It can still be added on top.
- **One gene for a whole material.** Planks that sound like glass in every way are a disguise. Planks that only break like glass are wrong.
- **Half of the lost sounds become silence.** Silence spreads, because the next layer guesses from silent neighbours. In a first try most blocks of layer 300 made no sound, which seems like a broken game.

## Consequences

- Deep layers are noisy and don't match what you see.
- Players can't rely on hearing what somebody else is doing in deep layers.
- Adding footsteps and silence to the genes of mobs changes what layers guess for the other genes of mobs, so mobs in existing layers change a little.
