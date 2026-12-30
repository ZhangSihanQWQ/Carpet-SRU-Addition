# Carpet SRU Addition

[中文](README_zh.md)

Carpet SRU Addition is a [Carpet](https://github.com/gnembon/fabric-carpet) extension for all 12 Minecraft Java Edition releases from 1.21 through 1.21.11 on Fabric.

It contains server-side utility rules used by SRU survival servers, including Allay behavior tweaks, renewable dragon breath, TNT random momentum control, spectator visibility changes, and recipe toggles.

## Installation

Use Java 21 and [Fabric Loader](https://fabricmc.net/use/) 0.19.3. Install [Fabric API](https://modrinth.com/mod/fabric-api), [Carpet](https://modrinth.com/mod/carpet), and the **one** SRU JAR matching your exact Minecraft version. For example, use `Carpet-SRU-Addition-mc1.21.1-<mod version>.jar` on 1.21.1. Each [version directory](versions) lists the dependencies used to build that release.

Minecraft 1.21 and 1.21.1 use the old ingredient format and omit the pale oak chest boat recipe. In 1.21.2 and 1.21.3, pale oak requires the Winter Drop experiment.

## Building

Use the Gradle wrapper with JDK 21. Fabric Loom and Stonecutter build each target from the shared Yarn-mapped sources in `src/main`. The checked-in source targets 1.21.11.

| Command | Result |
| --- | --- |
| `./gradlew build` | Build and check all versions, then collect the installable JARs in `build/release/`. |
| `./gradlew :1.21.1:build --configure-on-demand` | Build one version in `versions/1.21.1/build/libs/`. |
| `./gradlew :1.21.11:runClient --configure-on-demand` | Launch the development client for one version. |

Replace the version in a task name to select another release. Edit shared sources and use Stonecutter conditions for API differences. Generated files under `versions/*/build/` are overwritten.

## Documentation

- [Carpet Rules](docs/rules.md)
- [中文规则文档](docs/rules_zh.md)

## License

This project is available under the MIT license.
