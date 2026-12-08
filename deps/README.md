# deps/

Third-party jars that the mods compile against but that are not on a stable Maven repository.
They are committed here (pinned and checksummed) so that every build is reproducible, even after
the CI servers that published them prune old builds.

`scripts/build.py` checks every jar against `SHA256SUMS` and stages the ones each mod needs into
that mod's `libs/` folder. Nothing else in the repository should contain copies of these jars.

| File | What it is | Source | License |
|---|---|---|---|
| `hexcasting-neoforge-1.21.1-0.12.0-devel-pre-68.jar` | Hex Casting 1.21.1 dev build #68 | https://ci.blamejared.com/job/petrakat/job/Hexcasting/job/1.21/68/ → `Neoforge/build/libs/` | MIT, `licenses/hexcasting-LICENSE.txt` |
| `hexcasting-neoforge-1.21.1-0.12.0-devel-pre-68-sources.jar` | Sources for the above (for IDE navigation only; not used by builds) | same build | MIT |
| `paucal-0.7.1-pre-27+1.21.1-neoforge.jar` | PAUCAL 1.21 build #27 (Hex Casting's library) | https://ci.blamejared.com/job/petrakat/job/PAUCAL/job/1.21/27/ | MIT, `licenses/paucal-LICENSE.txt` |
| `neoforge-carpet-1.21.1-1.0.8+v251027.jar` | NeoForged Carpet 1.0.8 by chililisoup (required by Moves the Mind) | https://modrinth.com/mod/neoforge-carpet (source: https://github.com/chililisoup/neoforge-carpet) | MIT, `licenses/neoforge-carpet-LICENSE.txt` |

Most mods pull PAUCAL from `maven.blamejared.com` themselves. The jar here is only staged for
`mods/moreiotas`, whose build reads it from `libs/`.

Jars produced inside this repository (MoreIotas, Hexpose, Hexical) are **not** kept here.
`scripts/build.py` builds them first and stages the fresh jars for the mods that need them.

## Updating a dependency

1. Download the new jar and put it here, removing the old one.
2. Update `SHA256SUMS` (`sha256sum *.jar > SHA256SUMS` on Linux/macOS/Git Bash).
3. Update the file name in `mods.json` (`deps` section) and, if the version is part of the file
   name the mod's `build.gradle` uses, in that mod's `gradle.properties`.
4. Run `python3 scripts/build.py` and fix whatever the new version breaks.
