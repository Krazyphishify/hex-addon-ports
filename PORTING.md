# Moves the Mind — NeoForge 1.21.1 port

Unofficial port of [Moves the Mind](https://github.com/abilliontrillionstars/hex-movesthemind) by
Laniakea (just_laniakea) from Fabric 1.20.1 to NeoForge 1.21.1, against Hex Casting
0.12.0-devel-pre-68 (Jenkins build #68). Ported from upstream commit 480f78f.

## License
The repository's LICENSE file is MIT (Copyright (c) 2026 Laniakea) and ships in the jar as
`LICENSE_movesthemind`. Upstream's `fabric.mod.json` said `CC0-1.0`; the port follows the LICENSE file
(the newer of the two, changed in upstream's last commit "Update LICENSE").

## Dependency: Carpet
Moves the Mind drives Carpet's `/player` command and fake players. Fabric Carpet doesn't exist for
NeoForge, so this port uses **Carpet: NeoForged** 1.0.8 by chililisoup (MIT,
https://modrinth.com/mod/neoforge-carpet, source https://github.com/chililisoup/neoforge-carpet).
It is required on the server and in singleplayer.

## Changes
- `@Mod` entry point; patterns registered through `RegisterEvent` instead of `Registry.register`.
- Spell actions use Hex 0.12's `SpellAction.execute` (the `executeWithUserdata`/NBT overload and the
  `DefaultImpls.operate` overrides are gone); `getPlayer` takes the level.
- `JavaMishapThrower` rewritten in Java (the port has no Kotlin sources).
- `FabricLoader.isModLoaded` → `ModList.isLoaded` for the Origins-style integrations in Create.
- Create no longer reads `env.getCaster()` (removed in 0.12) for the game mode; it uses the casting entity.
- `FakeplayerUtils.getUsernameString` uses the game profile name instead of parsing
  `Component.toString()` (same result, doesn't depend on the text format).
- Advancement moved to `data/minecraft/advancement/` (1.21 folder name), icon in the 1.21 format.
- Removed the Fabric-only empty mixins, client entry point and datagen stub.

## Tested (real 1.21.1 client + NeoForge 21.1.268 server with Carpet: NeoForged)
- [x] Server starts with Moves the Mind and Carpet: NeoForged
- [x] Create: spawned `dev__________bot` at the given position
- [x] Look: bot turned to face +X (yaw −90)
- [x] Walk: bot walked forward
- [x] Destroy: bot was killed and left
- [x] Book op_ids match the registered patterns
- [ ] Strafe, Jump, Sneak, Sprint, Use, Attack, Hotbar, Swap Hands, Drop, Stop All (not cast yet;
      same structure as Walk, all go through `/player`)
- [ ] Origins integrations (no Origins port in the test pack)
