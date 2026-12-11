# Hotbar Heads

[![License: PolyForm Strict](https://img.shields.io/badge/License-PolyForm%20Strict%201.0.0-orange.svg)](LICENSE)

Your face, right where you look. Hotbar Heads is a lightweight, client-side Fabric mod that shows your current player-skin head above the XP level, with your name underneath, so your HUD feels like yours. Resize it, move it, hide the name or add a hat layer from the in-game settings, with no server install needed.

**Developer:** Tasfiq  
**Version:** 1.1.8  
**Mod ID:** `hotbar_heads`  
**License:** [PolyForm Strict 1.0.0](LICENSE)  
**Repository:** https://github.com/TasfiqSami/Hotbar-Heads

## Features

- Displays your current Minecraft skin head above the XP-level text.
- Optionally displays your in-game name directly below the head.
- Optional skin hat/outer layer and name background.
- Hotkey (default `H`, rebindable under Controls) that opens the settings screen in-game, with or without Mod Menu.
- Optional "3D head": your head drawn as a small rotated 3D model. The outer skin layer (hair, hats, accessories) becomes real blocks that stand out from the head. It is rendered from your live skin pixels; the idea is inspired by the 3D Skin Layers mod, but no code is shared. If the skin cannot be read it falls back to a flat head.
- Optional "Head beside name" layout: the head sits to the left of your name on one row.
- Configurable head size, head-to-name spacing, and vertical position.
- Responsive positioning based on the current GUI-scaled screen dimensions.
- Long names are shortened to fit the available HUD width.
- Reads the active player skin during HUD rendering; it does not replace, register, or modify skin textures.
- Settings screen is available through Mod Menu.
- Client-side only. Nothing needs to be installed on a multiplayer server.

## Compatibility

Each Minecraft version has its own build target. Install only the JAR matching your exact Minecraft version.

| Minecraft | Build JDK | Fabric Loader | Fabric API | Mod Menu |
|---|---:|---|---|---|
| 26.3 | 25+ | 0.20.1+ | 0.168.0+26.3 | 21.0.2 (optional) |
| 26.2 | 25+ | 0.19.3+ | 0.161.0+26.2 | 20.0.4 (optional) |
| 26.1.x | 25+ | 0.19.3+ | 0.155.3+26.1.2 | 18.0.2 (optional) |
| 1.21.11 | 21+ | 0.18.1+ | 0.141.6+1.21.11 | 17.0.1 (optional) |

Other versions are not claimed to be compatible.

## Installation

1. Install Fabric Loader for your Minecraft version.
2. Install the matching Fabric API version listed above.
3. Install the matching Mod Menu version to access the in-game settings screen. Mod Menu is optional; without it, the mod uses saved/default settings.
4. Download the JAR for your Minecraft version from the [GitHub Releases](https://github.com/TasfiqSami/Hotbar-Heads/releases) page.
5. Copy the JAR into your Minecraft instance's `mods` folder and launch the Fabric profile.

This is a client-side HUD mod. Do not install it on a dedicated server.

## Configure in-game

1. Open **Mods** from the title screen or pause menu.
2. Select **Hotbar Heads**.
3. Open **Configure**.
4. Settings save automatically to `config/hotbar-heads.properties`.

Available options:

| Setting | Function |
|---|---|
| Head | Show or hide the skin head |
| IGN | Show or hide the player name below the head |
| Hat layer | Show or hide the skin's hat/outer layer |
| Name background | Add a subtle background behind the player name |
| 3D head | Draw the head as a small rotated 3D model with a 3D outer layer (works in both layouts) |
| Head beside name | Put the head to the left of the name on one row instead of stacking them |
| Head size | Set the head size from 8 to 32 GUI pixels |
| Head/IGN gap | Adjust spacing between the head and name |
| Vertical lift | Move the complete overlay upward |
| Reset | Restore default settings |

You can also edit `config/hotbar-heads.properties` while Minecraft is closed.

## Texture safety

Hotbar Heads does not create, replace, register, or modify player skin textures. It draws the head UV regions from the skin texture Minecraft already provides. The current skin texture is resolved during HUD rendering so Minecraft skin updates are reflected.

## Build from source

Requirements: JDK 25+ for Minecraft 26.x, JDK 21+ for Minecraft 1.21.11, Gradle 9.8.2, and internet access for dependencies.

```bash
cd versions/26.3 && gradle build   # or 26.2, 26.1, 1.21.11
```

Output JARs are created under `versions/<minecraft-version>/build/libs/`.

## Contributing

Pull requests and issues are welcome. See [CONTRIBUTING.md](CONTRIBUTING.md), [CONTRIBUTORS.md](CONTRIBUTORS.md) and [SECURITY.md](SECURITY.md).

## Packages

Builds are also published as Maven packages on [GitHub Packages](https://github.com/TasfiqSami/Hotbar-Heads/packages), one artifact per Minecraft version (`com.tasfiq.hotbarheads:hotbar-heads-mc<version>`).

## License

Hotbar Heads is **source-available**, not open source, and is licensed under the [PolyForm Strict License 1.0.0](LICENSE). In short: you can read the code and use the mod for noncommercial purposes, but you may not distribute it or make changes or new works based on it. Forking on GitHub to read or to contribute is allowed (see [CONTRIBUTING.md](CONTRIBUTING.md)).
