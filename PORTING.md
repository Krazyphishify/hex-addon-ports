# Hexcellular: NeoForge 1.21.1 port

Unofficial port of [Hexcellular](https://github.com/miyucomics/hexcellular) by miyucomics
(MIT, see `LICENSE`, also shipped in the jar as `LICENSE_hexcellular`), from Fabric 1.20.1 to:

- Minecraft 1.21.1, NeoForge 21.1.230+ (ModDevGradle, Kotlin for Forge)
- Hex Casting 0.12.0-devel-pre-68 (Jenkins build #68), PAUCAL 0.7.1-pre-27

Upstream base: `1a578e6` (version 1.1.1).

## What changed
- Fabric entry point -> `@Mod` class; actions and the property iota type are registered inside
  `RegisterEvent`. The `/hexcellular giveProperty|removeProperty` command uses
  `RegisterCommandsEvent`.
- `PropertyIota` uses Hex 0.12's codec-based iota API. The saved fields keep upstream's names
  (`name`, `readonly`).
- Properties are still saved per server in the overworld's `data/hexcellular.dat`. Each value is
  now stored with Hex 0.12's iota codec instead of 0.11's NBT format. A value that can no longer be
  read (for example an iota type from a removed mod) reads as null instead of erroring.
- The true-name check in Schrödinger's Gambit uses Hex 0.12's `getTrueNameMishapFromDatum`.
- Patterns, costs, names and book pages are unchanged.

## Notes
- Worlds from the Fabric 1.20.1 version are not converted; their saved properties are in Hex
  0.11's format.
- `data/hexal/tags/iota_type/illegal_interworld.json` is kept as upstream. The Hexal NeoForge build
  in the test pack (0.3.1-NEOFORGE-DEVEL-pre-13) doesn't read that tag, so it currently has no
  effect.
