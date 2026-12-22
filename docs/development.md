# Development guide

## Requirements

- JDK 25. Gradle downloads it through the toolchain resolver if it's missing.
- IntelliJ IDEA is recommended. Eclipse is not supported by the multiloader build tools.

## Project layout

```
common/     Shared code and resources: almost the whole mod lives here
fabric/     Fabric entry points and platform services (this jar also runs on Quilt)
neoforge/   NeoForge entry points, platform services and datagen
buildSrc/   Shared Gradle convention plugins (multiloader-common, multiloader-loader)
docs/       Feature docs (docs/features) and architecture decisions (docs/decisions)
```

`common` compiles against vanilla only. Anything that needs a loader API goes through a service interface in `dev.oskrrr.backrooms.shared.services.types`. Each loader implements the interface and registers its implementation in `META-INF/services/<interface name>`, and `Services` loads it with Java's `ServiceLoader`.

Inside `common`, code is grouped by feature under `dev.oskrrr.backrooms.features.<feature>`. Shared code goes under `dev.oskrrr.backrooms.shared`.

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

Mixins live in `dev.oskrrr.backrooms.mixin.<feature>` and are listed in `common/src/main/resources/backrooms.mixins.json`, which both loaders use. They can't live inside the feature packages, because the mixin library blocks normal access to every class in the package it is given. When a method calls the same target more than once, don't select it by number alone: NeoForge recompiles the game, so the order can differ from Fabric. NeoForge can also add an overload of a method and move its code there, as it does with `BucketItem.emptyContents`. A plain method name in `method` matches only the first overload, so write `emptyContents*` to search all of them. The build doesn't apply mixins, so start a server on both loaders after changing one.

## Updating versions

All versions are set in `gradle.properties` and the root `build.gradle`:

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
