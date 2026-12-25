# Backrooms

An endlessly recursive Backrooms mod for Minecraft 26.1, on Fabric, Quilt and NeoForge.

Under your world there is another world, and under that one another, without end. Every layer has its own hallways, and it copies villages, monuments and the things players built from the layer above. Every copy is damaged, and something that never saw the original fills in the gaps. One layer down, a door is slightly wrong. Three hundred layers down, nothing works the way you know it.

The mood is inspired by Kane Pixels' Backrooms, but the hallways are not yellow offices. They are made of Minecraft's own architecture, starting with the corridors of the woodland mansion.

> **This is an early test version.** Back up your world before you add it.

## What is in it

- **Rifts.** Thin seams between two blocks, in caves and other enclosed places, also under water. Touch one in a wall or fall into one in a floor, and you are in the Backrooms at the same coordinates. Most lead to layers 1 to 10, a few to layer 300 or deeper, and you can't tell which. They only work one way.
- **Endless layers.** Every layer is a dimension of its own, made when someone first enters it. Some staircases lead one layer up or down, and some shafts drop you several layers at once. Going up from layer 1 brings you home.
- **Copies.** A layer copies structures, player builds and the mobs that live in them from the layer above. Even a single torch you placed counts. It takes its copy when someone first visits the place and never updates it.
- **Mutations.** Each layer forgets about 1% of everything and guesses what was there. That changes textures, recipes, sounds and lamps, how blocks, fire and water behave, how mobs look and act, what villagers trade, and even gravity and hunger.
- **Things keep their layer's rules.** A block from layer 31 still works like a layer 31 block when you carry it home.
- **Hybrids.** Craft with items from different layers and you get a mix of both. The same ingredients always give the same hybrid.
- **Inventions.** Layers make up blocks, items and creatures that never existed. The deeper you go, the more there are.

[The mod description](docs/mod-description.md) has the whole idea, including parts that aren't built yet. [The feature docs](docs/features) explain how each part works.

## Install

1. Download the file for your loader from the [releases page](https://github.com/0skrrr/backrooms-releases/releases).
2. Put it in the `mods` folder of your Minecraft installation.
3. On Fabric and Quilt, also add the [Fabric API](https://modrinth.com/mod/fabric-api).

| Loader | File |
|---|---|
| Fabric 0.18.4 or newer, Quilt (not tested yet) | `backrooms-fabric-….jar` |
| NeoForge 26.1.0.1-beta or newer | `backrooms-neoforge-….jar` |

The mod needs Minecraft 26.1 and Java 25. To play on a server, install it on the server and on every player's game.

**Flickering lights:** some lamps flicker. Turn on **Steady Lamps** in Minecraft's accessibility settings to stop that.

**Shader packs:** changed blocks also show with Sodium. With Iris, the lamp colours show in shader packs too, but packs with strongly coloured torches mix in their own colour.

## Try it quickly

Rifts are rare, so with cheats on you can open one yourself. This one goes into the floor where you stand, is 5 blocks long and leads to layer 1:

```
/backrooms rift place floor ~ ~ ~ x 5 1
```

Change the last number to go deeper, or leave it out to be surprised. `/backrooms inventions 300` lists what layer 300 has invented.

## Build it yourself

You need JDK 25. If it is missing, Gradle tries to download it.

```bash
./gradlew build
```

The files end up in `fabric/build/libs` and `neoforge/build/libs`. To start the game with the mod, run `./gradlew :fabric:runClient` or `./gradlew :neoforge:runClient`. The [development guide](docs/development.md) covers the project layout, tests and updating versions, and [AGENTS.md](AGENTS.md) has the rules for contributing.

## Licence

[CC0 1.0](LICENSE). The mod contains no Minecraft textures or code. It makes its mutations while you play, from your own copy of the game.

Backrooms is not made by, or connected to, Mojang, Microsoft or Kane Pixels.
