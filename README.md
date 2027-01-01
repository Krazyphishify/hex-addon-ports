# Hex Casting addon ports for NeoForge 1.21.1

Unofficial ports of 14 [Hex Casting](https://github.com/FallingColors/HexMod) addons to
**Minecraft 1.21.1 / NeoForge**, built against Hex Casting **0.12.0-devel-pre-68**, plus a patched
build of the MoreIotas library they need. Most were ported from their original Fabric 1.20.1
versions; Hexcessible from its Fabric 1.21.1 branch. MoreIotas is c-Caelum's existing NeoForge
port, patched for Hex Casting pre-68. Each mod keeps its original license and credits its authors.

These are not official releases. Please don't report problems with these builds to the original
authors.

## Mods

| Folder | Mod | Original author | License | Upstream |
|---|---|---|---|---|
| [`mods/hexical`](mods/hexical) | Hexical | miyucomics | MIT | [miyucomics/hexical](https://github.com/miyucomics/hexical) |
| [`mods/hexpose`](mods/hexpose) | Hexpose | miyucomics | MIT | [miyucomics/hexpose](https://github.com/miyucomics/hexpose) |
| [`mods/overevaluate`](mods/overevaluate) | Overevaluate | miyucomics | MIT | [miyucomics/overevaluate](https://github.com/miyucomics/overevaluate) |
| [`mods/efhexs`](mods/efhexs) | Special Efhexs | miyucomics | MIT | [miyucomics/efhexs](https://github.com/miyucomics/efhexs) |
| [`mods/scryglass`](mods/scryglass) | Scryglass | miyucomics | MIT | [miyucomics/scryglass](https://github.com/miyucomics/scryglass) |
| [`mods/hexcellular`](mods/hexcellular) | Hexcellular | miyucomics | MIT | [miyucomics/hexcellular](https://github.com/miyucomics/hexcellular) |
| [`mods/hexdebug`](mods/hexdebug) | HexDebug | object-Object | MIT | [object-Object/HexDebug](https://github.com/object-Object/HexDebug) |
| [`mods/hexintent`](mods/hexintent) | HexIntent (mod ID `manifestation`) | withgallantry | MIT¹ | [withgallantry/HexIntent](https://github.com/withgallantry/HexIntent) |
| [`mods/hexportation`](mods/hexportation) | Hexportation | kineticneticat | MIT¹ | [kineticneticat/hexportation](https://github.com/kineticneticat/hexportation) |
| [`mods/hexstruction`](mods/hexstruction) | Hexstruction | PetersonE1 | MIT | [PetersonE1/hexstruction](https://github.com/PetersonE1/hexstruction) |
| [`mods/hextended-staves`](mods/hextended-staves) | Hextended Staves | abilliontrillionstars | CC0-1.0 | [abilliontrillionstars/hextended-staves](https://github.com/abilliontrillionstars/hextended-staves) |
| [`mods/moves-the-mind`](mods/moves-the-mind) | Moves the Mind | abilliontrillionstars | MIT | [abilliontrillionstars/hex-movesthemind](https://github.com/abilliontrillionstars/hex-movesthemind) |
| [`mods/lesser-teleport`](mods/lesser-teleport) | Lesser Teleport | Real-Luxof | CC0-1.0 | [Real-Luxof/Lesser-Teleport](https://github.com/Real-Luxof/Lesser-Teleport) |
| [`mods/lanis-gambit`](mods/lanis-gambit) | Lani's Gambit (just this pattern, from Hexic) | poollovernathan | LGPL-3.0-or-later | [Hexic](https://modrinth.com/mod/hexic) ([source](https://codeberg.org/poollovernathan/hexic)) |
| [`mods/hexcessible`](mods/hexcessible) | Hexcessible | tizu69 | JSON License | [tizu69/hexcessible](https://github.com/tizu69/hexcessible) |
| [`mods/moreiotas`](mods/moreiotas) | MoreIotas (library) | Talia-12; NeoForge port by c-Caelum | MIT | [c-Caelum/Moreiotas-neoforge-1.21.1](https://github.com/c-Caelum/Moreiotas-neoforge-1.21.1) |

¹ Declared as MIT in the mod metadata; the upstream repository has no LICENSE file. See
[THIRD_PARTY.md](THIRD_PARTY.md).

Each mod's `PORTING.md` describes what changed in the port, behaviour differences, and what has
and hasn't been tested in game.

## Building

Requirements: **Java 21** (JDK) and **Python 3.8+**. Gradle is downloaded by each mod's wrapper.

```sh
python3 scripts/build.py              # build all 15 mods (about 10 minutes the first time)
python3 scripts/build.py hexical      # one mod, plus the mods it depends on
```

The finished jars go to `dist/`, with `dist/SHA256SUMS`. On Windows, use `py` or `python` in
place of `python3`.

Copy them into a game instance (the checksums are verified after copying):

```sh
python3 scripts/deploy.py "<instance>/minecraft/mods"
```

The instance also needs the runtime dependencies listed in
[tools/testing/README.md](tools/testing/README.md): Kotlin for Forge, Patchouli, Caelus, Inline,
Cloth Config, Architectury and Carpet.

## Repository layout

```
mods/<mod>/        each mod, imported with full upstream history (git subtree); its own Gradle build
mods.json          the list of mods: upstream repo and commit, license, dependencies (read by scripts)
deps/              pinned third-party jars (Hex Casting, PAUCAL, Carpet) with SHA256SUMS and licenses
scripts/           build.py, deploy.py, sync_upstream.py
tools/testing/     how the mods are tested, plus helpers
tools/porting/     Yarn → Mojang renaming helpers used for porting
.github/workflows/ CI: builds everything on every push and pull request
```

## Maintaining

See **[MAINTAINING.md](MAINTAINING.md)**: day-to-day workflow, releasing, merging upstream changes,
updating Hex Casting, and known issues.

## License

Each folder under `mods/` is under its own license (see the table above and each folder's license
file). The jars in `deps/` are under their own licenses (`deps/licenses/`). Everything else in this
repository (scripts, tools, CI and documentation) is under the MIT License in [LICENSE](LICENSE).
