# Unofficial NeoForge 1.21.1 port

This branch (`neoforge-1.21.1`) is an unofficial port of **HexDebug** by **object-Object**
(https://github.com/object-Object/HexDebug) from Architectury (Fabric/Forge) 1.20.1 to NeoForge 1.21.1.
All credit for the mod's design, code and assets goes to the original author.
The original MIT license (LICENSE, Copyright (c) 2024 [object Object]) applies unchanged to this port.

Please report port-specific bugs to the port, not to the original author.

Ported from upstream commit 0b6aaf5 (HexDebug 0.9.1).

## Targets
- Minecraft 1.21.1, NeoForge 21.1.230+
- Hex Casting 0.12.0-devel-pre-68 (Jenkins build, jar in `libs/`)
- Kotlin for Forge 5.x
- Architectury API 13.x and Cloth Config 15.x (required, as upstream)
- lsp4j, ktor-network and kotlinx-io are bundled with NeoForge jar-in-jar, as upstream did with Fabric/Forge

## Layout
Upstream's `Common`, `Fabric` and `Forge` modules are merged into one NeoForge module. The `hexdebug_core`
mod (the small public debugger API, `gay.object.hexdebug.core.api`) is still a separate `@Mod` inside
the same jar, so other addons that depend on `hexdebug_core` keep working.

Removed: Fabric/Forge entry points, datagen (generated files are committed instead) and the EMI plugin.

### Hexical interop
The splicing table's Hexical telepathy forwarding is back, rewritten against the Hexical NeoForge port
(`interop/HexDebugHexicalInterop.kt`, compiled against `libs/hexical-neoforge-1.21.1-2.0.0+neoforge-1.21.1.jar`,
`compileOnly`). It only runs when Hexical is installed; if a different Hexical build is installed whose classes don't
match, it logs one error and turns itself off. Upstream's "open the hex book" keybind handling is left out because
the Hexical version that was ported has no such keybind. Tested: loads with and without Hexical; the key forwarding
itself was not exercised in-game.

## What changed and why

### Networking
Architectury's `NetworkChannel` is replaced by NeoForge custom payloads. Each message keeps its old
encode/decode code (now on `RegistryFriendlyByteBuf`) and is registered as `hexdebug:<message_name>`.
Iotas, patterns and `ExecutionClientView` are sent with Hex 0.12's stream codecs instead of NBT.

### Splicing table client view (API change)
Hex 0.12 sends real iotas to the client, so `SplicingTableIotaClientView` now carries the decoded
`iota` plus `tag`, the iota encoded with `IotaType.TYPED_CODEC`. Renderer NBT paths resolve against
that tag, whose layout changed in Hex 0.12 (`{type: ..., list: [...]}`, `{type: ..., value: ...}`), so
the bundled renderer JSONs were updated:
- `hexcasting:list` sub-iota path `[0]` -> `list[0]`
- MoreIotas item stack: `itemstack.id` / `itemstack.count` / `itemstack.components`
- MoreIotas item type: `item_block_type` (the renderer strips the `item:` / `block:` prefix)

Third-party renderer JSONs written for the 1.20 layout will need the same kind of update.

### Items, blocks and data
- Item NBT (debugger step mode, thread id, hidden icons) now lives in the vanilla `minecraft:custom_data`
  component under the same keys.
- The focal frame stores its focus in `minecraft:container` (block entity and item).
- Splicing table hex / pigment / name are saved with codecs; recipes, loot tables and tags moved to the
  1.21 folder names; Patchouli book and lang files converted from json5 to json.
- Debugger enchantment (Bane of Arthropods) is applied through the 1.21 enchantment registry. Because
  1.21 raises the rarity of enchanted items, the debugger name may show one rarity colour higher than
  on 1.20 (upstream overrode `getRarity`, which no longer exists).
- Creative tab contents are listed explicitly (Architectury's `arch$tab` needs interface injection).
- Splicing table buttons: `AbstractWidget.render` is final in 1.21, so visibility/hover/focus logic runs
  in a `preRender` hook called by the screen.

### Mixins
Updated for Hex 0.12 signatures: `OpEval.exec` (TreeList/Either), `ShiftScrollListener`
(`isScrollableStack(ItemStack)`, 3-argument `onScroll`), and `GuiSpellcasting.drawEnd`'s packet call.

### Lang
Added `hexcasting.iota.hexdebug:cognitohazard` (+ `.desc`), which Hex 0.12's mishap messages use.

## Tested (dedicated server + client)
- Splicing table: GUI, iota rendering (pattern names, lists with sub-iotas, vectors), selection,
  duplicate, undo, media refuel from dust, drawing a pattern with the built-in staff grid.
- Debugger: a real DAP client attached over the debug port (4444), got the entry stop, threads,
  stack trace, scopes/variables, step and continue.
- Focal frame: insert focus, break block keeps the focus.
- All 8 recipes load.

Not tested: Evaluator stepping, enlightened splicing table hex casting, circle (impetus) debugging,
the spellbook/clipboard splicing patterns.
