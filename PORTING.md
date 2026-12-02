# Hexportation — NeoForge 1.21.1 port

Unofficial port of [Hexportation](https://github.com/kineticneticat/hexportation) by kineticcat from Fabric
1.20.1 to NeoForge 1.21.1, against Hex Casting 0.12.0-devel-pre-68 (Jenkins build #68). Ported from
upstream commit 7c983e5.

## License
Upstream declares **MIT** in its `fabric.mod.json` and Forge `mods.toml`, but the repository has no LICENSE
file (so no copyright line to reproduce). The port keeps `license = "MIT"` and credits kineticcat; it does
not add a LICENSE file of its own.

## Changes
- Upstream was an Architectury project whose working code was all in the Fabric module (the Forge module
  only had an empty config). The port is one NeoForge module; the empty config classes are gone.
- **Storage access:** the Fabric Transfer API (items, fluids) and Tech Reborn's energy API are replaced by
  NeoForge block capabilities (`IItemHandler`, `IFluidHandler`, `IEnergyStorage`), using
  simulate-then-execute instead of transactions.
- **Fluid units are millibuckets** (1000 per bucket) instead of Fabric droplets (81000 per bucket), both in
  view iotas and in what View Purification: Amount/Capacity return. The book page about units says so.
  Fluid costs are converted so they stay the same per bucket.
- Iotas (`hexportation:conduit`, `hexportation:storageview`) use Hex 0.12 codecs.
- Action tags moved to Hex 1.21's folder (`data/hexcasting/tags/hexcasting/action/`), and
  `can_start_enlightenment` is `can_start_enlighten` (Hex 1.21's name).
- Requires MoreIotas (View Purification: Name returns a string); upstream used it too but didn't declare it.

## Bugs fixed (also in the original)
- Energy: finding the energy storages returned null instead of a pair when one side had none, and the
  callers destructured it, so any conduit without items or fluids errored. It now returns a pair with
  empty sides like items and fluids.
- Slurp/Spit with fluids: when the fluid didn't fit, the original aborted its transaction but still
  removed or placed the fluid block, then committed the aborted transaction. Now nothing changes.
- Spit on an empty source no longer errors.
- Metered Send: the cost skipped the first amount and errored on an empty list.
- Create Conduit with a vector that isn't one block along an axis now mishaps instead of making a conduit
  that couldn't be saved.
- Mishap texts were missing for `invalid_conduit` (the lang file had it under `class.`, which `of` doesn't use) and `non_int_list`.

## Kept as upstream
- Transplace teleports every entity in the source block, players included, with no teleport-immunity check.
- Slurp's cost is priced by the first filled slot of the sink, and a fluid source block is replaced by a
  level-14 flowing block, as upstream.

## Tested (real 1.21.1 client + NeoForge 21.1.268 server, conduit iota given in a focus)
- [x] Send moved 5 of 10 diamonds between two chests
- [x] Source Data lists the chest slots as view iotas
- [x] Spit dropped a chest slot's stack at an open position
- [x] Slurp picked those items up into a chest
- [ ] Create Conduit (a per-world great spell; not drawn in the test), Metered Send, View Purifications,
      Transplace, fluids, energy
