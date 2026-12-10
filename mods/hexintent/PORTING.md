# Unofficial NeoForge 1.21.1 port

This branch (`neoforge-1.21.1`) is an unofficial port of **HexIntent** (mod id `manifestation`) by
**withgallantry** (https://github.com/withgallantry/HexIntent) from Fabric 1.20.1 to NeoForge 1.21.1.
All credit for the mod's design, code and assets goes to the original author.

License: upstream declares MIT in its `fabric.mod.json` (kept as `license = "MIT"` in `neoforge.mods.toml`)
but the repository has no LICENSE file, so none is shipped with this port.

Please report port-specific bugs to the port, not to the original author.

Ported from upstream commit f736489 (version 2.2.2).

## Targets
- Minecraft 1.21.1, NeoForge 21.1.230+
- Hex Casting 0.12.0-devel-pre-68 (Jenkins build, jar in `libs/`)
- MoreIotas (c-Caelum NeoForge port rebuilt for Hex #68, jar in `libs/`), required as upstream
- Kotlin for Forge 5.x

## Not ported (yet)
- Upstream's unit tests (they target the Fabric 1.20.1 APIs); their compile tasks are disabled.

## Hexical interop
The four Hexical mixins (charm cast sound overrides for curios, the compass curio, charmed-item mouse casts and the
server charm receiver) are restored and rewritten against the Hexical NeoForge port (`miyucomics.hexical.feature.*`,
compiled against `libs/hexical-neoforge-1.21.1-2.1.0+neoforge-1.21.1.jar`, `compileOnly`). `ManifestationMixinPlugin`
applies them only when Hexical is installed (upstream also checked for Hexical >= 2.0.0 through Fabric Loader).
Changes from upstream: the server receiver lambda is now `init$lambda$0$0` (how Kotlin 2.2 names it in the
Hexical port), and the mouse mixin moved to the `client` list because `MouseHandler` does not exist on a dedicated
server. Tested: with Hexical, all injections are present in the transformed classes (checked with
`-Dmixin.debug.export`); without Hexical, the mod loads and logs that the hooks are inactive. A charm cast with an
overridden sound was not tried in-game.

## Compatibility layer (`com.bluup.manifestation.compat`, `client.compat`)
Rather than rewriting ~27k lines, small shims replace the Fabric/1.20 APIs upstream used:
- `Net` / `ClientNet`: Fabric `ServerPlayNetworking`/`ClientPlayNetworking`/`PacketByteBufs`. Each upstream
  channel id is its own NeoForge payload type carrying the bytes upstream wrote, so the read/write code is unchanged.
  Also provides `writeComponent`/`readComponent` (removed from `FriendlyByteBuf` in 1.21).
- `IotaNbt`: NBT (de)serialisation of iotas, casting images, pigments and patterns through Hex 0.12's codecs
  (replaces `IotaType.serialize/deserialize`, `CastingImage.serializeToNbt`, etc.).
- `NbtIotaType` / `NbtIota`: Hex 0.12 iota types are codec based. Manifestation's 11 iota types keep their
  upstream NBT format, wrapped as `{type: ..., data: <upstream NBT>}`.
- `StackNbt`: per-item NBT now lives in `minecraft:custom_data` with the same keys (staff battery, memory crystals).
- `Registries`: registry access for codecs (server, else client).
- `CreativeTabs`, `ClientEvents`: Fabric item-group and client tick/world-render events.
- `VertexCompat`, `LazyVertexConsumer`: 1.21 vertex API. Upstream fetched several render-type consumers up front
  and wrote to them interleaved, which throws "Not building!" in 1.21; the lazy consumer re-resolves per vertex.

## Notable behaviour changes forced by Hex 0.12 / 1.21
- **Thoth in splinters**: Hex 0.12's Thoth's Gambit gives each iteration a *context stack* and restores a
  separate *stashed stack* at the end (1.20 used one base stack for both). The externalized Thoth frame used for
  large splinter loops now carries both, matching Hex 0.12. Saved splinters from a 1.20 world won't carry over.
- Continuation frames are encoded with Hex 0.12's typed frame codec; the externalized frame keeps its NBT under
  `data`.
- Ravenmind is an image component in Hex 0.12 (was userData NBT).
- Block `use()` became `useItemOn`/`useWithoutItem` in 1.21; the old logic runs from `useItemOn` (called for each
  hand under the same conditions as before). The Intent Relay forwards interactions the same way.
- Mind Vault drops: the 1.20 `copy_nbt` loot function no longer exists. The block entity now exports its data as
  `minecraft:block_entity_data` and the loot table copies that with `copy_components`; it is restored on placement.
- Staff attribute bonuses use 1.21 id-based modifiers (`manifestation:staff_grid_zoom`, `manifestation:staff_ambit`);
  the empowered staff's ambit bonus replaces the base one, as upstream's reused UUID did.
- Menu and Equation Synthesizer screens draw the 1.21 (blurred) background once, before their panels.
- Added `hexcasting.iota.manifestation:*` (+ `.desc`) lang keys, which Hex 0.12's mishap messages use.

## Tested (dedicated server + client)
- Intent menu (list) opened from a trinket; clicking a button dispatched its actions into the staff session.
- Splinter with a Thoth payload, both in one slice and forced across slices (externalized Thoth frame,
  4 iterations, correct results).
- Spell circle rendering with pattern glyphs.
- Corridor portal: renders (tear, rim, end-portal membrane) and teleports.
- Hex Reliquary stores a focus iota; Equation Synthesizer opens with a focus inserted; blocks place and render.
- All recipes load.

Not tested: intent relay, mind vault (storing villagers / flaying), memory crystals, hex trail, equation hex cloud,
permanent threshold frames, grid/radial menus, every menu input widget.

## Staff model fix
The 14 staff item models (`assets/manifestation/models/item/*_staff.json`) had a leftover Blockbench line `"parent": "<own name>"`. Minecraft read it as `minecraft:<name>_staff`, which doesn't exist, and logged an "Unable to load model" warning for each one. The line is also in upstream. The models define all their own elements, textures and display transforms, so the line has been removed.
