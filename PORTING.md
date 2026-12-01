# Unofficial NeoForge 1.21.1 port

This branch (`neoforge-1.21.1`) is an unofficial port of **Hexpose** by **miyucomics**
(https://github.com/miyucomics/hexpose) from Fabric 1.20.1 to NeoForge 1.21.1.
All credit for the mod's design, code and assets goes to the original author.
The original MIT license (LICENSE, Copyright (c) 2026 Miyu) applies unchanged to this port.

Please report port-specific bugs to the port, not to the original author.

## Targets
- Minecraft 1.21.1, NeoForge 21.1.172
- Hex Casting 0.12.0-devel-pre-68 (Jenkins build, see `libs/README.md`)
- MoreIotas: c-Caelum's NeoForge 1.21.1 port, patched for Hex Casting pre-68

## Status
- [x] Build setup (ModDevGradle, Kotlin for Forge, neoforge.mods.toml, access transformer)
- [ ] Yarn -> Mojmap in source and mixins
- [ ] Fabric API / entrypoint -> NeoForge (`@Mod`, registries)
- [ ] Item NBT -> data components
- [ ] Hex Casting 0.11 -> 0.12 API changes
- [ ] First successful build and in-game test
