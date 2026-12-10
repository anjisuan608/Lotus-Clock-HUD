# Lotus-Clock-HUD 开发指南

## 项目概述

Lotus-Clock-HUD 是一个跨平台、跨版本的 Minecraft 时间 HUD 模组，提供游戏内时间显示功能。

### 基本信息
- **模组ID**: `lotusclockhud`
- **包名**: `org.anjisuan608.clockhud`
- **作者**: anjisuan608
- **贡献者**: luosangguichen
- **许可证**: LGPLv3 及后续版本
- **gradle**: 9.9.2

### 核心特性
- **跨平台支持**: NeoForge、Fabric/Quilt、Forge
- **跨版本支持**: 同时支持 Minecraft 26.1.x 、 26.2 和 26.3 版本
- **纯客户端模组**: 仅在客户端加载，服务端安装不影响正常启动
- **LGPLv3 许可证**: 与原始 ClockHUD-Legacy/ClockHUD-Fabric 保持兼容

## 项目结构

```
Lotus-Clock-HUD/
├── common/                    # 平台无关的核心代码
│   ├── build.gradle
│   └── src/main/java/
│       └── org/anjisuan608/clockhud/
│           ├── ClockHUDMod.java          # 核心初始化逻辑
│           ├── client/
│           │   ├── ClockRenderer.java    # 时钟 HUD 渲染
│           │   ├── DayCountRenderer.java # 天数显示渲染
│           │   └── HudConfig.java        # HUD 配置
│           ├── config/
│           │   └── ModConfig.java        # 配置管理
│           └── utils/
│               └── TimeUtils.java        # 时间工具类
├── fabric/                    # Fabric 平台适配层
│   ├── build.gradle
│   └── src/main/java/
│       └── org/anjisuan608/clockhud/fabric/
│           ├── ClockHUDFabric.java       # Fabric 入口
│           └── FabricClientInit.java     # 客户端初始化
├── forge/                     # Forge 平台适配层
│   ├── build.gradle
│   └── src/main/java/
│       └── org/anjisuan608/clockhud/forge/
│           └── ClockHUDForge.java        # Forge 入口
├── neoforge/                  # NeoForge 平台适配层
│   ├── build.gradle
│   └── src/main/java/
│       └── org/anjisuan608/clockhud/neoforge/
│           └── ClockHUDNeoForge.java     # NeoForge 入口
├── gradle/
│   └── libs.versions.toml     # 版本目录（统一依赖管理）
├── build.gradle               # 根构建脚本
├── settings.gradle            # 多项目配置
├── gradle.properties          # 版本号定义
└── LICENSE                    # LGPLv3 许可证
```

## 构建系统

### 版本目录 (gradle/libs.versions.toml)

使用 Gradle 版本目录统一管理依赖版本：

```toml
[versions]
minecraft = "26.1.2"
neoForge = "21.1.x"
forge = "26.1.x"
fabricLoader = "0.16.x"
fabricApi = "0.140.x"
parchment = "2024.11.17"

[plugins]
moddevgradle = { id = "net.neoforged.moddev", version = "2.0.141" }
forgegradle = { id = "net.minecraftforge.gradle", version = "[7.0.17,8)" }
loom = { id = "net.fabricmc.fabric-loom", version = "1.15-SNAPSHOT" }

[libraries]
minecraft = { module = "net.minecraft:minecraft", version.ref = "minecraft" }
```

### 根构建脚本 (build.gradle)

```groovy
plugins {
    alias(libs.plugins.moddevgradle) apply false
    alias(libs.plugins.forgegradle) apply false
    alias(libs.plugins.loom) apply false
}

subprojects {
    apply plugin: 'java'
    
    java {
        toolchain {
            languageVersion = JavaLanguageVersion.of(21)
        }
    }
    
    repositories {
        mavenCentral()
        maven { url = 'https://maven.neoforged.net/releases' }
        maven { url = 'https://maven.minecraftforge.net/' }
        maven { url = 'https://maven.fabricmc.net/' }
    }
}
```

### settings.gradle

```groovy
pluginManagement {
    repositories {
        gradlePluginPortal()
        maven { url = 'https://maven.neoforged.net/releases' }
        maven { url = 'https://maven.minecraftforge.net/' }
        maven { url = 'https://maven.fabricmc.net/' }
    }
}

rootProject.name = 'Lotus-Clock-HUD'
include 'common', 'fabric', 'forge', 'neoforge'
```

## 跨平台实现策略

### 1. Common 模块（核心逻辑）

Common 模块包含所有平台无关的代码：

- **时钟渲染逻辑**: 计算游戏时间并准备渲染数据
- **配置管理**: 处理模组配置的读写
- **工具类**: 时间格式化、颜色处理等

关键设计原则：
- 不依赖任何平台特定 API
- 使用接口定义平台抽象层
- 通过依赖注入获取平台特定功能

### 2. 平台适配层

每个平台适配层仅包含必要的平台特定代码：

#### Fabric 适配层
```java
public class ClockHUDFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClockHUDMod.init();
        // 注册 Fabric 特定的事件监听
    }
}
```

#### Forge 适配层
```java
@Mod("lotusclockhud")
public class ClockHUDForge {
    public ClockHUDForge() {
        ClockHUDMod.init();
        // 注册 Forge 特定的事件监听
    }
}
```

#### NeoForge 适配层
```java
@Mod(value = "lotusclockhud", dist = Dist.CLIENT)
public class ClockHUDNeoForge {
    public ClockHUDNeoForge() {
        ClockHUDMod.init();
        // 注册 NeoForge 特定的事件监听
    }
}
```

### 3. 代码共享机制

参考 SereneSeasons 的构建模式：

```groovy
// fabric/build.gradle
dependencies {
    compileOnly(project(':common'))
}

tasks.withType(JavaCompile) {
    source(project(":common").sourceSets.main.allSource)
}

processResources {
    from project(":common").sourceSets.main.resources
}
```

## 跨版本支持策略

### 版本兼容性矩阵

| 平台 | 26.1.x | 26.2 | 26.3 |
|------|--------|------|------|
| NeoForge | ✓ | ✓ | ✓ |
| Fabric | ✓ | ✓ | ✓ |
| Forge | ✓ | ✓ | ✓ |

### 实现方式

1. **抽象层隔离**: 将平台特定 API 调用封装在适配层
2. **条件编译**: 使用 Gradle 构建变体处理版本差异
3. **跨版本兼容 API**: 避免引用仅存在于单一小版本的 API（如 `InputConstants.Type.KEYSYM`、`GLFW`、`RenderPipelines.GUI_TEXTURED`），统一使用跨版本通用重载

### 构建变体配置

```groovy
// gradle.properties
target.version=26.3
minecraft.26.1.version=26.1.2
minecraft.26.2.version=26.2
minecraft.26.3.version=26.3

// build.gradle
def targetMc = project.findProperty('target.version') ?: '26.3'
```

## GitHub Actions CI 与版本号规范

### CI 工作流 (`.github/workflows/build.yml`)

- **触发条件**: `push`（所有分支与 Tag）、`pull_request`
- **构建环境**: `ubuntu-latest`，JDK 25（Temurin），通过 `gradle/actions/setup-gradle@v4` 生成标准 Gradle 构建汇总（CI Summary）
- **产物上传**: 收集 `fabric`、`forge`、`neoforge` 的主模组 JAR（排除 `*-sources.jar` 与 `*-javadoc.jar`），汇总上传为 `lotusclockhud-all`，并分别上传 `lotusclockhud-fabric`、`lotusclockhud-forge`、`lotusclockhud-neoforge` 三个独立产物
- **自动发布 Release**: 推送 Tag 时自动创建 GitHub Release（标题格式 `Lotus Clock HUD - v<yy>-<去除开头 v 的 tag>`），附带 3 个平台 JAR 并使用 GitHub 自动生成的 Release Notes

### 动态版本号规则

版本号以构建年份后两位开头（如 `2026 -> 26`、`2027 -> 27`、`2028 -> 28`），中间按构建行为区分：

| 构建场景 | 版本号格式 | 示例 |
|----------|------------|------|
| 本地构建 | `<yy>-SNAPSHOT` | `26-SNAPSHOT` |
| CI Tag 构建 | `<yy>-<去除开头 v 的 tag>` | `v1.1.1` → `26-1.1.1` |
| CI Push 构建 | `<yy>-dev-<7位提交哈希>` | `26-dev-abcdefg` |
| CI PR 构建 | `<yy>-pr-<7位提交哈希>` | `26-pr-abcdefg` |

## 客户端-only 模组实现

### 关键设计

1. **模组元数据声明**: 明确标记为客户端环境
2. **服务端安全**: 服务端安装时不加载任何代码
3. **事件监听**: 仅注册客户端渲染事件

### 各平台客户端声明

#### fabric.mod.json
```json
{
  "environment": "client",
  "entrypoints": {
    "client": ["org.anjisuan608.clockhud.fabric.ClockHUDFabric"]
  }
}
```

#### neoforge.mods.toml
```toml
[[mods]]
modId = "lotusclockhud"
[[dependencies.lotusclockhud]]
modId = "neoforge"
type = "required"
```

#### Forge mods.toml
```toml
[[mods]]
modId = "lotusclockhud"
[[dependencies.lotusclockhud]]
modId = "forge"
```

## 许可证合规性

### LGPLv3 要求

1. **源代码可用性**: 所有修改后的源代码必须公开
2. **动态链接**: 允许与专有代码动态链接
3. **专利授权**: 自动授予专利使用许可
4. **商标**: 不涉及商标授权

### 第三方作品声明

本项目引用了以下第三方项目的代码或资源（详见 NOTICE 文件）：

| 项目 | 许可证 | 作者 | 引用内容 |
|------|--------|------|----------|
| ClockHUD-Legacy | MIT | Sam Beckmann | 时钟纹理设计参考 |
| ClockHUD-Fabric | WTFPL | Zapic | 时钟纹理设计参考 |
| Twelve-Idea-Clock-HUD | AGPL-3.0-or-later | Twelve Idea | 纹理资源 + 渲染算法 |

### 许可证兼容性

```
MIT (ClockHUD-Legacy)      -> LGPLv3 ✓ 兼容
WTFPL (ClockHUD-Fabric)    -> LGPLv3 ✓ 兼容
AGPL-3.0 (Twelve-Idea)     -> LGPLv3 ✓ 兼容（注意网络交互条款）
```

### 兼容性声明

本项目与以下模组保持兼容：
- **ClockHUD-Legacy**: 原始 Forge 版本（作者: Sam Beckmann / qkninja）
- **ClockHUD-Fabric**: Fabric 复刻版（作者: Zapic / KawaiiZapic）

兼容性保证：
- 使用相同的配置文件格式（可选）
- 支持相同的按键绑定（可选）
- HUD 显示位置和样式保持一致

## 开发工作流

### 环境设置

1. 克隆仓库
2. 运行 `./gradlew build` 验证构建
3. 使用 IDE 导入项目（推荐 IntelliJ IDEA）

### 构建命令

```bash
# 构建所有平台
./gradlew build

# 构建特定平台
./gradlew :fabric:build
./gradlew :forge:build
./gradlew :neoforge:build

# 运行客户端测试（使用独立运行目录）
./gradlew :fabric:runClient
./gradlew :forge:runClient
./gradlew :neoforge:runClient

# 运行服务端测试（使用独立运行目录）
./gradlew :fabric:runServer
./gradlew :forge:runServer
./gradlew :neoforge:runServer
```

### 运行目录配置

为避免客户端和服务端使用同一个文件夹，配置独立的运行目录：

```groovy
// fabric/build.gradle 或其他平台构建文件
runs {
    client {
        client()
        // 客户端运行目录: ./fabric/run/client
        setWorkingDirectory(project.file('run/client'))
        
        // 环境变量配置
        property 'fabric.log.level', 'debug'
        mods {
            lotusclockhud {
                sourceSet sourceSets.main
            }
        }
    }
    
    server {
        server()
        // 服务端运行目录: ./fabric/run/server
        setWorkingDirectory(project.file('run/server'))
        
        // 环境变量配置
        property 'forge.logging.markers', 'REGISTRIES'
        property 'forge.logging.console.level', 'debug'
        mods {
            lotusclockhud {
                sourceSet sourceSets.main
            }
        }
    }
}
```

**运行目录结构**：
```
Lotus-Clock-HUD/
├── fabric/
│   └── run/
│       ├── client/          # Fabric 客户端运行目录
│       └── server/          # Fabric 服务端运行目录
├── forge/
│   └── run/
│       ├── client/          # Forge 客户端运行目录
│       └── server/          # Forge 服务端运行目录
└── neoforge/
    └── run/
        ├── client/          # NeoForge 客户端运行目录
        └── server/          # NeoForge 服务端运行目录
```

### 测试策略

1. **单元测试**: 测试核心逻辑
2. **集成测试**: 测试平台特定功能
3. **手动测试**: 在各平台验证 HUD 显示

## 代码规范

### Java 代码风格

- 遵循 Google Java Style Guide
- 使用 4 空格缩进
- 最大行宽 120 字符
- 使用有意义的变量和方法名

### 命名约定

- 包名: `org.anjisuan608.clockhud`
- 类名: PascalCase（如 `ClockRenderer`）
- 方法名: camelCase（如 `renderClock`）
- 常量: UPPER_SNAKE_CASE（如 `DEFAULT_COLOR`）

### 注释要求

- 所有公共 API 必须有 Javadoc
- 复杂逻辑必须有注释
- TODO 注释必须包含负责人和日期

## 故障排除

### 常见问题

1. **构建失败**: 检查 Gradle 版本和 Java 版本
2. **依赖冲突**: 清理 Gradle 缓存并重新构建
3. **运行时错误**: 检查模组元数据配置

### 调试技巧

1. 启用详细日志: `-Dlog4j.configurationFile=log4j2.xml`
2. 检查模组加载顺序
3. 验证事件注册

## 贡献指南

### 提交规范

- 使用 Conventional Commits 规范
- 示例: `feat: 添加昼夜循环显示选项`

### 代码审查

- 所有 PR 必须经过代码审查
- 确保通过所有 CI 检查
- 更新相关文档

## 参考资源

- [SereneSeasons 多平台实现](./tmp/SereneSeasons)
- [LuckPerms 跨版本支持](./tmp/LuckPerms)
- [ClockHUD-Legacy 原始实现](./tmp/ClockHUD-Legacy)
- [ClockHUD-Fabric 复刻](./tmp/ClockHUD-Fabric)
- [Twelve-Idea-Clock-HUD NeoForge 版本](./tmp/Twelve-Idea-Clock-HUD)
