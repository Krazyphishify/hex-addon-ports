# Maintaining

This guide covers how the repository works, and how to change, build, test, release and update
the mods. Handed over from @Krazyphishify to @CimTS in December 2026.

## Targets

| | Version | Where it is set |
|---|---|---|
| Minecraft | 1.21.1 | each `mods/<mod>/gradle.properties` |
| NeoForge | 21.1.230+ (tested on 21.1.268) | each `mods/<mod>/gradle.properties` |
| Java | 21 | toolchain in each `build.gradle` |
| Hex Casting | 0.12.0-devel-pre-68 | `deps/`, `mods.json`, `hexcasting_version` in each `gradle.properties` |
| PAUCAL | 0.7.1-pre-27 | `deps/`, `paucal_version` in each `gradle.properties` |
| Kotlin for Forge | 5.x | the Kotlin mods' `gradle.properties` |

Every mod's version ends in `+neoforge-1.21.1`, which marks it as this port and not an upstream
release (e.g. `2.0.0+neoforge-1.21.1`).

## How the repository is put together

- **One folder per mod, each a normal standalone Gradle project.** You can open any
  `mods/<mod>` folder on its own in IntelliJ. Their `build.gradle` files are kept as close to
  upstream as possible, to make upstream merges easier.
- **Full history.** Each mod was imported with `git subtree`, so `git log -- mods/hexical` shows
  the original authors' commits followed by the port commits. Upstream changes can be merged in
  later (see below).
- **`mods.json` is the source of truth** for each mod's upstream repo and branch, the last
  upstream commit merged (`base`), license, and which jars it needs (`needs`). The scripts read it.
  If you add a mod or a dependency, update it there.
- **Dependencies live in `deps/` only**, pinned by SHA-256. `scripts/build.py` copies what each mod
  needs into `mods/<mod>/libs/`, which is git-ignored. Never commit jars into a mod folder.
- **Mods that depend on each other are built from source.** Hexpose and Hexical need MoreIotas;
  Hexical and Overevaluate need Hexpose; HexDebug and HexIntent need Hexical. `build.py` builds
  them in the right order and hands the fresh jars to the next mod. Their `build.gradle` files
  match these jars by pattern (`hexpose-*.jar`), so version bumps don't break the consumers.

## Day-to-day workflow

1. Branch from `main`: `git switch -c hexical-fix-specks`.
2. Change the code in `mods/<mod>/`.
3. Build it, plus anything that depends on it if you changed an API:
   `python3 scripts/build.py hexical` (add `--only` to skip rebuilding its dependencies).
4. Test in game (see [tools/testing/README.md](tools/testing/README.md)).
5. If behaviour changed, update that mod's `PORTING.md`. If the change needs a new release of the
   jar, bump `mod_version` in its `gradle.properties` (keep the `+neoforge-1.21.1` suffix).
6. Commit with the mod name first, e.g. `hexical: fix speck synced data`, and open a pull request.
   CI builds all mods; merge when it is green.

To run a single mod in a dev client: `cd mods/<mod> && ./gradlew runClient` (run
`scripts/build.py <mod>` once first so its `libs/` is populated).

## Releasing

CI builds every mod on each push and pull request; the jars are attached to the workflow run as
an artifact (Actions → the run → "mod-jars").

**Every merge to `main` publishes a release automatically**, named after the date (`v2026.12.14`;
a second merge the same day becomes `v2026.12.14.2`, and so on). Merges that only touch `*.md` files
don't build or release. So the normal flow is: open a pull request, wait for CI to go green, merge.

To publish a release with a name of your choice instead, either:

- **From the website:** Actions → Build → Run workflow. Leave the branch as `main`, enter a tag
  such as `v2026.12.10` in "Publish a release with this tag", and run it. Or
- **From git:** tag a commit on `main` and push the tag:

  ```sh
  git tag v2026.12.10
  git push origin v2026.12.10
  ```

Either way the `Build` workflow builds everything and creates a release for that tag with every
jar and `SHA256SUMS` (tags must start with `v`). If a release for that tag was already made on the
website, the workflow attaches the jars to it instead. The tag is a snapshot of the whole set; individual mod versions come from their
`gradle.properties`.

## Pulling in upstream changes

```sh
python3 scripts/sync_upstream.py status            # how many new upstream commits each mod has
python3 scripts/sync_upstream.py status hexical    # the list for one mod
python3 scripts/sync_upstream.py merge hexical     # git subtree pull, then records the new base
```

Upstream (except Hexcessible) is still **Fabric 1.20.1**, so a merge brings in Fabric/Yarn code.
Expect conflicts in files the port touched, and new code that has to be ported:

1. Resolve the conflicts in favour of the NeoForge code, carrying over the intended upstream change.
2. Port new or changed code: Yarn → Mojang names (`tools/porting/` can do the bulk), Fabric API →
   NeoForge events, NBT → data components, Hex 0.11 → Hex 0.12 API. The existing port is the best
   reference: `git log -p -- mods/<mod>` after the import shows how each kind of change was done.
3. Build, test, update `PORTING.md`, and commit the merge plus the updated `mods.json`.

If upstream ever publishes its own NeoForge 1.21 version, compare against it before merging. It
may be simpler to switch to it and drop the port.

## Updating Hex Casting (or PAUCAL)

1. Download the new jar (Jenkins: https://ci.blamejared.com/job/petrakat/job/Hexcasting/job/1.21/)
   into `deps/`, delete the old one, and regenerate `deps/SHA256SUMS`.
2. Update the file name in `mods.json` → `deps`, and `hexcasting_version` in every
   `mods/*/gradle.properties`:
   `grep -l "hexcasting_version" mods/*/gradle.properties`.
3. `python3 scripts/build.py` and fix compile errors. Hex's dev builds change APIs between builds.
4. Test in game, especially pattern registration (see the next section).

## Patterns

Hex keeps only one action per pattern shape, and if two mods register the same shape, the server
and client can pick different ones. After adding or changing a pattern:

- `python3 tools/testing/patcheck.py <signature>` checks the shape can be drawn.
- Search all jars in the pack for the signature string.
- Check the server log: `grep "same signature" logs/latest.log` must print nothing.

## Known issues and decisions

These are deliberate, or known and not yet fixed. Details are in each mod's `PORTING.md`.

- **Hexpose: Conjuring Distillation has a new pattern**, `wddwaqawa` (start NORTH_WEST), the
  mirror of Conjuring Purification. The upstream shape collided with Hexical's Appendage
  (`absorb_arm`).
- **Hexical: specklike synced data was fixed in the port.** Upstream registered all synced values
  on the base class, which on 1.21 broke specks and meshes once a strand existed.
- **Overevaluate:** pushing to a Soroban leaves the number on the stack. This is upstream
  behaviour and was kept on purpose.
- **Hextended Staves:** the Botania staves, Bound Spellbook, Charged Amethyst Diadem and Spellbook
  Cover were unfinished upstream. The port added models, textures, names and Botania recipes. The
  recipes use the original Botania item IDs, which match Botania Revived's source, but were never
  tested with Botania installed. The optional "Staff Name Tweaks" resource pack was rebuilt for
  current keys.
- **Hexcellular:** worlds from the Fabric version are not converted. Its Hexal
  `illegal_interworld` tag is unused by the Hexal NeoForge build tested.
- **HexIntent and Hexportation** declare MIT but have no LICENSE file upstream; see
  [THIRD_PARTY.md](THIRD_PARTY.md).
- **Not yet tested in game:** many features, listed per mod at the end of each `PORTING.md`.

## Repository settings (recommended)

- Protect `main`: require a pull request and the `Build` check to pass before merging.
- Keep the repository private unless every license allows publishing. All mods here do (MIT, CC0,
  JSON License), but publishing unofficial builds of other people's mods is a courtesy question
  as much as a legal one, so ask the authors first.
