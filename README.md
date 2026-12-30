# Carpet SRU Addition

[中文](README_zh.md)

Carpet SRU Addition is a [Carpet](https://github.com/gnembon/fabric-carpet) extension for Fabric. It supports 19 Minecraft Java Edition releases.

It contains server-side utility rules used by SRU survival servers, including Allay behavior tweaks, renewable dragon breath, TNT random momentum control, spectator visibility changes, and recipe toggles.

## Installation

| Minecraft | Java runtime | Recommended Fabric Loader |
| --- | --- | --- |
| 1.21 through 1.21.11 (all 12 releases) | 21 | 0.19.3 |
| 26.1, 26.1.1, 26.1.2, 26.2, 26.3, 26.4, 26.4.1 | 25 | 0.20.1 |

Install [Fabric API](https://modrinth.com/mod/fabric-api) and [Carpet](https://modrinth.com/mod/carpet) for your Minecraft version, plus **one** matching SRU JAR. See the [version directories](versions) for the dependencies used by each build.

Minecraft 1.21 and 1.21.1 use the old ingredient format and omit the pale oak chest boat recipe. In 1.21.2 and 1.21.3, pale oak requires the Winter Drop experiment.

### Example server setup for 26.1.2

1. Set up a Minecraft 26.1.2 server with Java 25 and [Fabric Loader](https://fabricmc.net/use/server/) 0.20.1. The minimum Loader version for the 26.1 series is 0.18.6 for Java 25 Mixin support.
2. With the server stopped, put [Fabric API 0.155.5+26.1.2](https://modrinth.com/mod/fabric-api/version/eWibLX0f), [Carpet 26.1](https://modrinth.com/mod/carpet/version/ygtmLbO3) and `Carpet-SRU-Addition-mc26.1.2-<mod version>.jar` in the server's `mods/` directory.
3. Start the server and run `/carpet` as an operator to view the rules.

## Building

Use **JDK 25** for every build. The Gradle 9.8.2 wrapper runs Fabric Loom 1.19.7 and Stonecutter 0.9.8.

| Command | Result |
| --- | --- |
| `./gradlew :26.1.2:build --configure-on-demand` | Build only 26.1.2. Install the main JAR from `versions/26.1.2/build/libs/`, skipping the `-sources.jar`. |
| `./gradlew build` | Build and check all 19 versions, then collect the installable JARs in `build/release/`. |
| `./gradlew :1.21.11:runClient --configure-on-demand` | Launch the development client for one version. |

Replace the version in the task name to target another release. Shared code lives in `src/main/java`. Minecraft 1.21.x uses Yarn names in `src/main/yarn`, and 26.x uses Mojang names in `src/main/mojang`. Use Stonecutter conditions for version differences. Generated files under `versions/*/build/` are overwritten.

## Documentation

- [Carpet Rules](docs/rules.md)
- [中文规则文档](docs/rules_zh.md)

## License

This project is available under the MIT license.
