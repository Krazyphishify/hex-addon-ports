# Unofficial NeoForge 1.21.1 port

This branch (`neoforge-1.21.1`) is an unofficial port of **Hexpose** by **miyucomics**
(https://github.com/miyucomics/hexpose) from Fabric 1.20.1 to NeoForge 1.21.1.
All credit for the mod's design, code and assets goes to the original author.
The original MIT license (LICENSE, Copyright (c) 2026 Miyu) applies unchanged to this port.

Please report port-specific bugs to the port, not to the original author.

## Targets
- Minecraft 1.21.1, NeoForge 21.1.230+ (MoreIotas port needs 21.1.230)
- Hex Casting 0.12.0-devel-pre-68 (Jenkins build, see `libs/README.md`)
- MoreIotas: c-Caelum's NeoForge 1.21.1 port, patched for Hex Casting pre-68

## Status
- [x] Build setup (ModDevGradle, Kotlin for Forge, neoforge.mods.toml, access transformer)
- [x] Yarn -> Mojmap in source and mixins
- [x] Fabric entrypoint -> NeoForge `@Mod`, RegisterEvent, ServerChatEvent
- [x] Item NBT -> data components
- [x] Hex Casting 0.11 -> 0.12 API (codecs, entity iotas by UUID, TreeList, sounds)
- [x] Builds; dedicated server starts with no errors or pattern conflicts
- [x] Client test: Hex Casting book loads; entity name and health patterns cast correctly
- [ ] Test the remaining patterns in-game

## Behaviour differences from the Fabric 1.20.1 version
- **Conjuring Distillation (`enchantment_compatibility`) has a new pattern: `aaqqadaqwqd`** (start
  WEST); only the last stroke differs from upstream's `aaqqadaqwqa`. Upstream's pattern is the same
  as Hexical's Absorb Arm, and Hex Casting keeps only one pattern per shape. The server and client
  even picked different winners, so one of the two spells couldn't be cast. The new shape was
  checked against every mod in the test pack. The Hex book page draws the new shape.
- `env_media` is gone: Hex Casting 0.12 has the identical pattern built in as `hexcasting:get_media`.
- The mixin extending Hex Casting's "readable" check to item stacks is gone: 0.12 removed that pattern
  (its book page too; one missing pattern made Patchouli drop the whole Hex Casting book).
- Chat log timestamps are the time the server received the message (NeoForge has no signed-message time).
- `get_saturation` still returns the saturation *modifier*; 1.21 only stores the final value, so it is derived.
- `is_meat` uses the `#minecraft:meat` item tag; `is_snack` means "eats faster than the default 1.6 s".
- Display iotas: the old 32000-character save cap is replaced by Hex Casting's own size limits.
- Entity patterns now mishap with "entity not found" if the entity has unloaded (Hex 0.12 stores entities by UUID).
