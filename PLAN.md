# Barely Physics

Dropped items lie flat and tumble as they fall. An unofficial Forge port of ItemPhysic Lite.

- Mod id: `barelyphysics`
- First target: Forge 1.21.1, standalone (no Barely Core; Casey's exception).
- License: LGPL-3.0

## What it does
Unofficial Forge 1.21.1 port of CreativeMD's ItemPhysic Lite: dropped items lie flat and tumble as they fall, instead of floating and spinning.

## Content
No items, blocks, recipes, screens or commands. A client-side rendering change with a config file.

## How it plays
Install on the client only. Works on vanilla and unmodded servers. Settings match the original's, through Forge's own config.

## First iteration
Forge 1.21.1 port of the original's 1.20 branch code, CreativeCore dependency removed.

## Forge 26.x
Forge 26.1.2, 26.2, 26.3 and 26.4 (with 26.4.1), asked for on 2027-01-01. Same behavior and settings as 1.21.1, on the render-state pipeline.

Where 26.x cannot be identical to 1.21.1:
- Vanilla no longer marks a model as 3D, so an item counts as 3D when its model is deeper than one pixel (vanilla's own test). The trident and spyglass on the ground now count as flat. Shallow blocks such as buttons and fence gates may too (not checked in game).
- The tumble is timed from the frame length.
- Item data is not loaded until a world is, so a picker opened from the main menu builds its icons from item models and names from items.

## Later
Other Forge versions (newer 1.21.x) if asked.

## Dependencies
Forge only. No Barely Core, no CreativeCore.

## Look
No new art besides the mod icon.

## Questions asked
- Q: Public or private repository? A: Public.
- Q: What is it called? A: Barely Physics.
- Q: Start on NeoForge 26.3 as usual? A: No, Forge 1.21.1 only, without Barely Core.
- Q: Contact CreativeMD first? A: No, just publish with clear credit and an unofficial label.
- Q: Which version first? A: Forge 1.21.1 (from the request).
- Q: Will it be published? A: Yes (from the request).
- Q: License? A: LGPL-3.0, following the original (from the approved plan).

## Compatibility (required for the first release)

- [x] BEI, JEI, REI, EMI: the mod "adds no items, blocks, fluids or recipes"
- [x] SMWTI or Jade: the mod "adds no blocks or entities"
- [x] ModJS global and KubeJS: skipped, agreed with Casey (the mod has no recipes, events or content to expose)
