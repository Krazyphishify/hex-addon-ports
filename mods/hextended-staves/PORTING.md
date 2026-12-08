# Hextended Staves — NeoForge 1.21.1 port

Unofficial port of [Hextended Staves](https://github.com/abilliontrillionstars/hextended-staves) by
Laniakea (just_laniakea) from Fabric 1.20.1 to NeoForge 1.21.1, against Hex Casting 0.12.0-devel-pre-68
(Jenkins build #68). Ported from upstream commit bc271e8. License: CC0-1.0 (LICENSE, shipped in the jar
as `LICENSE_hextended`).

## Changes
- `@Mod` entry points (common + client). Items, the creative tab, recipe serializers and two data
  components are registered in `RegisterEvent`.
- Item NBT → data components:
  - Drawing orb: Hex 0.12's own focus components (`hexcasting:iota`, `hexcasting:sealed`).
  - Improvised amethyst staves: `hexcasting:media`.
  - Bound spellbook: Hex's spellbook components, plus `hextended:max_pages` and `hextended:book_use_action`.
- Long staves' grid zoom: 1.21 item attribute modifiers on the item properties (main/off hand; the
  extended improvised staff also on the head, as upstream).
- Bound spellbook scrolling: Hex 0.12 scrolls any stack with a selected-page component, so upstream's
  `ShiftScrollListener` and `handleForHand` mixins are gone; one `@WrapOperation` keeps the crafted page
  limit. Its "open the Hex book" action now opens it from the server (upstream called the client-only
  method on both sides).
- Recipes: 1.21 `CraftingInput`/`HolderLookup` API; recipe JSON `result.item` → `result.id`;
  `recipes/` → `recipe/`, `tags/items/` → `tags/item/`, `advancements/` → `advancement/`.
- Advancement `diadem_protect`: the empty `health_used`/`media_generated` conditions Hex 0.12's overcast
  trigger requires; icon in the 1.21 format.
- Book: fixed two ids upstream got wrong (`hextended:long/extended_oak` → `hextended:staff/long/extended_oak`
  in a recipe list, and the `livingwood_staff` icon → `staff/livingwood`).
- Removed: the mixin that only logged "player overcasted!", the empty example mixin and datagen stub.

## Botania staves
Upstream registers ten Botania-material staves (livingwood, manasteel, terrasteel, dreamwood and
elementium, each normal and extended) and ships their textures, but has no item models or English
names for them, so they showed the missing texture. The port adds the 10 models, using the existing
textures and the same parents as the other staves (`item/handheld_rod` and
`staff/long/extended_staff`). It also adds English names that follow the existing naming pattern,
e.g. "Livingwood Staff" and "Extended Livingwood Staff"; those names are the port's own wording.
Upstream has no recipes for them; the port adds them (see below).
They are also added to the `hexcasting:staves` item tag. Without it, Hex Casting's casting screen
closes itself straight away, because it only stays open while a staff from that tag is held.

### Botania staff recipes (new in the port)
These follow the shape of the mod's other staff recipes. The materials are the port's own choice.
- Staff: charged amethyst + 3 twigs + 1 material. Extended staff: the normal staff + 3 twigs + 1
  material.
- Materials: livingwood planks, manasteel ingot, terrasteel ingot, dreamwood planks, elementium
  ingot.
- Twigs: livingwood twigs for livingwood, manasteel and terrasteel; dreamwood twigs for dreamwood
  and elementium.
- Every recipe carries `neoforge:mod_loaded botania`, so without Botania it is skipped silently.
  The Botania page of the "Cross-Mod Staves" book entry, which upstream left empty, now lists
  them.
- Item ids are the original Botania ones (`botania:livingwood_twig` etc.). They have not been
  tested with a real Botania jar. On 1.21.1 NeoForge that would be the unofficial
  "Botania Revived", which keeps the `botania` namespace. The recipe format was tested with
  vanilla stand-in items.

## Bound spellbook and charged amethyst diadem
Upstream had no textures, models or names for either item. The port adds:
- Bound spellbook: textures recoloured from Hex Casting's own spellbook (variant 0; Hex Casting is MIT
  licensed, by petrak@ and contributors) with a purple
  cover, so it can be told apart from Hex's red spellbooks; the colour is the port's choice. It
  shows the same empty, filled and sealed states as Hex's spellbook, using Hex's overlay textures
  and iota colours. Hex's dye variants are not supported.
- Charged amethyst diadem: a new 16x16 texture (gold circlet with an amethyst) drawn for the port.
- English names "Bound Spellbook" and "Charged Amethyst Diadem" (port's wording). The spellbook
  cover still has no name, as upstream.

## Kept as upstream (worth knowing)
- The `staff_name_tweaks` resource pack ("Staff" -> "Wand", "Extended X Staff" -> "X Staff") was
  shipped upstream but never registered, and its language keys were from older Hex Casting and
  Hextended versions, so it did nothing. The port regenerates it for the current keys (English and
  Chinese, keeping the original translations) and offers it as an optional built-in pack, off by
  default: Options > Resource Packs > "Hextended: Staff Name Tweaks".
- Added the missing English name "Spellbook Cover" (port's wording).
- The extended improvised amethyst staff declares 50 dust of capacity, but upstream's code actually
  gives it 30 (it reads the base class's field). The port keeps 30.
- The drawing orb's ambit hook compared positions with `==` upstream, so it never matched; the port
  compares values, which only matches the bound entity's exact position. In practice it still does
  nothing, as upstream.

- 21 staff models had an override that switched to a dyed model while casting. It depended on
  HexGloop's `hexgloop:is_casting` property, which doesn't exist here, so it could never apply.
  It also pointed to `item/dyed/...` while the files are in `item/staff/dyed/...`, which logged 21
  "Unable to load model" warnings. Those override entries were removed. The dyed model files are
  kept, unused, as in upstream.

## Tested (real 1.21.1 client + NeoForge 21.1.268 server)
- [x] Server and client load; all recipes parse; the Hex book builds with no errors
- [x] Holding an extended staff sets grid zoom to 1.15 (1.0 without)
- [x] Bound spellbook with `max_pages=3` stops scrolling at page 3
- [x] Scribe's Gambit writes into the drawing orb, the orb shows its filled overlay, and the orb opens
      the casting grid like a staff
- [ ] Improvised amethyst staff paying for spells, sealing recipes, crafting the bound spellbook
