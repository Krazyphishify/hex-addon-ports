# Third-party code and licenses

This repository contains other people's work. Each part keeps its own license.

## Mods (`mods/`)

| Folder | Author(s) | License | License file |
|---|---|---|---|
| `mods/hexical` | miyucomics | MIT | `mods/hexical/LICENSE` |
| `mods/hexpose` | miyucomics | MIT | `mods/hexpose/LICENSE` |
| `mods/overevaluate` | miyucomics | MIT | `mods/overevaluate/LICENSE` |
| `mods/efhexs` | miyucomics | MIT | `mods/efhexs/LICENSE` |
| `mods/scryglass` | miyucomics | MIT | `mods/scryglass/LICENSE` |
| `mods/hexcellular` | miyucomics | MIT | `mods/hexcellular/LICENSE` |
| `mods/hexdebug` | object-Object | MIT | `mods/hexdebug/LICENSE` |
| `mods/hexintent` | withgallantry | MIT (declared) | none upstream; see below |
| `mods/hexportation` | kineticneticat | MIT (declared) | none upstream; see below |
| `mods/hexstruction` | PetersonE1 | MIT | `mods/hexstruction/LICENSE` |
| `mods/hextended-staves` | abilliontrillionstars | CC0-1.0 | `mods/hextended-staves/LICENSE` |
| `mods/moves-the-mind` | abilliontrillionstars | MIT | `mods/moves-the-mind/LICENSE` |
| `mods/lesser-teleport` | Real-Luxof | CC0-1.0 | `mods/lesser-teleport/LICENSE` |
| `mods/hexcessible` | tizu69 | JSON License | `mods/hexcessible/LICENSE` |
| `mods/moreiotas` | Talia-12 (MoreIotas); c-Caelum (NeoForge port) | MIT | `mods/moreiotas/LICENSE_MoreIotas.txt` |

**HexIntent and Hexportation** declare `"license": "MIT"` in their upstream `fabric.mod.json` and
Forge metadata, but their repositories have no LICENSE file, so there is no copyright notice to
reproduce. The ports keep `license = "MIT"` and credit the authors. If either project is ever
published, consider asking its author to add a LICENSE file first.

**MoreIotas:** c-Caelum's NeoForge port repository has no license file of its own; the original
MoreIotas (https://github.com/Talia-12/MoreIotas) is MIT, and its license is included and shipped in
the jar.

## Vendored jars (`deps/`)

| Jar | Author(s) | License | License file |
|---|---|---|---|
| Hex Casting 0.12.0-devel-pre-68 (+ sources) | gamma-delta, petrak@ and contributors | MIT | `deps/licenses/hexcasting-LICENSE.txt` |
| PAUCAL 0.7.1-pre-27 | gamma-delta and contributors | MIT | `deps/licenses/paucal-LICENSE.txt` |
| NeoForged Carpet 1.0.8 | gnembon (Carpet); chililisoup (NeoForge port) | MIT | `deps/licenses/neoforge-carpet-LICENSE.txt` |

## Assets made for the port

- Hextended Staves: Bound Spellbook textures are recoloured from Hex Casting's spellbook textures
  (MIT). The Charged Amethyst Diadem texture was drawn for the port.

## Everything else

The scripts, tools, CI configuration and documentation outside `mods/` and `deps/` are under the MIT
License in [LICENSE](LICENSE).
