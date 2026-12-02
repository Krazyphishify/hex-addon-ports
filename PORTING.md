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
The staves still have no recipes, as upstream.

## Kept as upstream (worth knowing)
- **Unfinished upstream:** the bound spellbook and the charged amethyst diadem
  have no item models or names yet, so they show the missing texture and a raw name. The
  `staff_name_tweaks` resource pack is shipped but, as upstream, not registered.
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
