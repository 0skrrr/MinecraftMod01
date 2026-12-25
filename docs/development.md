# Development guide

## Requirements

- JDK 25. Gradle downloads it through the toolchain resolver if it's missing.
- IntelliJ IDEA is recommended. Eclipse is not supported by the multiloader build tools.

## Project layout

```
common/     Shared code and resources: almost the whole mod lives here
fabric/     Fabric entry points and platform services (this jar also runs on Quilt)
neoforge/   NeoForge entry points, platform services and datagen
versions/   One file for each supported Minecraft version, with the libraries that fit it
buildSrc/   Shared Gradle convention plugins (multiloader-common, multiloader-loader)
docs/       Feature docs (docs/features) and architecture decisions (docs/decisions)
```

`common` compiles against vanilla only. Anything that needs a loader API goes through a service interface in `dev.oskrrr.backrooms.shared.services.types`. Each loader implements the interface and registers its implementation in `META-INF/services/<interface name>`, and `Services` loads it with Java's `ServiceLoader`.

Inside `common`, code is grouped by feature under `dev.oskrrr.backrooms.features.<feature>`. Shared code goes under `dev.oskrrr.backrooms.shared`.

## Minecraft versions

One source tree builds a jar for each supported Minecraft version ([decision 0026](decisions/0026-one-source-tree-for-several-minecraft-versions.md)). Gradle builds for one version at a time. The default is `minecraft` in `gradle.properties`, and any command takes another one:

```bash
./gradlew build -Pminecraft=26.1
```

CI builds and tests all of them. The jars have the Minecraft version in their name.

Almost all code is the same for every version. What isn't lives next to `src/main`, in folders that are named after the versions they fit:

```
common/src/minecraft-26.1/           only 26.1
common/src/minecraft-26.1-to-26.3/   26.1 and 26.3
common/src/minecraft-26.3/           only 26.3
common/src/minecraft-26.3-to-26.4/   26.3 and 26.4
common/src/minecraft-26.4/           only 26.4
```

Each folder can hold `java`, `resources` and `test`. `fabric` and `neoforge` have the same folders where they need them. `minecraft_folders` in `versions/<version>.properties` lists the folders that belong to a version.

- **Keep these classes small.** `src/main` can't look at the version, so it calls a class that exists once for every version, such as `WorldFacts` or `Moves` in `shared/game`. Put only the call to Minecraft there, and leave the decisions in `src/main`.
- **A mixin goes there when its target has another shape.** If a method only has a new name, list both names in `method` and keep one mixin.
- **A changed file has to be changed in every folder that has it.**
- **A file that fits two versions exists once,** in the folder that names both. Split it when a new version needs something else.

To add a version:

1. Add `versions/<version>.properties`, with the folders of the version before it.
2. Build, and work through the errors. Move a class that no longer fits into folders of its own.
3. Start a server and a client on both loaders, because the build doesn't check mixins.
4. Add the version to the matrix in `.github/workflows/build.yml`.

## Common commands

```bash
./gradlew build
```

```bash
./gradlew :fabric:runClient
```

```bash
./gradlew :neoforge:runClient
```

```bash
./gradlew :neoforge:runData
```

`runData` writes generated resources to `common/src/generated/resources`.

## Tests

Logic that doesn't need a running game has JUnit tests in `common/src/test`. `./gradlew build` runs them, and this runs only them:

```bash
./gradlew :common:test
```

Tests that touch Minecraft registries have to call `SharedConstants.tryDetectVersion()` and `Bootstrap.bootStrap()` first.

## Mixins

Mixins live in `dev.oskrrr.backrooms.mixin.<feature>` and are listed in `common/src/main/resources/backrooms.mixins.json`, which both loaders use. They can't live inside the feature packages, because the mixin library blocks normal access to every class in the package it is given. When a method calls the same target more than once, don't select it by number alone: NeoForge recompiles the game, so the order can differ from Fabric. NeoForge can also add an overload of a method and move its code there, as it does with `BucketItem.emptyContents`. A plain method name in `method` matches only the first overload, so write `emptyContents*` to search all of them. The build doesn't apply mixins, so start a server and a client on both loaders after changing one.

An accessor can compile and start with the wrong type inside the angle brackets of a list or map, because Java forgets that type. It crashes only when the value is used, so compare it with the field in every Minecraft version.

## Updating versions

Versions that belong to a Minecraft version are set in `versions/<version>.properties`. Loom and ModDevGradle are the same for all and are set in the root `build.gradle`:

| What | Where to find new versions |
|---|---|
| Fabric Loader and Fabric API | https://fabricmc.net/develop/ |
| Fabric Loom | https://fabricmc.net/develop/ |
| NeoForge | https://projects.neoforged.net/neoforged/neoforge |
| NeoForm (`neo_form_version`, used by `common`) | https://projects.neoforged.net/neoforged/neoform |
| ModDevGradle | https://projects.neoforged.net/neoforged/moddevgradle |

If you add a property to `gradle.properties` that metadata files need, also add it to the `expandProps` map in `buildSrc/src/main/groovy/multiloader-common.gradle`.

## Access wideners and transformers

- Fabric: put `common/src/main/resources/backrooms.accesswidener` in place and Loom picks it up.
- NeoForge: put `common/src/main/resources/META-INF/accesstransformer.cfg` in place and both `common` and `neoforge` pick it up.

## Translations

Minecraft loads in-game text from `assets/backrooms/lang/<locale>.json`, for example `en_us.json`. Those files are the project's translation files. They stand in for the `locales/en.json` that AGENTS.md describes, because the game can't read text from anywhere else.
