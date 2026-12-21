<div align="center">
  <img src="../icon/icon-256x256.png" alt="Lotus-Clock-HUD" width="128" height="128" />
  <h1>Lotus Clock HUD</h1>
  <p><a href="README.md">English</a> | <a href="README_zh.md">简体中文</a> | <strong>繁體中文</strong></p>
  <p>一個多平台（Fabric、Forge、NeoForge）、跨版本的純用戶端 Minecraft 時鐘 HUD 模組。</p>
</div>

## 建置

### 先決條件

- **JDK 25**（專案透過 Gradle Java Toolchain 指定 Java 25；CI 環境使用 BellSoft Liberica JDK 25）
- **Gradle**：使用儲存庫內建的 Gradle Wrapper（Linux/macOS 使用 `./gradlew`，Windows 使用 `gradlew.bat`；對應 Gradle 9.9.4）
- **網路環境**：首次建置需連線下載 Gradle、Minecraft 及各載入器相依套件

### 建置指令

#### 建置所有平台

```bash
# Linux / macOS
./gradlew build

# Windows
.\gradlew.bat build
```

#### 建置指定平台

```bash
./gradlew :fabric:build
./gradlew :forge:build
./gradlew :neoforge:build
```

<!--
#### 指定目標 Minecraft 版本

`target.version` 例如 `26.1`、`26.2`、`26.3`、`26.4`（`gradle.properties` 中預設為 `26.3`）：

```bash
./gradlew build -Ptarget.version=26.2
```
-->

### 產物位置

建置完成後，各平台模組主 JAR 檔案（不包含 `*-sources.jar`）位於：

- **Fabric**：`fabric/build/libs/lotusclockhud-fabric-<version>.jar`
- **Forge**：`forge/build/libs/lotusclockhud-forge-<version>.jar`
- **NeoForge**：`neoforge/build/libs/lotusclockhud-neoforge-<version>.jar`

本地建置的 `<version>` 格式為 `<yy>-SNAPSHOT`（例如 `26-SNAPSHOT`）。

## 致謝與聲明

本專案基於並參考了以下第三方專案（詳見 [NOTICE](../NOTICE)）：

- **[ClockHUD](https://github.com/samvbeckmann/ClockHUD)**（MIT 授權條款）— Copyright (c) 2017 Sam Beckmann (samvbeckmann)：參考了時鐘紋理（`gui_clock.png`）與 HUD 版面設計。
- **[Clock Hud Renew](https://github.com/KawaiiZapic/ClockHUD)**（WTFPL 授權條款）— Zapic (KawaiiZapic)：參考了 Fabric 移植結構與設定設計。
- **Twelve-Idea-Clock-HUD**（AGPL-3.0-or-later 授權條款）— Copyright (C) 2026 Twelve Idea：參考了軌道點位常數與天數提示視窗設計。

## 授權條款

- **原始碼**：依據 **GNU 寬通用公共授權條款第 3 版或更高版本（LGPL-3.0-or-later）** 授權，完整條款請參閱 [LICENSE](../LICENSE)。
- **文件**：依據 [創用 CC 姓名標示-相同方式分享 4.0 國際授權條款（CC BY-SA 4.0）](https://creativecommons.org/licenses/by-sa/4.0/) 授權。
- **圖片資源**（不含源自第三方專案的作品）：依據 [創用 CC 姓名標示-非商業性-相同方式分享 4.0 國際授權條款（CC BY-NC-SA 4.0）](https://creativecommons.org/licenses/by-nc-sa/4.0/) 授權。
