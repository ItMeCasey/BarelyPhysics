# Barely Physics

![Barely Physics](branding/banners/banner.png)

[![Discord](https://img.shields.io/badge/Discord-Join-5865F2?logo=discord&logoColor=white)](https://discord.gg/CpJMjEQmMT)

[Wiki](https://itmecasey.com/wiki/barelyphysics/)

Dropped items lie flat and tumble as they fall. An unofficial Forge port of ItemPhysic Lite.

- Mod id: `barelyphysics`
- Loader: Forge, standalone (no Barely Core)
- Client side only; no other mods required
- Forge builds: Minecraft 1.21.1, 26.1.2, 26.2, 26.3 and 26.4 (the 26.4 jar covers 26.4.1)
- License: LGPL-3.0 (see LICENSE and COPYING)

## Layout

| Folder | Holds |
|---|---|
| `common/` | Code and resources every build uses |
| `forge-1.21.1/` | The 1.21.1 build |
| `common-26/` | Code, mixins and resources every 26.x build uses |
| `common-26-gui/` | The config screens for 26.1.2 to 26.3 |
| `forge-26.*/` | One build per Minecraft version; `Compat` holds the calls that differ, and `forge-26.4/` has its own screens |

## Credits

Based on [ItemPhysic Lite](https://github.com/CreativeMD/ItemPhysicLite) by CreativeMD, LGPL-3.0, taken from its 1.20 branch and modified in December 2026: ported to Forge 1.21.1 and freed from the CreativeCore dependency. This is an unofficial port, not made or supported by CreativeMD. The 26.x builds, made in January 2027, draw through the newer render pipeline with help from the 26.x branch.
