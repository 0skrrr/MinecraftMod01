# Backrooms

An endlessly recursive Backrooms mod for Minecraft 26.1, 26.3 and 26.4, on Fabric, Quilt and NeoForge.

Under your world there is another world, and under that one another, without end. Every layer has its own hallways, and it copies villages, monuments and the things players built from the layer above. Every copy is damaged, and something that never saw the original fills in the gaps. One layer down, a door is slightly wrong. Three hundred layers down, nothing works the way you know it.

The mood is inspired by Kane Pixels' Backrooms, but the hallways are not yellow offices. They are made of Minecraft's own architecture, starting with the corridors of the woodland mansion.

> **This is an early test version.** Back up your world before you add it.

## What is in it

- **Rifts.** Seams between two blocks, one pixel wide. They open anywhere one fits: under the open sky, in caves, in buildings and under water. Touch one from any side and you are in the Backrooms at the same coordinates. Most lead to layers 1 to 10, a few to layer 300 or deeper, and you can't tell which. They work both ways, so the other end takes you back.
- **Endless layers.** Every layer is a dimension of its own, made when someone first enters it. Some staircases lead one layer up or down, and some shafts drop you several layers at once. Going up from layer 1 brings you home.
- **Copies.** A layer copies structures, player builds and the mobs that live in both from the layer above. Even a single torch you placed counts. It takes its copy when someone first visits the place and never updates it.
- **Wear.** The deeper you go, the flatter the land and buildings get, and the more blocks have moved, turned or look crooked. By layer 300 the land under a village is nearly flat.
- **Giant and tiny mobs.** Mobs grow as often as they shrink. In layer 1 they are half to double their usual size, in layer 300 they can be 16 times smaller or larger.
- **Mutations.** Each layer forgets about 1% of everything and guesses what was there. That changes textures, recipes, sounds and lamps, how blocks, fire and water behave, how mobs look and act, what villagers trade, and even gravity and hunger.
- **Things keep their layer's rules.** A block from layer 31 still works like a layer 31 block when you carry it home.
- **Hybrids.** Craft with items from different layers and you get a mix of both. The same ingredients always give the same hybrid.
- **Inventions.** Layers make up blocks, items and creatures that never existed. The deeper you go, the more there are.

[The mod description](docs/mod-description.md) has the whole idea, including parts that aren't built yet. [The feature docs](docs/features) explain how each part works.

## Install

1. Download the file for your loader and your Minecraft version from the [releases page](https://github.com/0skrrr/backrooms-releases/releases).
2. Put it in the `mods` folder of your Minecraft installation.
3. On Fabric and Quilt, also add the [Fabric API](https://modrinth.com/mod/fabric-api).

The Minecraft version is in the file name, for example `backrooms-fabric-26.3-….jar`. The Fabric file is also the one for Quilt, but nobody has tested it there yet.

| Minecraft | Fabric Loader | NeoForge |
|---|---|---|
| 26.1 | 0.18.4 or newer | 26.1.0.1-beta or newer |
| 26.3 | 0.20.1 or newer | 26.3.0.119 or newer |
| 26.4 | 0.20.1 or newer | 26.4.0.34-beta or newer |

The mod needs Java 25. To play on a server, install the same version of the mod on the server and on every player's game.

**Flickering lights:** some lamps flicker. Turn on **Steady Lamps** in Minecraft's accessibility settings to stop that.

**Shader packs:** changed blocks also show with Sodium. With Iris, the lamp colours show in shader packs too, but packs with strongly coloured torches mix in their own colour.

## Start a world

The Backrooms are only in worlds you choose them for. When you create a world, set **World Type** to **Backrooms** on the World tab. The land is the same as in a Default world.

On a server, put this in `server.properties` before the world is created:

```
level-type=backrooms\:backrooms
```

A world from an older version of the mod keeps its Backrooms if it already has a rift in the Overworld. In any other world, an operator can turn them on by placing a rift with the command below. [The world type docs](docs/features/world-type.md) have the details.

## Try it quickly

Rifts are rare, so with cheats on you can open one yourself. This one goes into the floor where you stand, is 5 blocks long and leads to layer 1:

```
/backrooms rift place floor ~ ~ ~ x 5 1
```

Change the last number to go deeper, or leave it out to be surprised. `/backrooms rift locate` finds the closest rift that is already open. `/backrooms inventions 300` lists what layer 300 has invented.

## Build it yourself

You need JDK 25. If it is missing, Gradle tries to download it.

```bash
./gradlew build
```

This builds for Minecraft 26.3. For another version, add it to the command, for example `./gradlew build -Pminecraft=26.4`. The files end up in `fabric/build/libs` and `neoforge/build/libs`. To start the game with the mod, run `./gradlew :fabric:runClient` or `./gradlew :neoforge:runClient`. The [development guide](docs/development.md) covers the project layout, the Minecraft versions and tests, and [AGENTS.md](AGENTS.md) has the rules for contributing.

## Licence

[CC0 1.0](LICENSE). The mod contains no Minecraft textures or code. It makes its mutations while you play, from your own copy of the game.

Backrooms is not made by, or connected to, Mojang, Microsoft or Kane Pixels.
