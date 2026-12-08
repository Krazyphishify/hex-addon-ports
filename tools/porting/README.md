# Porting helpers (Fabric 1.20.1 → NeoForge 1.21.1)

Best-effort text rewriters used to port these mods from Yarn names (Fabric) to Mojang names
(NeoForge). They get the bulk of the renaming done; **always compile afterwards and fix the rest by
hand.** They are most useful when merging a large upstream change (see `MAINTAINING.md`).

| Script | What it does |
|---|---|
| `yarn2moj.py` | Builds a Yarn→Mojang table, then rewrites class and member names in Kotlin/Java source. Classes are exact; members are renamed only when unambiguous for the Minecraft classes a file imports (and their supertypes). Never renames names that library jars or the mod itself declare. Handles Kotlin property syntax (`.world` → `level()`) and keyword backticks (`isOf` → `` `is` ``). |
| `expand_wildcards.py` | Expands Yarn wildcard imports (`import net.minecraft.block.*`) into explicit Mojang imports. Run before `yarn2moj.py apply`. |
| `jarhier.py` | Dumps the `net.minecraft` class hierarchy (class → superclass + interfaces) from a jar, for `yarn2moj.py`. |
| `fixloop.py` | Reads Kotlin compiler errors (`Unresolved reference 'x'`) and renames at those exact positions. Run, compile, repeat. |
| `ovr.py` | Renames commonly overridden methods (`appendTooltip` → `appendHoverText`, …) whose names `yarn2moj.py` can't infer from imports. |

## Generated tables are not committed

`yarn2moj.py` and `jarhier.py` need two JSON tables that are generated from Mojang's official
mappings and the Minecraft jar. Mojang's mapping license doesn't allow redistributing them, so they
are git-ignored. Regenerate them locally:

1. **Yarn mappings:** download `yarn-1.20.1+build.10-v2.jar` from https://maven.fabricmc.net/net/fabricmc/yarn/1.20.1+build.10/
   and extract `mappings/mappings.tiny`.
2. **Mojang mappings:** in the 1.20.1 version JSON from Mojang's launcher manifest
   (https://piston-meta.mojang.com/mc/game/version_manifest_v2.json), download the `client_mappings`
   file and save it as `mojmap-1.20.1.txt`.
3. **1.21.1 class hierarchy:** any mod's Gradle build here leaves the merged NeoForge/Minecraft jar
   in the Gradle cache (search `~/.gradle` for `neoforge-21.1.*-merged.jar` or similar).

```sh
python3 yarn2moj.py build mappings.tiny mojmap-1.20.1.txt yarn2moj-1.20.1.json
python3 jarhier.py <merged-1.21.1.jar> hier-1.21.1.json
python3 expand_wildcards.py yarn2moj-1.20.1.json <mod>/src/main
python3 yarn2moj.py apply yarn2moj-1.20.1.json <mod>/src/main hier-1.21.1.json ../../deps/hexcasting-*.jar --report report.txt
```

The exact jar names in step 3 depend on the ModDevGradle version. Find the one with
`net/minecraft/` classes in Mojang names.
