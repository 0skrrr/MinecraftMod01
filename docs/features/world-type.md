# World type

A world has the Backrooms only if the player chose them. In the world creation screen, that is **World Type: Backrooms** on the World tab. Every other type gives a world without them, and Default stays the type that is selected at first.

A Backrooms world has the same land, caves and structures as a Default world with the same seed. The difference is that rifts open in it.

| World | Do rifts open on their own? |
|---|---|
| Created with the type Backrooms | Yes |
| Created with any other type | No |
| Older than this feature, with at least one rift in the Overworld | Yes, it goes on as before |
| Older than this feature, without a rift | No |

An operator can bring the Backrooms to any world by placing a rift in the Overworld with [`/backrooms rift place`](rifts.md#placing-one-by-hand). From then on, rifts also open there on their own.

On a server, set the type in `server.properties` before the world is created:

```
level-type=backrooms\:backrooms
```

## How it is built

| Part | Job |
|---|---|
| `data/backrooms/worldgen/world_preset/backrooms.json` | The world type: Minecraft's `normal` preset plus the marker |
| `data/minecraft/tags/worldgen/world_preset/normal.json` | Adds the type to the button in the creation screen |
| `BackroomsWorldType` | Knows the marker and answers whether a world was created with this type |
| `RiftSpawner` | Opens rifts in the Overworld only if the world has the marker or already has a rift |
| `MinecraftServerMixin` | Stops Minecraft from running the marker as a dimension |
| `WorldPresetsMixin` | Makes "Re-Create" select Backrooms again. Minecraft guesses the type from the terrain and would pick Default, which drops the marker |

### Why it is built this way

- **Only the rifts are switched off.** Everything else in the mod happens in layers or to things that came out of one, and rifts are the only way in.
- **Minecraft doesn't save which type a world has.** It saves only the list of dimensions, so the type needs something in that list to be recognised by. The choice is explained in [decision 0027](../decisions/0027-the-world-type-is-a-marker-dimension.md).
- **Placed blocks are tracked in every world.** They are a few invisible notes in the chunks. Without them, a world that gets its first rift by command would have layers without the player's builds.

`backrooms.json` repeats the Overworld, Nether and End from Minecraft's `normal.json`. A test compares them, so the build fails if a new Minecraft version changes them.

## Known limits

- The type always has normal terrain. For Superflat, Large Biomes or Amplified with the Backrooms, place the first rift by command.
- If the mod is removed, the world still opens. Minecraft then shows the marker as an empty dimension called `backrooms:backrooms`.
