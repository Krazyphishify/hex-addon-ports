# Hexstruction — NeoForge 1.21.1 port

Unofficial port of [Hexstruction](https://github.com/PetersonE1/hexstruction) by PetersonE1 from 1.20.1
(Fabric/Forge, Architectury) to NeoForge 1.21.1, against Hex Casting 0.12.0-devel-pre-68 (Jenkins build
#68). Ported from upstream commit 1501b29. License: MIT (LICENSE, Copyright (c) 2025 PetersonE1, shipped in
the jar as `LICENSE_hexstruction`).

## Changes
- One NeoForge module instead of common/fabric/forge; the Architectury registrar is replaced by
  `RegisterEvent`, commands by `RegisterCommandsEvent`.
- Config: upstream used Cloth AutoConfig plus its own packet to sync the server config. It is now a
  NeoForge **server config** (`hexstruction-server.toml` in the world's `serverconfig` folder), which
  NeoForge syncs itself, with NeoForge's built-in config screen. Same setting:
  `structureConsumeWhitelist`.
- Lang: upstream's `*.flatten.json5` files (which Hex Casting 1.20 flattened at load) are converted to
  plain `en_us.json`/`zh_cn.json`; `/$` is written out as `$()`.
- Structure iota: Hex 0.12 codecs. Upstream kept a Level inside the iota and wrote "does this structure
  still exist" into its saved tag for the client; now truthiness asks the server, and the flag is worked
  out when the iota is sent to a client. Saved fields keep upstream's names (`uuid`, `settings`).
- Saved data and structure templates use 1.21's registry-aware save/load; the access widener is an
  access transformer.
- `/hexstruction structuresSaved give` puts the iota in Hex 0.12's focus component.
- Added type names for the structure iota (`hexcasting.iota.hexstruction:structure` and `.desc`) that Hex
  0.12's mishap messages need.

## Bugs fixed (also in the original)
- **Devour Structure was free:** its cost read a counter that only got filled in after the spell ran, so
  it was always 0. It now counts the blocks it will take first and charges what the book says (1/8 dust
  per block).
- The mirror/rotate patterns changed the iota they were given in place, so every copy of that structure
  iota on the stack changed too. They now return a changed copy.

## Tested (real 1.21.1 client + NeoForge 21.1.268 server)
- [x] Devour Structure took two blocks and pushed a structure iota (shown as existing on the client)
- [x] `/hexstruction structuresSaved list` and `give` (the focus held the iota)
- [x] Actualize Structure placed the blocks at the new origin and removed the structure from the saved list
- [ ] Visualize Structure, the transformations' effect on placement, Bounding/Transformation Purification,
      the whitelist config
