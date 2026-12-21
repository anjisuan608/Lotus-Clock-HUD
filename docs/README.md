<div align="center">
  <img src="../icon/icon-256x256.png" alt="Lotus-Clock-HUD" width="128" height="128" />
  <h1>Lotus Clock HUD</h1>
  <p><strong>English</strong> | <a href="README_zh.md">简体中文</a> | <a href="README_zh_Hant.md">繁體中文</a></p>
  <p>A multi-platform (Fabric, Forge, NeoForge) and cross-version client-side Minecraft clock HUD mod.</p>
</div>

## Build

### Prerequisites

- **JDK 25** (configured via Gradle Java Toolchain; CI uses BellSoft Liberica JDK 25)
- **Gradle**: Use the included Gradle Wrapper (`./gradlew` on Linux/macOS or `gradlew.bat` on Windows; configured for Gradle 9.9.4)
- **Internet Access**: Required on the first build to download Gradle, Minecraft, and loader dependencies

### Build Commands

#### Build All Platforms

```bash
# Linux / macOS
./gradlew build

# Windows
.\gradlew.bat build
```

#### Build a Specific Platform

```bash
./gradlew :fabric:build
./gradlew :forge:build
./gradlew :neoforge:build
```

<!--
#### Specify Target Minecraft Version

For example, `target.version` can be `26.1`, `26.2`, `26.3`, `26.4` (defaults to `26.3` in `gradle.properties`):

```bash
./gradlew build -Ptarget.version=26.2
```
-->

### Build Artifacts

After building, the mod JAR files (excluding `*-sources.jar`) are located at:

- **Fabric**: `fabric/build/libs/lotusclockhud-fabric-<version>.jar`
- **Forge**: `forge/build/libs/lotusclockhud-forge-<version>.jar`
- **NeoForge**: `neoforge/build/libs/lotusclockhud-neoforge-<version>.jar`

Local builds use `<yy>-SNAPSHOT` as `<version>` (e.g., `26-SNAPSHOT`).

## Acknowledgments

This project is based on and references the following third-party works (see [NOTICE](../NOTICE) for details):

- **[ClockHUD](https://github.com/samvbeckmann/ClockHUD)** (MIT License) — Copyright (c) 2017 Sam Beckmann (samvbeckmann): Referenced for clock texture (`gui_clock.png`) and HUD layout.
- **[Clock Hud Renew](https://github.com/KawaiiZapic/ClockHUD)** (WTFPL) — Zapic (KawaiiZapic): Referenced for Fabric port structure and configuration design.
- **Twelve-Idea-Clock-HUD** (AGPL-3.0-or-later) — Copyright (C) 2026 Twelve Idea: Referenced for track dot positioning constants and day-count announcement window design.

## License

- **Source Code**: Licensed under the **GNU Lesser General Public License v3.0 or later (LGPL-3.0-or-later)**. See [LICENSE](../LICENSE) for the full text.
- **Documentation**: Licensed under the [Creative Commons Attribution-ShareAlike 4.0 International License (CC BY-SA 4.0)](https://creativecommons.org/licenses/by-sa/4.0/).
- **Images & Visual Assets** (excluding third-party works): Licensed under the [Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International License (CC BY-NC-SA 4.0)](https://creativecommons.org/licenses/by-nc-sa/4.0/).
