# 0002 — The mutation engine works on data, not on code

## Context

Every layer damages the content of the layer above it, then fills the gaps with inventions. The first idea was to do this to Minecraft's real source code and let an AI write the replacement code.

## Decision

Everything that can mutate is described as data: blocks, items, entities, fire, fluids, effects, recipes and world rules. Pruning and filling change that data. They never change or generate Java code.

Behaviour is described with a library of small, safe building blocks that ships with the mod.

## Alternatives considered

**Rewriting real code with an AI.** Rejected because:

- **Security.** Players would run code nobody has checked, and servers would send it to everyone who joins.
- **Speed.** An AI needs seconds or minutes per block, repeated for every layer down to layer 300.
- **Cost.** Every player would need an internet connection and a paid API key.
- **Consistency.** An AI answers differently each time, so players could see different versions of the same layer.
- **Shared classes.** All dimensions share one class per block or entity type, so damaging it for layer 1 would break the Overworld too.
- **Fixed registries.** Minecraft fixes its lists of blocks, items and entity types at startup, so endless new ones can't be added later.

## Consequences

- The same seed, layer and input always give the same result, so clients can compute mutations themselves.
- Vanilla behaviour has to be mapped onto building blocks by hand, one behaviour at a time. Anything not mapped yet can't have its behaviour mutated, only its look, sounds and numbers.
- The filler can only combine building blocks that exist. It can't invent a mechanic the library has no pieces for.
- New inventions need spare blocks, items and entity types that are registered once at startup.
