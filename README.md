Independent Reimplementation of Minecraft 1.7.10 Reika mod RotaryCraft, with [newly drawn textures](https://github.com/lombinaxmasson/spinning-machines/tree/main/rotary/src/main/resources/assets/createrotary/models/block/redrawn) aligning Create series.

## Modules

- `common` — shared kinetics library (`createrotarycommon`)
- `rotary` — rotational machinery (`createrotary`, display name **Create: Spinning Machines**)
- `reactor` — reactors and heat systems (`createreactor`, display name **Mo' Spinning Machines**)

## Requirements

- Minecraft 1.21.1
- NeoForge 21.1.219 or newer
- Create 6.0.10–6.1.0 (developed against 6.0.11-320)
- Java 21

## Build

```sh
./gradlew :common:jar :rotary:jar :reactor:jar
```

The first build downloads Create, Ponder, Flywheel and Registrate from `maven.createmod.net` and `maven.ithundxr.dev`. Jars are written to each module's `build/libs/`.

`rotary` and `reactor` embed the `common` module via jarJar; install both jars together with Create and NeoForge.

## Notes

- Machine block models reference Create's block textures (`create:block/...`) at runtime. The mod jar does not bundle those textures; Create must be installed or the machines render with missing textures.
- Item icons are currently absent and render as the purple-black missing texture until they are redrawn.
- Status: early development, not actively maintained.
