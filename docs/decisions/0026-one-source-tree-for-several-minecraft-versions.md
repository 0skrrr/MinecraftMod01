# 0026 — One source tree for several Minecraft versions

**Status: accepted for Minecraft 26.1 and 26.3 (issue #75).**

## Context

Oskar wants the mod on newer Minecraft versions, 26.3 first. Players on 26.1 should keep getting updates.

Between 26.1 and 26.3, Mojang moved the graphics code to new packages, changed how creatures and falling blocks are drawn, renamed words in loot tables and trades, and gave many methods other arguments. Of the mod's roughly 500 classes, 36 need a different one for each version. The other code is shared. One jar can't run on both versions, because the names in the compiled code differ.

## Decision

- **All versions live on `main`.** A file in `versions/` holds the libraries for each one, and `-Pminecraft=` picks which one Gradle builds. The default is 26.3.
- **Different code goes into folders for each version,** `src/minecraft-26.1` and `src/minecraft-26.3`. They hold the same class names with the same methods, and Gradle adds one of the folders to `src/main`.
- **The version folders only translate.** They hold the calls to Minecraft and the mixins whose target changed. Rules and numbers of the mod stay in `src/main`, so a feature is written once.
- **CI builds and tests every version** on each pull request.
- **Each Minecraft version gets its own jars,** with the version in the file name.

Loom 1.20 and Gradle 9.9 replace Loom 1.15 and Gradle 9.2, because the old Loom can't read the libraries of the newest Minecraft versions.

## Alternatives considered

- **A branch for each version.** Every fix would have to be copied by hand, and the branches would drift apart.
- **A preprocessor such as Stonecutter.** It switches lines on and off with special comments. The project has no comments in code, and a mixin that is half commented out is hard to read.
- **Only the newest version.** Least work, but it leaves the players on 26.1 behind.
- **Reflection in one jar.** Mixins need the exact names, so it wouldn't work for the parts that differ the most.

## Consequences

- A change in a version folder has to be made in all of them. The build of the other version fails if a class or method is missing.
- A mixin that doesn't fit doesn't fail the build. After a change to one, start a server and a client on each version.
- Every version costs another CI run and another pair of jars in a release.
- To drop a version, delete its folders and its file in `versions/`.
- A world saved on 26.1 and opened on 26.3 goes through Minecraft's own upgrade. Nobody has tested that with a world that has layers.
