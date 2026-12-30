# Carpet SRU Addition

[English](README.md)

Carpet SRU Addition 是一个基于 Fabric 的 [Carpet](https://github.com/gnembon/fabric-carpet) 扩展模组，支持 Minecraft Java 版的 19 个正式版本。

它包含一组面向 SRU 生存服务器的实用规则，包括悦灵行为微调、龙息可再生、TNT 随机动量控制、旁观者可见性调整以及配方开关。

## 安装

| Minecraft 版本 | 运行所需 Java | 推荐 Fabric Loader |
| --- | --- | --- |
| 1.21 至 1.21.11（全部 12 个正式版） | 21 | 0.19.3 |
| 26.1、26.1.1、26.1.2、26.2、26.3、26.4、26.4.1 | 25 | 0.20.1 |

安装适用于当前游戏版本的 [Fabric API](https://modrinth.com/mod/fabric-api) 和 [Carpet](https://modrinth.com/mod/carpet)，再放入**一个**与该版本匹配的 SRU 模组 JAR。各版本的构建依赖见[版本目录](versions)。

1.21 和 1.21.1 使用旧版配方格式，且不包含苍白橡木运输船配方。1.21.2 和 1.21.3 需要启用「冬季更新」实验性功能才能使用苍白橡木。

### 26.1.2 服务器安装示例

1. 使用 Java 25 和 [Fabric Loader](https://fabricmc.net/use/server/) 0.20.1 搭建 Minecraft 26.1.2 服务器。26.1 系列至少需要 Loader 0.18.6 才能支持 Java 25 的 Mixin 兼容级别。
2. 在服务器关闭时，将 [Fabric API 0.155.5+26.1.2](https://modrinth.com/mod/fabric-api/version/eWibLX0f)、[Carpet 26.1](https://modrinth.com/mod/carpet/version/ygtmLbO3) 和 `Carpet-SRU-Addition-mc26.1.2-<模组版本>.jar` 放入服务器的 `mods/` 目录。
3. 启动服务器，以管理员身份执行 `/carpet` 查看规则。

## 构建

所有版本均使用 **JDK 25** 构建。项目自带 Gradle 9.8.2 Wrapper，使用 Fabric Loom 1.19.7 和 Stonecutter 0.9.8。

| 命令 | 用途 |
| --- | --- |
| `./gradlew :26.1.2:build --configure-on-demand` | 只构建 26.1.2。从 `versions/26.1.2/build/libs/` 中选取主 JAR 安装，跳过 `-sources.jar`。 |
| `./gradlew build` | 构建并检查全部 19 个版本，将可安装的 JAR 汇总到 `build/release/`。 |
| `./gradlew :1.21.11:runClient --configure-on-demand` | 启动指定版本的开发客户端。 |

替换任务名中的版本号即可选择其他正式版。共享代码位于 `src/main/java`。1.21 系列在 `src/main/yarn` 中使用 Yarn 命名，26 系列在 `src/main/mojang` 中使用 Mojang 命名。使用 Stonecutter 条件注释处理版本差异。`versions/*/build/` 下的生成文件会在构建时覆盖。

## 文档

- [Carpet 规则](docs/rules_zh.md)
- [English rules](docs/rules.md)

## 许可证

本项目使用 MIT 许可证。
