# Testing

There are no automated tests; the mods are tested by loading them in a real game. This is the setup
used for the port.

## 1. Build and copy into a game instance

```sh
python3 scripts/build.py
python3 scripts/deploy.py "<instance>/minecraft/mods"
```

`deploy.py` verifies each copied jar's checksum and warns about other copies of the same mod. The
instance also needs these runtime dependencies (not built here):

| Mod | Version tested | Needed by (declared as required in the jars) |
|---|---|---|
| NeoForge | 21.1.268 (builds target 21.1.230+) | everything |
| Kotlin for Forge | 5.13.0 | everything (Hex Casting itself is Kotlin) |
| Hex Casting | 0.12.0-devel-pre-68 (`deps/`) | everything |
| PAUCAL | 0.7.1-pre-27 (`deps/`) | Hex Casting, MoreIotas |
| Patchouli | 1.21.1-93-NEOFORGE | Hex Casting (the book) |
| Caelus | 7.0.1+1.21.1 | Hex Casting |
| Inline | 1.2.2 | Hex Casting, Hexpose |
| Cloth Config | 15.0.140 | HexDebug, Hexcessible |
| Architectury | 13.x | HexDebug |
| NeoForged Carpet | 1.0.8 (`deps/`) | Moves the Mind (required); also gives fake players for testing |

MoreIotas is built in this repo (`dist/moreiotas-*.jar`); deploy it with the rest. Player Animator
is bundled inside the Hexical jar.

## 2. Dedicated test server (headless, scriptable)

Useful for testing without clicking through the game:

1. Install a NeoForge 21.1.268 server (`java -jar neoforge-21.1.268-installer.jar --installServer`).
2. Put the jars from step 1 in its `mods/` (Carpet included), accept the EULA, and start it with its
   console stdin fed from a named pipe so commands can be scripted, e.g.
   `mkfifo in; tail -f in | ./run.sh nogui > server.log 2>&1 &` then `echo "say hi" > in`.
   Send one command per write; writing several at once can merge lines.
3. Join with a client (any mod's `./gradlew runClient` joins as player `Dev`; put the same jars in
   that mod's `run/mods/`).
4. Drive the player from the console with Carpet: `player Dev hotbar 1`, `player Dev use once`.

Things worth checking after a change:

- `grep "same signature" server.log` must print nothing (two actions with one pattern shape: Hex
  keeps only one, and the server and client may pick different ones).
- `grep -E "ERROR|Exception" server.log`.
- Pattern behaviour: give a trinket with `tools/testing/trinket.py`, use it, and read the result in
  the client log (`[CHAT]` lines) or the screen.
- New pattern shapes: `tools/testing/patcheck.py` (drawable?), then search all jars in the pack for
  the signature string.

Each mod's `PORTING.md` lists what was tested and what wasn't.
