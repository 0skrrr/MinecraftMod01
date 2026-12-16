# 0003 — Each layer is a real dimension, created at runtime

## Context

Layers go on without end, and a rift can lead to layer 300 or far deeper. Minecraft builds its dimensions from a fixed list when a world starts. Each layer needs its own blocks, entities and rules at the same coordinates as the Overworld, has to survive a restart, and must cost nothing while nobody is in it. It all has to work the same on Fabric, Quilt and NeoForge.

## Decision

- Each layer is a normal Minecraft dimension called `backrooms:layer_<number>`.
- The mod creates it in code when a player passes a rift or logs in there, and adds it to the server's list of running dimensions.
- The mod closes it again once it has no players and nothing left to save.
- The code is shared by all loaders and needs no new dependency. Only the "dimension loaded" and "dimension unloaded" events differ per loader.

## Alternatives considered

- **Listing dimensions in data files.** The list has an end, every listed layer is loaded all the time, and each one triggers the "Experimental Settings" warning.
- **A library,** such as Fantasy on Fabric or Infiniverse on NeoForge. We found none that covers both loaders on 26.1, so the mod would need two libraries with different behaviour. The part this mod needs is about a hundred lines.
- **One dimension with layers placed far apart.** Coordinates would no longer match the Overworld 1:1, the world border limits the number of layers, and rules such as gravity or light couldn't differ per layer.
- **Creating a layer whenever anything asks for it.** This would also cover commands, but Minecraft asks while it loops over its dimensions, and changing the list at that moment crashes the server.
- **Keeping visited layers loaded but paused.** Simpler, but memory use would grow with every layer visited until the server restarts.

## Consequences

- The mod reads three private fields of `MinecraftServer` and calls the constructor of `ServerLevel`. Both can change with a Minecraft update, and the build fails or the game stops at startup if they do.
- Code that keeps a reference to a layer's `ServerLevel` after its last player has left holds a closed dimension. Store the layer number and call `Layers.getOrLoad` instead.
- Layers aren't in the world's saved list of dimensions. Opening a world never builds layers that nobody is in.
- Hallways and later features only have to provide a chunk generator for a layer number. Loading and saving already work.
