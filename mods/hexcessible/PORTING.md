# Unofficial NeoForge 1.21.1 port

This branch (`neoforge-1.21.1`) is an unofficial port of **Hexcessible** by **Ruby (tizu69)**
(https://github.com/tizu69/hexcessible) from Fabric 1.21.1 (branch `mc/1.21.1`) to NeoForge 1.21.1.
All credit for the mod's design, code and assets goes to the original author.
The original JSON License (LICENSE, Copyright (c) 2025 Ruby) applies unchanged to this port.

Please report port-specific bugs to the port, not to the original author.

## Targets
- Minecraft 1.21.1, NeoForge 21.1.230+, client only
- Hex Casting 0.12.0-devel-pre-68 (Jenkins build, jar in `libs/`)
- Cloth Config 15 (settings screen)

## Status
- [x] Build setup (ModDevGradle, client-only neoforge.mods.toml, Gradle 8.12.1 wrapper)
- [x] Fabric client entrypoint -> `@Mod(dist = CLIENT)`; join message via `ClientPlayerNetworkEvent.LoggingIn`
- [x] Mod Menu -> NeoForge config button (same Cloth AutoConfig screen)
- [x] Yarn -> Mojang names, including mixin target strings (`setPressed` -> `setDown`, `close` -> `onClose`)
- [x] Tested in a real 1.21.1 client: casting screen hints, keyboard drawing, casting patterns from
      Hex Casting, Hexpose and Overevaluate by keyboard

## Differences from the Fabric version
- Settings are under Mods -> Hexcessible -> Config (there is no Mod Menu on NeoForge).
- Fixed a bug that is also in the original: keyboard drawing checked each new stroke as its mirror image
  (`Utils.canAppendDir` used `finalDir.angleFrom(nextDir)` instead of `nextDir.angleFrom(finalDir)`), so it
  refused valid strokes, e.g. the `a` in `edeaqq...`, and could allow overlapping ones.
- Fixed a crash that is also in the original: drawing a shape that looks like Bookkeeper's Gambit passed a
  StringBuilder as a translation argument, which Minecraft 1.21 rejects.

## Experimental-build chat message

Upstream always shows "This is an experimental build of Hexcessible…" in chat on joining a world.
The port adds `showExperimentalWarning` (default `true`, so behaviour is unchanged) to the config
screen (Mods → Hexcessible → Config) so players can turn it off.
