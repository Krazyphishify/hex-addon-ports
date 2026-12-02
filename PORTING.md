# Unofficial NeoForge 1.21.1 port

This branch (`neoforge-1.21.1`) is an unofficial port of **EfHexs** by **miyucomics**
(https://github.com/miyucomics/efhexs) from Fabric 1.20.1 to NeoForge 1.21.1.
All credit for the mod's design, code and assets goes to the original author.
The original MIT license (LICENSE, Copyright (c) 2026 Miyu) applies unchanged to this port.

Please report port-specific bugs to the port, not to the original author.

## Targets
- Minecraft 1.21.1, NeoForge 21.1.230+
- Hex Casting 0.12.0-devel-pre-68 (Jenkins build, jar in `libs/`)
- MoreIotas 0.1.1 (required; see below)

## Which upstream version this is
Upstream's latest commits (1670964 onward, Sept 2026) are a rewrite in progress that removed every
pattern except Audio Reflection, while the book still documented the old ones. This port keeps the
newer sound iota and client->server streaming, and brings back all the patterns from the last full
version (b4e5585, March 2026):

| Pattern | id |
|---|---|
| Haunt | `set_target` |
| Audio Reflection | `get_sounds` |
| Play Sound | `play_sound` |
| Particulate Reflection | `get_particles` |
| Conjure Particle | `play_particle` |
| Conjure Dust / Sparkly Dust / Debris / Sediment / Fragments / Media | `play_dust_particle`, `play_dust_transition_particle`, `play_block_particle`, `play_falling_dust_particle`, `play_item_particle`, `play_hex_particle` |
| Conjure Fume | `play_potion_effect` |
| Conjure Supply | `play_item_pickup` |

The six "Conjure Dust ... Media" variants were written but commented out upstream (their book pages
were live). They are enabled here, built from upstream's commented code.

## Dependency: MoreIotas
Upstream read particle/sound/block ids and item stacks with Hexpose 1.x's identifier and item stack
iotas. Hexpose 3 no longer has an identifier iota and gets item stacks from MoreIotas, so this port uses
MoreIotas directly: ids are **string iotas** (e.g. `"minecraft:flame"`), and Particulate Reflection
returns strings. Play Sound also takes a sound iota from Audio Reflection.

## Status (real 1.21.1 client + NeoForge 21.1.268 server)
- [x] Hex book opens with all EfHexs entries; every book op_id is registered
- [x] Audio Reflection casts (empty list here: the test machine has no audio device)
- [x] Particulate Reflection returns the particle types seen, as strings
- [x] Conjure Fume, Conjure Dust and Conjure Particle (with `"minecraft:heart"`) reach the client and
      spawn (confirmed by the particle showing up in Particulate Reflection)
- [x] Haunt casts with a list of entities
- [ ] Haunt hiding effects from a second player (needs two clients)
- [ ] Play Sound, Conjure Supply, Sparkly Dust, Debris, Sediment, Fragments, Media (not cast yet)

## Behaviour differences from the Fabric 1.20.1 version
- Effects are sent when the spell resolves. Upstream queued them and only sent the queue when Haunt was
  cast (its end-of-cast flush was commented out), so without Haunt nothing showed up.
- Effects go to players tracking that chunk (narrowed by Haunt), each as its own payload, instead of
  upstream's per-chunk batch stream. Particles are created with zero speed and then given the exact
  velocity, as upstream did.
- Haunt's list lives in a registered image component (`efhexs:targets`) instead of
  `CastingImage.userData`, which Hex 0.12 removed.
- Conjure Fume uses 1.21's colored `entity_effect` particle (1.20 passed the color as the velocity).
- Conjure Sparkly Dust: the number is the particle's scale (as in upstream's code); the book's
  "number of seconds" wording is upstream's.
- The client reports the last 16 unique particle types and sounds (as the book says), only when they
  change. The current upstream sent 128 full particle records every tick.
- The sound iota type is registered (`efhexs:sound`); it was missing upstream.
- The pitch field carries the real pitch (the original sent the volume twice).
- `subtitle.efhex.sound_iota` uses `%s` instead of `%d`, which Minecraft's translations don't support.
- A particle that fails to spawn (no provider) no longer crashes the client.
