# Unofficial NeoForge 1.21.1 port

This branch (`neoforge-1.21.1`) is an unofficial port of **EfHexs** by **miyucomics**
(https://github.com/miyucomics/efhexs) from Fabric 1.20.1 to NeoForge 1.21.1.
All credit for the mod's design, code and assets goes to the original author.
The original MIT license (LICENSE, Copyright (c) 2026 Miyu) applies unchanged to this port.

Please report port-specific bugs to the port, not to the original author.

## Targets
- Minecraft 1.21.1, NeoForge 21.1.230+
- Hex Casting 0.12.0-devel-pre-68 (Jenkins build, jar in `libs/`)

## Status
- [x] Build setup, `@Mod` entry points (common + client)
- [x] Networking: Fabric channel -> NeoForge payloads
- [x] Builds; tested in a real 1.21.1 client: `get_sounds` casts (returned an empty list on a machine
      without an audio device, so the contents of sound iotas are not tested yet)
- [ ] Test with sound in-game

## Behaviour differences from the Fabric 1.20.1 version
- Particles and sounds are sent as two packets, only when they changed (the original sent one packet
  every tick, which could pass the 32 KiB client->server limit in busy scenes).
- The original's packet wrote the counts as ints but read them as var-ints, so the server most likely
  never got the real lists. That is gone with the shared NeoForge codec.
- Book: upstream's current code only registers `get_sounds` (the particle, play-sound and set-target
  patterns were removed in upstream's in-progress rewrite, commits 1670964 and 574e201), but its book still
  had pages for them, which broke the whole Hex book. Those pages are removed.
- The sound iota type is registered (`efhexs:sound`); it was missing upstream.
- The pitch field carries the real pitch (the original sent the volume twice).
- `subtitle.efhex.sound_iota` uses `%s` instead of `%d`, which Minecraft's translations don't support.
- A particle that fails to spawn (no provider) no longer crashes the client.
