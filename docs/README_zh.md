# Lotus-Clock-HUD

[English](README.md) | **简体中文** | [繁體中文](README_zh_Hant.md)

一个多平台（Fabric、Forge、NeoForge）、跨版本的纯客户端 Minecraft 时钟 HUD 模组。

## 构建

### 先决条件

- **JDK 25**（项目通过 Gradle Java Toolchain 指定 Java 25；CI 环境使用 BellSoft Liberica JDK 25）
- **Gradle**：使用仓库内置的 Gradle Wrapper（Linux/macOS 使用 `./gradlew`，Windows 使用 `gradlew.bat`；对应 Gradle 9.9.4）
- **网络环境**：首次构建需联网下载 Gradle、Minecraft 及各加载器依赖

### 构建命令

#### 构建所有平台

```bash
# Linux / macOS
./gradlew build

# Windows
.\gradlew.bat build
```

#### 构建指定平台

```bash
./gradlew :fabric:build
./gradlew :forge:build
./gradlew :neoforge:build
```

<!--
#### 指定目标 Minecraft 版本

`target.version` 例如 `26.1`、`26.2`、`26.3`、`26.4`（`gradle.properties` 中默认为 `26.3`）：

```bash
./gradlew build -Ptarget.version=26.2
```
-->

### 产物位置

构建完成后，各平台模组主 JAR 文件（不包含 `*-sources.jar`）位于：

- **Fabric**：`fabric/build/libs/lotusclockhud-fabric-<version>.jar`
- **Forge**：`forge/build/libs/lotusclockhud-forge-<version>.jar`
- **NeoForge**：`neoforge/build/libs/lotusclockhud-neoforge-<version>.jar`

本地构建的 `<version>` 格式为 `<yy>-SNAPSHOT`（例如 `26-SNAPSHOT`）。

## 致谢与声明

本项目基于并参考了以下第三方项目（详见 [NOTICE](../NOTICE)）：

- **ClockHUD-Legacy**（MIT 许可证）— Copyright (c) 2017 Sam Beckmann (qkninja)：参考了时钟纹理（`gui_clock.png`）与 HUD 布局设计。
- **ClockHUD-Fabric**（WTFPL 许可证）— Zapic (KawaiiZapic)：参考了 Fabric 移植结构与配置设计。
- **Twelve-Idea-Clock-HUD**（AGPL-3.0-or-later 许可证）— Copyright (C) 2026 Twelve Idea：参考了轨道点位常量与天数提示窗口设计。

## 许可证

本项目采用 **GNU 宽通用公共许可证第 3 版或更高版本（LGPL-3.0-or-later）** 开源，完整条款请参阅 [LICENSE](../LICENSE)。
