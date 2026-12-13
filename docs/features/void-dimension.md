# Void dimension

`backrooms:void` is an empty dimension that the Overworld maps onto 1:1. It is the base layer the rift system teleports players into.

## Files

| File | Purpose |
|---|---|
| `common/src/main/resources/data/backrooms/dimension_type/void.json` | How the dimension behaves: height, light, sky, clocks |
| `common/src/main/resources/data/backrooms/dimension/void.json` | Which dimension type to use and how chunks generate |

Neither file needs Java. Dimensions are datapack content, so both loaders pick them up from the shared `common` resources with no registry calls.

## Why it is built this way

- **No custom registrations.** The generator is vanilla `minecraft:flat` with an empty `layers` list and the vanilla `minecraft:the_void` biome. Nothing new is added to any registry.
- **Fast.** A flat generator with no layers, features or structures does almost no work per chunk. That's as cheap as chunk generation gets in vanilla.
- **A real 1:1 mapping.** `min_y` (-64), `height` (384) and `coordinate_scale` (1.0) match the Overworld exactly, so any Overworld `(x, y, z)` is a valid position in the void.
- **Dark and silent.** No skylight, no ambient light, a black sky and fog, fixed time, and no music. Beds and respawn anchors are disabled so players can't set a spawn inside the void.

## Testing it in-game

Run a client from either loader, open a world with cheats on, then run:

```
/execute in backrooms:void run tp @s ~ ~ ~
```

You should land at the same coordinates in total darkness with nothing around you.

## Format notes for 26.1

In 26.1 most of a dimension type's look and feel lives in the `attributes` map, for example `minecraft:visual/sky_color`, while day and night cycles come from `default_clock` and `timelines`. The file was based on vanilla's own `overworld.json` from the 26.1 jar. When updating Minecraft, compare it with the new vanilla file again.
