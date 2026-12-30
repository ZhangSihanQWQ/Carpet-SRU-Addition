# Carpet SRU Addition

[English](README.md)

Carpet SRU Addition 是一个 [Carpet](https://github.com/gnembon/fabric-carpet) 扩展模组，支持 Minecraft Java 版 1.21 至 1.21.11 的全部 12 个 Fabric 正式版。

它包含一组面向 SRU 生存服务器的实用规则，包括悦灵行为微调、龙息可再生、TNT 随机动量控制、旁观者可见性调整以及配方开关。

## 安装

使用 Java 21 和 [Fabric Loader](https://fabricmc.net/use/) 0.19.3。安装对应游戏版本的 [Fabric API](https://modrinth.com/mod/fabric-api) 和 [Carpet](https://modrinth.com/mod/carpet)，再放入**一个**与该版本匹配的 SRU 模组 JAR。例如，1.21.1 使用 `Carpet-SRU-Addition-mc1.21.1-<模组版本>.jar`。各版本的构建依赖见[版本目录](versions)。

1.21 和 1.21.1 使用旧版配方格式，且不包含苍白橡木运输船配方。1.21.2 和 1.21.3 需要启用「冬季更新」实验性功能才能使用苍白橡木。

## 构建

使用 JDK 21 和项目自带的 Gradle Wrapper。Fabric Loom 和 Stonecutter 从 `src/main` 下的共享 Yarn 源码构建各个版本。仓库默认以 1.21.11 为开发版本。

| 命令 | 用途 |
| --- | --- |
| `./gradlew build` | 构建并检查全部版本，将可安装的 JAR 汇总到 `build/release/`。 |
| `./gradlew :1.21.1:build --configure-on-demand` | 只构建 1.21.1，产物位于 `versions/1.21.1/build/libs/`。 |
| `./gradlew :1.21.11:runClient --configure-on-demand` | 启动指定版本的开发客户端。 |

替换命令中的版本号即可选择其他正式版。修改共享源码时，使用 Stonecutter 条件注释处理版本差异。`versions/*/build/` 下的生成文件会在构建时覆盖。

## 文档

- [Carpet 规则](docs/rules_zh.md)
- [English rules](docs/rules.md)

## 许可证

本项目使用 MIT 许可证。
