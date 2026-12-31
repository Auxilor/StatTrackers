<div align="center">

# StatTrackers

**Trackers that count stats on tools, weapons and armor.**

[![Version](https://img.shields.io/github/v/tag/Auxilor/StatTrackers?sort=semver&style=for-the-badge&label=version&color=2ea44f)](https://ecohub.wiki/resources/stattrackers)
[![Build](https://img.shields.io/github/actions/workflow/status/Auxilor/StatTrackers/build.yml?branch=master&style=for-the-badge&label=build)](https://github.com/Auxilor/StatTrackers/actions/workflows/build.yml)
[![Servers](https://img.shields.io/bstats/servers/10261?style=for-the-badge&color=informational)](https://bstats.org/plugin/bukkit/StatTrackers/10261)
[![Players](https://img.shields.io/bstats/players/10261?style=for-the-badge&color=informational)](https://bstats.org/plugin/bukkit/StatTrackers/10261)
[![Discord](https://img.shields.io/discord/452518336627081236?style=for-the-badge&label=discord&color=5865F2)](https://discord.gg/ZcwpSsE)

![Minecraft 1.21+](https://img.shields.io/badge/Minecraft-1.21+-62B47A?style=flat-square)
![Spigot, Paper and Folia](https://img.shields.io/badge/Spigot%20%7C%20Paper%20%7C%20Folia-supported-F7CF0D?style=flat-square)
[![License](https://img.shields.io/badge/license-GPLv3-lightgrey?style=flat-square)](LICENSE.md)

[Buy](#buy) · [Documentation](https://ecohub.wiki/wiki/stattrackers) · [Features](#features) · [Build](#build) · [Discord](https://ecohub.wiki/discord) · [Donate](https://ecohub.wiki/donate)

</div>

---

## Features

- **Count anything.** Damage dealt, mobs killed, blocks broken or anything else the eco triggers cover.
- **Cosmetic.** An EULA-friendly perk that gives no advantage.
- **Trackers are items.** Craft them, sell them or put them in crates.
- **Counts are kept.** Take a tracker off an item and its count stays with it.

## Buy

| | |
| --- | --- |
| **StatTrackers** | [EcoHub](https://ecohub.wiki/resources/stattrackers), [SpigotMC](https://www.spigotmc.org/resources/88247/), [BuiltByBit](https://builtbybit.com/resources/23938/) or [VoxelShop](https://polymart.org/resource/623) |
| **Requires** | [eco](https://ecohub.wiki/resources/eco) 2027.01 or newer |
| **Minecraft** | 1.21 or newer |
| **Server** | Paper (recommended), Spigot or Folia |

Put StatTrackers and eco in `plugins/` and restart.

> [!IMPORTANT]
> **Coming from a version before 2027.01?** Back up your server and database, then update eco and all of your eco plugins
> together. Old and new versions do not work with each other. The [eco README](https://github.com/Auxilor/eco#download) has the
> details.

## Documentation

The [wiki](https://ecohub.wiki/wiki/stattrackers) covers everything. Good places to start:

- [How to Make a Stat Tracker](ecohub/stattrackers/how-to-make-a-tracker.md)
- [Commands and Permissions](ecohub/stattrackers/commands-and-permissions.md)
- [Plugin Config](ecohub/stattrackers/plugin-config.md)

## Build

You need Java 25 or newer to run Gradle.

```bash
git clone https://github.com/Auxilor/StatTrackers
cd StatTrackers
./gradlew build
```

### API

`build.gradle.kts`

```kotlin
repositories {
    maven("https://ecohub.wiki/maven/api/")
}

dependencies {
    compileOnly("wiki.ecohub:StatTrackers:2027.01")
}
```

Questions are welcome in the [Discord](https://ecohub.wiki/discord).

## License

StatTrackers is licensed under the [GNU GPLv3](LICENSE.md).

---

<div align="center">

### Our hosting partner

<a href="https://bearded.wtf/eco"><img src="https://ecohub.wiki/api/public/media/beardedhost-wide" alt="BeardedHost"></a>

</div>
