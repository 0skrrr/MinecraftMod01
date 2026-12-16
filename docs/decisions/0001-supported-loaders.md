# 0001 — Supported loaders: Fabric, Quilt and NeoForge

## Context

Backrooms should run on as many modern loaders as possible without paying for each one in maintenance. Minecraft 26.1 ships unobfuscated, so the shared code compiles straight against vanilla.

## Decision

- Build two jars: `fabric/` and `neoforge/`. Both include everything from `common/`.
- **Quilt** is supported through the Fabric jar. Quilt Loader runs Fabric mods, so the Fabric jar must only depend on Fabric Loader and the Fabric API, never on Quilt-only APIs.
- **Forge (MinecraftForge)** is not supported.

## Alternatives considered

- **A separate `forge/` module.** Rejected. Forge and NeoForge have diverged a lot, so it would mean a third copy of every platform service, event hook and mixin config for few extra players.
- **A Quilt-specific module.** Not needed, because the Fabric jar already loads on Quilt.

## Consequences

- Every service interface in `common` has exactly two implementations.
- Releases list Fabric, Quilt and NeoForge as loaders, with Quilt pointing at the Fabric file.
- Each release needs one smoke test on Quilt Loader.
