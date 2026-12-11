# Unofficial NeoForge 1.21.1 port

This branch (`neoforge-1.21.1`) is an unofficial port of **Overevaluate** by **miyucomics**
(https://github.com/miyucomics/overevaluate) from Fabric 1.20.1 to NeoForge 1.21.1.
All credit for the mod's design, code and assets goes to the original author.
The original MIT license (LICENSE, Copyright (c) 2026 Miyu) applies unchanged to this port.

Please report port-specific bugs to the port, not to the original author.

## Targets
- Minecraft 1.21.1, NeoForge 21.1.230+
- Hex Casting 0.12.0-devel-pre-68 (Jenkins build, jar in `libs/`)
- Optional: Hexpose (unofficial NeoForge 1.21.1 port) for Athena's log

## Status
- [x] Build setup (ModDevGradle, Kotlin for Forge, neoforge.mods.toml)
- [x] Fabric entrypoint -> NeoForge `@Mod`, RegisterEvent (actions, special handlers, frames, iota, image component)
- [x] Hex Casting 0.11 -> 0.12: codecs for frames and the Jumble iota, `SpellList` -> `TreeList`, immutable stacks
- [x] `CastingImage.userData` -> a registered image component holding the same NBT (`utils/UserData.kt`)
- [x] Mixins rewritten for 0.12; all three apply (checked by force-loading their targets)
- [x] Builds; dedicated server starts with no errors and no pattern conflicts
- [x] Client test: Soroban retrieve, and Ponder + subtraction (arguments kept, in order) cast correctly
- [ ] Test the remaining patterns in-game

## Behaviour differences from the Fabric 1.20.1 version
- Keep-arguments (Ponder) is applied after an action runs instead of inside it: Hex Casting 0.12 has
  immutable stacks and moved those methods into interfaces. Same result for constant-cost actions and spells.
- Ponder + arithmetic operators: kept arguments stay in their original order. The 0.11 mixin put them back
  reversed, which swapped the operands of non-commutative operators (e.g. subtraction).
- Athena treats Hex Casting 0.12's new SIMULATED result as a success, like EVALUATED.
- Athena's log returns a Hexpose `DisplayIota` (Hexpose renamed `TextIota` to `DisplayIota` upstream, so the
  original would have crashed with current Hexpose).
- Soroban is the single counter from Overevaluate 1.0.0 (issue #12), not upstream's January 2026 rework
  into a stack of counters (`0f8005c`, `f36b19c`). Same patterns, names and behaviour as 1.0.0:
  - Soroban Reflection, `wdeaqq` NE (`soroban_increment`): push the counter, then add 1. It starts at 0.
  - Soroban Gambit, `qdeeaae` NE (`soroban_reset`): reset the counter to 0.
  - Soroban Gambit II, `waqdee` SE (`soroban_set`): pop a number and set the counter to it.
  The book page and the en_us/zh_cn lang lines are the 1.0.0 ones. Tested with a trinket: Reflection twice
  gave 0 and 1, Gambit II with 5 then Reflection gave 5, and Gambit then Reflection gave 0.
