# 0009 — Behaviour comes from a shared library

**Status: accepted for the blocks slice (issue #32).**

## Context

Build step 6 lets layers change what things do. [Decision 0002](0002-everything-as-data.md) says that behaviour is described with small, safe building blocks and that code is never rewritten. The first slice has to work for about a thousand blocks, almost none of which do anything when you walk on them.

## Decision

- A behaviour is a **trigger**, an **action** from one library, and a **strength** between 0 and 1. The action turns the strength into its own setting, within its own limits.
- Action and strength are genes in the engine from [decision 0006](0006-dna-for-facts-and-versions.md).
- **Actions are invented, not borrowed.** A removed number is borrowed from a similar block. For actions that would almost always give "nothing", because nearly all blocks do nothing, and behaviour would die out with depth.
- **Half of the removed actions become nothing.** The other half come from the library with equal chances.
- **Behaviour that never mutated runs the game's own code.** The library replaces it only after a mutation.
- **Behaviour without a matching action** has the value "as usual". It can be removed and replaced, but not tuned.
- The library is a package of its own without any link to blocks' DNA, for fire, fluids and entities later.

## Alternatives considered

- **Let a block run another block's code,** such as planks that act as a cactus. It needs no library, but vanilla code expects its own block state and would crash or replace the block.
- **Always fill with an action.** By layer 100 nearly two thirds of all floors would do something to you with every step.
- **Map all vanilla behaviour first.** It would take months, and most of it isn't needed for a block to do something new.

## Consequences

- Adding, removing or reordering actions changes what existing layers do. That is fine before 1.0, like other engine changes.
- About a third of all block types do something new per trigger in layer 100, and about half in layer 300.
- Every new trigger needs one place in the game's code where all blocks pass through.
