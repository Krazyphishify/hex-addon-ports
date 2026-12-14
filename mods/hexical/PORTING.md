# Unofficial NeoForge 1.21.1 port

This branch (`neoforge-1.21.1`) is an unofficial port of **Hexical** by **miyucomics**
(https://github.com/miyucomics/hexical) from Fabric 1.20.1 to NeoForge 1.21.1.
All credit for the mod's design, code and assets goes to the original author.

License: MIT (upstream `LICENSE`, shipped in the jar as `LICENSE_hexical`).

Please report port-specific bugs to the port, not to the original author.

Ported from upstream commit 75642dfc6 (`main`).

## Targets
- Minecraft 1.21.1, NeoForge 21.1.230+
- Hex Casting 0.12.0-devel-pre-68 (Jenkins build, jar in `libs/`)
- Hexpose (NeoForge port) and MoreIotas (NeoForge port rebuilt for Hex #68), jars in `libs/`, required as upstream
- Patchouli (already required by Hex Casting)
- Kotlin for Forge 5.x
- Player Animator `2.0.4+1.21.1` (bundled with jarJar, so it does not need installing separately)

## How the port is put together
Upstream source was converted from Yarn to Mojang names with a script, then fixed by hand. `src/client` was merged
into `src/main`, and the generated resources were merged into `src/main/resources`. Upstream's data generators and
EMI integration were not ported (EMI has no 1.21.1 NeoForge build used here).

Small shims in `miyucomics.hexical.neoforge` stand in for the Fabric APIs upstream used:
- `HexicalRegistrar`: queues upstream's `Registry.register` calls and flushes them in `RegisterEvent`. Because
  blocks, items and entity types can only be built while registries are open, Hexical's content objects are first
  touched from the first `RegisterEvent` (`beforeFirstRegister`), not from the mod constructor.
- `Net`, `fabric/FabricNetShims`, `fabric/ClientPlayNetworking`: Fabric networking. Each upstream channel is its own
  NeoForge payload carrying the same bytes, so the read/write code is unchanged.
- `IotaNbt`: NBT (de)serialisation of iotas, pigments and patterns through Hex 0.12's codecs.
- `StackNbt`, `StackNbtExt`: per-item NBT now lives in the `minecraft:custom_data` component under the same keys.
- `fabric/ResourceReloadShims`: Fabric's `ResourceManagerHelper` (dyeing, flora and prestidigitation data),
  backed by `AddReloadListenerEvent`.
- `fabric/ItemTooltipCallback`: backed by `ItemTooltipEvent`.
- `Registries`: registry access for codecs (server, else client).

## Notable changes
- **Cardinal Components** are gone. "Muted" is a synced NeoForge data attachment (`hexical:muted`). Specks,
  strands, meshes, the hexburst and the gummy use Hex Casting's NeoForge iota/media capabilities.
- **Hex 0.12 API**: codec-based iota types (dye, pigment), `TreeList` stacks, new `Mishap.execute` signature,
  `HexPattern` built from a packed signature (`PatternCompat` rebuilds the old helpers), Hex's items/blocks are
  suppliers. `CastingImage.userData` no longer exists, so the spell circle's "impetus hand" pedestal position is a
  typed image component (`hexical:impetus_hand`).
- **Media jar**: its data is now the `minecraft:block_entity_data` component instead of `BlockEntityTag` NBT. The
  item renderer is a NeoForge client item extension.
- **Transmuting recipes**: same JSON format, read with codecs. Upstream's optional per-item `"nbt"` field became
  `"components"` (1.21 stacks have no NBT). None of Hexical's own recipes use it.
- **Lei**: `ArmorMaterial` is now a record; the values and the texture location
  (`minecraft:textures/models/armor/lei_layer_1.png`) are unchanged. The scrying zoom modifier is keyed by id.
- **Access widener** translated to `META-INF/accesstransformer.cfg` (plus Parrot pitch and Wolf/Cat collar setters,
  which are private in 1.21).
- **Action tags** moved to `data/hexcasting/tags/hexcasting/action/` (1.21 tag folder layout); without this the
  great-spell and per-world-pattern tags did not apply.
- **Mixins**: all targets re-pointed at Mojang names and 1.21 signatures (e.g. `onUse` → Hex's `use` helper,
  `drawHeart` → `renderHeart`, `damage`/`tryUseTotem` → `hurt`/`checkTotemDeathProtection`).
- Fabric events → NeoForge: world render (`RenderLevelStageEvent`), tick, respawn (`PlayerEvent.Clone`),
  login/dimension change, chat decoration (Babelbug → `ServerChatEvent`), mouse scroll, POI registration,
  shader and extra model registration.

Small behaviour notes (choices I made where the old API had no direct equivalent):
- Babelbug: upstream cancelled a chat message by returning null when the hex left an empty stack; the port cancels
  the `ServerChatEvent` instead.
- Mage hand on entities passes the hit position relative to the entity (what vanilla does), where upstream passed
  the absolute position. Block use goes through the game mode's `useItemOn`, which fires NeoForge's block event and
  then tries the block and the item like upstream's steps.
- Packets upstream sent through `ServerLevel.sendParticles(player, false, ...)` (private in 1.21) go to players
  within 32 blocks, the same range that method used.
- Toasts: `toasts.png` was split into sprites; the toast background is `toast/recipe`, the region upstream drew.
- English names for the dye and pigment iota types (`hexcasting.iota.hexical:dye` / `:pigment`) were added by the
  port; upstream had none.

## Known issues
- None known. (The absorb arm / Hexpose clash was fixed by giving Hexpose's pattern a new shape;
  see Hexpose's `PORTING.md`.)

## Fixes beyond upstream
- **Speck, strand and mesh synced data:** upstream registered the subclasses' synced values under
  `BaseSpecklike`. On 1.21 that shares one slot counter, so after the first strand or mesh was
  created, new or loaded specks and meshes failed with "has not defined synched data value" (and the
  other way round). Each value is now registered under the class that owns it, which also removes the
  `defineId called for ...` warning.
- A speck saved or summoned without text keeps its empty default instead of failing to load.
- Added the missing English name for the strand entity ("Strand", the port's wording).

## Restored features (removed upstream after 2.0.0-e0d7ef9)

Upstream removed several features between `e0d7ef9` (Sept 2025) and the `75642dfc6` base of this
port. They are being restored from the last upstream commit that had them, keeping their original
pattern names and signatures (tracked in issue #1).

| Feature | Restored from | Patterns |
|---|---|---|
| Hallucinate Pling / Click, plus the "Only In My Head" advancement | `bcb199f72^` | `pling` `eqqqada` NE, `click` `eqqadaq` NE |
| Export Media | `95945018c^` | `create_dust` `eaqwedqdqddqqwae` SW |
| Simulate Firework | `81bb43460^` | `simulate_firework` `dedwaqwqqwqa` SW |
| Mage blocks (Mage Block, 4 modifiers, DIY Conjuring advancement) | `6975c3afa^` | `conjure_mage_block` `dee`, `reset_mage_block` `deeeaw`, `modify_block_bouncy` `deeqa`, `modify_block_ephemeral` `deewwaawd`, `modify_block_energized` `deewad`, `modify_block_volatile` `deewedeeeee` (all NW) |
| Animated scrolls (3 sizes, transmuted from Hex scrolls for 10000 media) | `740795122^` | `normalize_scroll` `wqwawqwqawawa`, `age_scroll` `wqwawqwqawwddwwa`, `vanish_scroll` `wqwawqwqaqqa`, `color_scroll` `wqwawqwqawawaedd`, `glow_scroll` `wqwawqwqawawaewdwdw` (all SW) |
| Hopper and Hopper Purification | `b8e535362^` (upstream moved them to FedHex, which has no NeoForge 1.21.1 build) | `hopper` `qwawqwaeqqq` SE, `index_hopper` `qqqeawqwawq` SW |
| Media Log (item, recipe, overlay) | `1a6ab8b5b^` | none |
| Wooleyed effect and Potions of Wooleyeing (plain, long, strong) | `5eec07080^` | none |

Port notes: the hallucinated sounds are sent with `ClientboundSoundPacket` to the caster only.
Simulate Firework reads the star's `firework_explosion` component (upstream read the same fields
from NBT).
Mage blocks: the modifier types are kept in a plain map instead of upstream's custom Fabric
registry (it was only used to look a type up by ID when loading). Upstream's
`ScryingLensOverlaysMixin` is not needed: Hex 0.12 already shows its generic redstone line on
mage blocks. Breaking and cascading moved from `onBreak` to `playerWillDestroy` plus a shared
`MageBlock.shatter`, because 1.21's break hook needs a player and ephemeral blocks break by
themselves.
Animated scrolls: the entity is rebuilt on Hex 0.12's `EntityWallScroll` (a `HangingEntity`) and its
frame renderer; the pattern is drawn with Hex's worldly pattern renderer using its wobbly settings
instead of upstream's 1.20 zappy-line code. Size, state, color, glow and pattern are synced entity
data, so no custom spawn packet is needed. The item keeps upstream's custom-data keys (`pattern`,
`state`, `color`, `glow`); the pattern is now stored with Hex's `HexPattern` codec. One behaviour
change: writing a pattern to a placed scroll with Chronicler's Gambit now also updates the scroll it
drops when broken (upstream only changed the placed entity, so the dropped item kept the old pattern).
Hopper: the endpoints are a straight port to Mojang names (`Container`, `WorldlyContainer`). Chest
boats and chest/hopper minecarts are vanilla `Container`s on 1.21.1, so upstream's
`ListBackedInventory` is gone; armor stands go through their equipment slots because 1.21.1 keeps
their item lists private. Block inventories are found through the vanilla `Container` interface, as
upstream did, so modded blocks that only offer NeoForge's item-handler capability are not sources
or destinations. Dropped items are updated with `setItem` so the change reaches clients. Hopper
Purification shows empty slots as Null: upstream used the Fabric MoreIotas' `createOptimized`, which
the NeoForge MoreIotas lacks, and Null for empty slots is my reading of what it did, not something I
could check. One small fix: a simulated deposit into an empty wristpocket is now capped at the stack
size, as the real deposit already was.
Media Log: the overlay never appeared in upstream builds after `cb1b75579` (Aug 2025, before the
`e0d7ef9` build this port's users had). Splitting the client sources dropped the code that started
the fade-in. The port starts it from the client tick whenever the player is using a Media Log.
Other changes:
- The item has a 72000-tick use duration, like a bow, so holding it keeps the overlay open.
- The placeholder dot for an empty pattern slot is drawn at radius 2 instead of 0.2; upstream's dot
  was too small to see.
- The overlay uses NeoForge's `RenderGuiEvent.Post` and Hex 0.12's `PatternRenderer`.
- The mishap stack is saved at the start of `CastingVM.performSideEffects` (upstream hooked the
  mishap's `performEffect` call; the image is the same at both points).
- The mishap message comes from a new `PlayerBasedCastEnvMixin` on `sendMishapMsgToPlayer`, as
  upstream.
- The recipe uses 1.21's `result.id`.
- The texture is upstream's `media_log.png`; upstream later renamed it `mept_log.png`, and that
  file is unused here.
Wooleyed: the effect is registered normally and the three potions are built inside the potion
`RegisterEvent` (new `HexicalRegistrar.registerLater`), because 1.21's `MobEffectInstance` needs the
effect's holder already bound. Brewing moved from Fabric's `BrewingRecipeRegistry` to NeoForge's
`RegisterBrewingRecipesEvent`. The book entry's potion icon uses 1.21 component syntax.
The effect's hooks are as upstream:
- Wooleyed stops overcasting.
- A strong dose forbids great spells; a plain dose allows them.
- It shows the amethyst hearts.
Upstream later moved the amethyst hearts to the Lei, so here either one shows them.
Restored together with it: the same upstream commit also removed the Lei's protection from
overcasting, though the Lei's book page still says it prevents it. The restored `canOvercast` hook
checks the Lei as well as Wooleyed, as it did before that commit. The Analyzing enchantment, removed
in the same commit, is not part of this work.

Deliberately **not** restored:
- **Tchotchke:** by Sept 2025 it was only a stub that turned old Fabric-world Tchotchkes into charmed
  sticks (Tchotchkes became charms in May 2025). It had no texture, recipe or creative-tab entry, so
  on 1.21.1 there is nothing for it to convert.
- **Name Item / Describe Item:** upstream moved them to Hexpose (`96c684b9b`), which registers the
  same patterns.

## Tested (dedicated server + client, 1.21.1 NeoForge)
Mod loads on both sides. No mixin errors at startup or when opening the casting GUI, summoning a sniffer,
wandering trader and cat, and casting Erase (the spell circle and akashic shelf mixins were not exercised).
Specks (with text), confetti, sparkle, lesser sentinels (render + resync on join), shaders on/off, wristpocket
(saved to player data), mute / is-mute, prestidigitation on a hex candle, media jar (insert media, transmute
obsidian via recipe, break → item keeps its media), pedestal holding and rendering an item, recipes loading,
hex candle / sentinel bed / pedestal / jar block rendering.
Restored features: Hallucinate Pling and Click (cast from a trinket; both grant "Only In My Head"),
Simulate Firework (rocket carries the star's explosion and flight duration; mishap without a star),
Export Media (mishap when cast outside a spell circle). No pattern clashes logged on either side.
Mage blocks: conjured two from trinkets; Energized 7 stored and lit an adjacent redstone lamp; Reset
cleared it (lamp off); Volatile + Ephemeral 200 ticks broke the block when the timer ran out and took
its neighbour with it; Bouncy bounced the player repeatedly; Scrying Lens shows "Energized: 7"; DIY
Conjuring granted. No pattern clashes logged.
Animated scrolls: placed a large scroll holding a pattern on a wall; the pattern animates. Age,
Vanish, Dye Ink (red) and Illuminate Ink (bright at night) each changed it as expected; Chronicler's
Gambit wrote a new pattern. Everything survived a server restart. Breaking it in survival dropped a
scroll with the pattern, state, color and glow, and placing that again restored them. The item
tooltip shows the pattern in its color on the ancient background. All three transmuting recipes
load. Casting Age Scroll on the player gives the "needs an animated scroll" mishap. No pattern
clashes logged.
Hopper: chest to caster moved both stacks; caster slot 1 to chest slot 7 put the stack in slot 7;
Hopper Purification on that chest listed 27 entries with the cobblestone at index 7; caster slot 2
into the world 5 blocks away dropped the diamonds there; wristpocket (-1) to caster and caster slot
to wristpocket both moved their stacks (and nothing moved while the wristpocket held a different
item); slot 90 gave the "does not fit" mishap; coal into a furnace through a raycast went into its
input slot. No pattern clashes logged.
Media Log: a trinket that mishapped recorded its 5 patterns, the stack (3 iotas) and the mishap
message in the caster's saved data. Holding the Media Log shows all three in the overlay, with
placeholder dots for the empty slots; the log was still there after the client reconnected. The
recipe loads.
Wooleyed: an Awkward Potion with a Periwinkle brewed into a Potion of Wooleyeing, and glowstone
turned that into the strong one. With the overcast advancement granted, an overcosting Hextito
killed the player. With Wooleyed, or with a Lei worn, the same Hextito only gave the "needed more
media" mishap and health stayed at 20. Strong Wooleyed made a great spell (Summon Lightning) fail
with the enlightenment mishap; with plain Wooleyed it cast without a mishap. The HUD shows amethyst
hearts and the effect icon while Wooleyed is active.
Release check (2.1.0): none of the 17 restored signatures appears in any other jar of the Test Pack
(32 jars scanned), and the server and client logged no "same signature" warnings. HexDebug and
HexIntent were rebuilt against the 2.1.0 jar and loaded with it.

## Hex Casting workaround: item iotas with enchantments (issue #9)

Hex Casting 0.12.0-devel-pre-68 saves the staff's stack (`ForgeXplatImpl.setStaffcastImage` /
`getStaffcastVM`) and spell circles' images (`CircleExecutionState.save` / `load`) with plain
`NbtOps`, without registry access. An item iota whose stack holds registry-backed data, such as an
enchanted tool, then fails with "Can't access registry ... minecraft:enchantment". The server never
answers the staff and the pattern stays grey. Hopper Purification on an inventory holding an
enchanted tool triggered it, but any item iota of such a stack does.

`HexImageRegistryOpsMixin` swaps in registry-aware ops for those four calls only. No newer Hex
build or branch fixed this as of 10 December 2026 (build #68 is still the latest). Remove the
mixin once Hex serialises these with registry access itself.

Tested: with a staff, Hopper Purification on an inventory holding an Efficiency V / Unbreaking III
diamond pickaxe now returns the list. Drawing another pattern afterwards (which reloads the saved
stack) works and the server logs no error. Not tested: spell circles.

## Not tested

- Export Media inside a real spell circle (only the "requires a spell circle" mishap outside one was tested).
- Animated scrolls: copying a pattern from an akashic bookshelf by using the scroll on it, the transmuting recipes in an actual media jar, and the small and medium sizes on a wall (only the medium's tooltip and the large on a wall were checked).
- Wooleyed: the long (redstone) potion, splash/lingering/tipped-arrow variants, and staff casting.
- Media Log: mishaps from a staff (only a trinket was used); the crafting recipe in a crafting table.
- Hopper: armor stands, item frames, dropped items as a source, chest boats and minecarts, the ender chest (Null), and face-specific access to a sided block such as a furnace's fuel slot.
Lamps and wishes, grimoires, charms and charmed-item input, driver dots, telepathy keybinds, evocation, magic
missile, spikes, strands and meshes, conjured flora / dyeing (data loads, spells not cast), spell circle "absorb
arm" (blocked by the clash above), patchouli pages added by Hexical, curio models and handbell animation, toasts,
redstone pins, sniffer compelling, block mimicry ops.

## Mage Hand restored to 2.0.0 (issue #16)

Upstream later rewrote Mage Hand as a 4-argument fake-player spell (item entity or null, position,
rotation, sneak; pattern `dqq` NW). Players asked for the 2.0.0 behaviour back, so the port uses
the `e0d7ef9` version: pattern `aaqqaeea` WEST, one argument (an entity or a vector), uses the item
in the caster's wristpocket (or a bare hand if it is empty), player casters only, about one Amethyst
Dust. The book entry and en_us/zh_cn text are the 2.0.0 ones. 1.20's `Block.onUse` is split in
1.21.1 into `BlockState.useItemOn` and `useWithoutItem`; the port calls both in that order before
falling back to the item's own `useOn`, which is what 1.20 did in one call. Upstream's
`FakeInteractionUtils` was only used by the new Mage Hand and is removed.
Tested in game: an empty wristpocket flips a lever at the given position, and a bucket in the
wristpocket milks a cow given as an entity (the wristpocket then holds a milk bucket).
