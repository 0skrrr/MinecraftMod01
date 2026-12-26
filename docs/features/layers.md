# Layers

Every layer is a dimension of its own, named `backrooms:layer_<number>` and mapped 1:1 onto the Overworld. A layer's dimension is created when a player first enters it, so there is no list of layers and no deepest one. Every layer is filled with [hallways](hallways.md) and contains copies of the Overworld's [structures](copies.md).

The choice to create dimensions at runtime is explained in [decision 0003](../decisions/0003-dimensions-at-runtime.md).

## The life of a layer

| Moment | What happens |
|---|---|
| A rift to layer 7 appears | Nothing. The rift only stores the number |
| A player passes the rift, or takes a [passage](hallways.md#passages) | `Layers.getOrLoad` creates `backrooms:layer_7`, or opens it again if it was saved before |
| A player logs in inside layer 7 | `PrepareSpawnTaskMixin` loads the layer before Minecraft looks for it. Otherwise the player would be moved to the Overworld |
| The last player leaves | Minecraft unloads and saves the chunks as usual, spread over several ticks |
| 5 seconds after the last chunk is gone | `Layers.tick` saves what is left, closes the dimension and forgets it |

A layer without players is not just idle, it isn't in memory at all. What remains is its folder in the world save, `dimensions/backrooms/layer_7`, which holds its chunks, entities and rifts.

## How it is built

| Part | Job |
|---|---|
| `LayerKeys` | Turns a layer number into a dimension name and back |
| `Layers` | The entry point: find a layer, load it, unload abandoned ones |
| `LayerLoader` | Creates and closes the actual dimension, with a hallway generator for its number |
| `LayerTravel` | Moves a player to another layer or to the Overworld's surface. Rifts and passages both use it |
| `OverworldArrival` | Finds a safe spot on the Overworld's surface |
| `ILevelEventsHelper` | Tells other mods that a dimension was loaded or unloaded, with each loader's own events |
| `WorldStability` | Decides which content may not trigger the "Experimental Settings" warning |

`LayerLoader.create` passes the same arguments as vanilla's `MinecraftServer.createLevels` does for the Nether and the End. Compare the two when updating Minecraft.

### Why it is built this way

- **Layers load at two moments only: travelling there and logging in.** Creating them inside `MinecraftServer.getLevel` would catch every case, but Minecraft also calls that while it loops over all dimensions, and adding one in the middle of the loop crashes the server.
- **Unloading happens after the server tick,** for the same reason.
- **A layer unloads only when Minecraft has no work left for it.** `ChunkMap.hasWork` is the check vanilla uses before it shuts a server down. It covers unsaved chunks, so closing never waits for a large save. It also covers force-loaded chunks, so `/forceload` keeps a layer in memory as it should.
- **A layer never unloads while saving is turned off** with `/save-off`, because its changes would be lost.
- **NeoForge keeps its own copy of the dimension list.** `markWorldsDirty` refreshes it after every change.
- **Chunk tickets are activated by hand.** Vanilla does this for all dimensions at startup, which is too early for a layer.

### The experimental warning

Minecraft warns about "Experimental Settings" when any entry in any of its registries comes from something other than vanilla. This mod used to trigger that in two ways: with a dimension listed in a data file, and with its own dimension type and biome.

The listed dimension is gone, because layers are created at runtime. For the other two, `MappedRegistryMixin` registers everything in the `backrooms` namespace as stable. Nothing else is trusted, so a world that also has another mod's dimension or a custom data pack still warns. The marker of the [world type](world-type.md) counts as own content too. The one gap is a data pack that replaces the mod's own files, which doesn't cause a warning.

NeoForge splits `MappedRegistry.register` into two methods, and only the second one reads the stability. The mixin therefore targets `register*`, which means every method with that name. Plain `register` would only look at the first one and crash NeoForge at startup.

## Light, sky and fog

| File in `common/src/main/resources/data/backrooms/` | Purpose |
|---|---|
| `dimension_type/void.json` | Height, light, sky, clocks, and no beds or respawn anchors |
| `worldgen/biome/void.json` | Sky and fog colour, and the lack of mobs and features |

- **Its own biome.** Biome attributes override dimension attributes, and vanilla's `minecraft:the_void` sets a blue sky colour. Minecraft also mixes that colour into the fog, so with the vanilla biome the dark looks navy instead of black.
- **A real 1:1 mapping.** `min_y` (-64), `height` (384) and `coordinate_scale` (1.0) match the Overworld exactly.
- **Dark and silent.** No skylight, no ambient light, no skybox, fixed time and no music. The only light comes from the torches in the hallways. A layer can lose this and guess something else, see [DNA for world rules](dna-world-rules.md).

Both files were based on vanilla's own from the 26.1 jar. `dimension_type/void.json` exists once for each Minecraft version, because 26.3 added straw beds with a rule of their own. In 26.1 most of a dimension type's look lives in the `attributes` map, while day and night cycles come from `default_clock` and `timelines`. Compare them again when updating Minecraft.

## Trying it out

In a world with cheats on, place a rift to the layer you want and fall into it:

```
/backrooms rift place floor ~ ~ ~ x 3 7
```

`/execute in backrooms:layer_7` works only while that layer is loaded, because commands don't create layers.

## Known limits

- Parts of a layer that were visited before hallways existed stay empty, because Minecraft never generates a saved chunk again.
- A flying ender pearl is lost if its owner logs out while the pearl is in one layer and the owner is somewhere else.
- Every layer a player has visited keeps its folder in the world save. Nothing deletes old layers.
- The old `backrooms:void` dimension no longer exists. Anything built there in an early test world stays on disk but can't be reached.
