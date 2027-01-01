# Lani's Gambit, ported from Hexic

This is **Lani's Gambit** on its own, taken from **Hexic** by **poollovernathan**
(https://modrinth.com/mod/hexic, source https://codeberg.org/poollovernathan/hexic),
ported from Fabric 1.20.1 to NeoForge 1.21.1. It is based on Hexic 2.2.0+91cff48.
All credit for the pattern's design goes to the original author. Hexic is licensed under the
GNU LGPL 3.0 or later, and so is this port (LICENSE, with the GPL it builds on in COPYING).

Hexic is written in Scala on top of its author's own helper library, so this is a rewrite in Java
against Hex Casting 0.12.0-devel-pre-68, not a copy of its code.

Please report problems with this port to the port, not to the original author.

## What it does

`[hex] →` : casts the hex as if from the caster's staff, on the staff's saved stack. The op count
and the cast's image components (the ravenmind, and anything else stored there) go into the staff
cast and come back out, as in Hexic. The pattern is the same as Hexic's
(`wwwedqdqdqdqdqdwdeaqq`, starting north-east).

## Differences from Hexic

- The action ID is `lanisgambit:staffcast` (Hexic's is `hexic:staffcast_factory`). Saved hexes
  store the pattern's shape, so they still match.
- A mishap inside the staff cast is passed out to the outer cast, which is Hexic's default. Hexic's
  option to keep mishaps inside the staff (`hexic.compat.laniSwallowsMishaps`) isn't ported. When a
  mishap is passed out, the staff's saved stack is left as it was before the gambit, and the
  mishap's chat message is shown once, by the outer cast.
- Hexic's old pre-2.x Lani's Gambit and its compatibility pattern aren't ported.
- Like Hexic, casting it from the staff grid itself has little effect, because the staff saves its
  own stack right after the pattern finishes.

## Targets
- Minecraft 1.21.1, NeoForge 21.1.230+
- Hex Casting 0.12.0-devel-pre-68
