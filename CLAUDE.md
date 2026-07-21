# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this is

MarMod is a Minecraft mod ("Marko's minecraft mod") built with the **Fabric** modding toolchain. It targets **Minecraft 1.21.4**, **Java 21**, Fabric Loom 1.11.4, and Gradle 9.0.0. The current gameplay feature is a set of pickaxe enhancements applied whenever a player breaks a block with any pickaxe.

## Commands

Use the Gradle wrapper (`./gradlew`) — do not assume a system Gradle install.

- **Build the mod jar**: `./gradlew build` — output lands in `build/libs/` (`marmod-<version>.jar`).
- **Run all tests**: `./gradlew test`
- **Run a single test class**: `./gradlew test --tests "com.example.MarModTest"`
- **Run a single test method**: `./gradlew test --tests "com.example.MarModTest.testModId"`
- **Launch a dev client**: `./gradlew runClient` — starts Minecraft with the mod loaded (Loom generates these run tasks).
- **Launch a dev server**: `./gradlew runServer`
- **Decompile/attach Minecraft sources** (for reading vanilla code): `./gradlew genSources`
- **Clean**: `./gradlew clean`

Note: the test class is `com.example.MarModTest` but it lives in the file `src/test/java/com/example/MainTest.java` — the `--tests` filter matches the **class** name, not the filename.

## Versions live in gradle.properties

Minecraft, Yarn mappings, Fabric Loader, and Fabric API versions are all defined in `gradle.properties` and referenced from `build.gradle` and `fabric.mod.json` (via `processResources` token expansion). Change versions there, not inline. Bumping Minecraft usually means bumping `minecraft_version`, `yarn_mappings`, and `fabric_version` together (see https://fabricmc.net/develop).

## Architecture

**Two entrypoints, declared in `src/main/resources/fabric.mod.json`:**
- `com.example.MarMod` (`main`) — `ModInitializer`, runs on both client and dedicated server. This is where gameplay logic is registered.
- `com.example.MarModClient` (`client`) — `ClientModInitializer`, client-only. Currently just logs; reserved for client-side concerns (rendering, tooltips, HUD).

**Event-driven feature registration.** `MarMod.onInitialize()` registers callbacks rather than subclassing game objects. The pickaxe feature hooks `PlayerBlockBreakEvents.AFTER` (from Fabric API): after any block break, it checks whether the main-hand item is a `PickaxeItem` and, if so, rolls for three independent effects — bonus stone drops (~30% on stone-family blocks), auto-smelt (~50% on iron/gold/copper ore, spawning the smelted ingot), and recursive vein-mining (~20%, diamond/netherite pickaxe only, depth-capped). New gameplay features should follow this pattern: register an event/callback in `onInitialize()` and keep the handler logic in private methods.

**Server-authoritative guard.** World-mutating handlers early-return on `world.isClient` so effects only run server-side (`handleEnhancedPickaxeBreak`, `handleVeinMining`). Preserve this guard in any new block/entity-mutating code. Player feedback uses `ServerPlayerEntity.sendMessage(..., true)` to write to the action bar.

**Mixins are wired but unused.** `src/main/resources/marmod.mixins.json` (package `com.example.mixin`) is registered in `fabric.mod.json` but contains no mixins yet. Add mixin classes under `com.example.mixin` and list them in that JSON when you need to patch vanilla behavior directly.

**Split environment source sets.** `build.gradle` calls `loom.splitEnvironmentSourceSets()` and declares both `main` and `client` source sets for the mod. The convention is client-only code under `src/client/java`; note the current `MarModClient` lives under `src/main/java` instead, so `src/client/` does not exist yet — create it if you add genuinely client-only code.

## Conventions

- Source files use **tabs** for indentation (see `MarMod.java`). Match the surrounding file.
- The `com.example` package / `com.example` maven group and the placeholder `authors`/`contact` fields in `fabric.mod.json` are unchanged example-mod defaults.
