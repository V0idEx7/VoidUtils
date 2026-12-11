# VoidUtils — Fabric 26.4

A lightweight client-side utility mod for Minecraft Java Edition 26.4.

## Features

- Toggleable HUD showing XYZ coordinates, FPS, facing direction, and dimension.
- Save a waypoint at your current position, view its distance, and clear it.
- Waypoint data persists in `.minecraft/config/voidutils.properties`.
- Configurable key mappings in Minecraft's Controls menu.
- Single-player-only flight toggle.
- Single-player-only player glow toggle.

## Default controls

| Key | Action |
| --- | --- |
| H | Toggle HUD |
| J | Save/update waypoint |
| K | Clear waypoint |
| F | Toggle flight (single-player only) |
| G | Toggle player glow (single-player only) |

## Build requirements

- Minecraft 26.4 development dependencies
- Java 25 or newer
- Gradle 9.8 or newer
- Internet connection for the first dependency download

Run `build.bat` from Windows after Java 25+ and Gradle 9.8+ are installed and available on `PATH`.
The output JAR is created in `build/libs/`.

## Install

1. Install Fabric Loader 0.20.1 or newer for Minecraft 26.4.
2. Install Fabric API for Minecraft 26.4.
3. Run `build.bat`.
4. Copy `build/libs/voidutils-1.0.0.jar` into `%appdata%\.minecraft\mods`.
5. Launch the Fabric 26.4 profile.

Flight and player glow are intentionally restricted to an integrated single-player world. These features do not bypass multiplayer server permissions or anti-cheat systems.
