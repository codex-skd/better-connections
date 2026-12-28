# Better Connections

Connects Fences, Walls, and Iron Bars together seamlessly, and lets two different slabs share one block.

## Features

- Fences connect to walls, fences, iron bars, and wall signs
- Iron bars connect to fences, fence gates, and wall signs
- Walls connect to fences and wall signs
- Mixed slabs: place a slab of any material in the free half of another slab. Each half keeps its own
  look, hardness, tool, sound and drops, and breaks separately. Works with modded slabs based on the
  vanilla slab class that store no extra data

## Notes

- Required on both client and server
- Removing the mod removes the mixed slabs already placed in the world
- Copper halves inside a mixed slab do not oxidise and cannot be scraped; pistons cannot move mixed slabs

## Requirements

- Minecraft 1.20.1
- Forge 47.4.23+
- Java 17

This is the **Forge** build. NeoForge and Fabric builds live on the `minecraft/<mc>/neoforge-<version>/production` and `minecraft/<mc>/fabric-<version>/production` branches of the same project.

## Installation

1. Download the JAR
2. Place it in your `mods` folder
3. Launch the game

## Attribution

This mod is a port of [BetterWalls](https://modrinth.com/mod/betterwalls) by Lemonnik6484 and
JX_Snack ([source](https://github.com/Lemon4ik6484/BetterWalls)), extended with additional
block/tag compatibility.

## License

Better Connections is licensed under **AGPL-3.0-only**, matching the upstream BetterWalls license
declared on its Modrinth and CurseForge pages. See [`LICENSE`](LICENSE) for the full text and
[`NOTICE`](NOTICE) for attribution details and a known upstream licensing discrepancy.
