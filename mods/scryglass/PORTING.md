# Unofficial NeoForge 1.21.1 port

This branch (`neoforge-1.21.1`) is an unofficial port of **Scryglass** by **miyucomics**
(https://github.com/miyucomics/scryglass) from Fabric 1.20.1 to NeoForge 1.21.1.
All credit for the mod's design, code and assets goes to the original author.
The original MIT license (LICENSE, Copyright (c) 2026 Miyu) applies unchanged to this port.

Please report port-specific bugs to the port, not to the original author.

## Targets
- Minecraft 1.21.1, NeoForge 21.1.230+
- Hex Casting 0.12.0-devel-pre-68 (Jenkins build, jar in `libs/`)

## Status
- [x] Build setup, `@Mod` entry points (common + client)
- [x] Networking: three Fabric channels -> NeoForge payloads
- [x] Tested in a real 1.21.1 client: draw text (shown on the HUD), get window size
- [ ] Test lines, rectangles, rotate/scale/remove in-game

## Behaviour differences from the Fabric 1.20.1 version
- Respawning keeps your window size and visions. The original copied the window size from the new player
  to the old one, and dropped the visions on the server while the client kept showing them.
- The vision-type registry is a plain lookup inside Scryglass (same ids); other mods can't add types.
- A saved vision of an unknown type is skipped instead of crashing on load.
