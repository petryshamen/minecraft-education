# HJ Earth Chunk Completion Lab 1.0.0

This is **disposable experiment tooling**, not a Human Journey Core gameplay release.
Do not put its JAR in a Minecraft gameplay installation. Core remains 0.20.3.
No completion capability is wired to Seam View, physical wrapping or datapack activation.

Read [REPORT.md](REPORT.md) for observed evidence and the local runtime blocker.
Read [PREPARATION-DESIGN.md](PREPARATION-DESIGN.md) before considering runtime integration.

## Offline commands on Windows

Use Python 3.11+ and an offline Earth copy. All coordinates below are **chunk** coordinates.
The commands inspect data or create a separate exact-record clone; they never start Minecraft.

```powershell
python -B lab.py inspect --world 'C:\path\to\offline-Earth' '--points=-740,0;50,-250;100,-250;50,-200'
python -B lab.py prepare --world 'C:\path\to\offline-Earth' '--targets=-740,0;50,-250;100,-250;50,-200' --dependencies NATIVE-DEPENDENCIES.json --out 'C:\isolated\earth-completion-lab\sample'
python -B lab.py verify-source --world 'C:\path\to\offline-Earth' --root 'C:\isolated\earth-completion-lab\sample'
python -B lab.py compare --root 'C:\isolated\earth-completion-lab\sample'
python -B -m unittest discover -s . -p test_lab.py -v
```

Redirect JSON output to a report file **outside the input world** if desired.
The sample output directory must not already exist or overlap the source save.
A source world needs `level.dat` and the exact required Overworld region records.
A verified subset is sufficient; absent dependencies cause rejection before clone creation.

The native dependency report is emitted by the pinned Forge 58.1.18 / MC 1.21.8 data run.
The preflight additionally requires every copied record to have at least CARVERS status.
It validates coordinates, compression, NBT and canonical Earth limits.
It copies compressed chunk records without rewriting their NBT or status.
The source is opened read-only; complete touched source files are SHA-256 checked before/after copying.
Copy count is capped at 2,304 records, compressed records at 64 MiB and decoded NBT at 32 MiB per record.
At most four targets are allowed. This is a small experiment, not a bulk converter.

Only chunk-region data and level metadata are cloned. Separate entity/POI stores, player data,
production functions and third-party mods are not reproduced. This limitation prohibits
claiming whole-mod-stack or entity persistence acceptance from this lab.

## Native experiment

The separate Forge lab project uses Java 21, ForgeGradle 7.0.3 and Gradle 9.3.1.
Its GitHub Actions workflow supplies Java 8 for Forge tooling and Java 21 for Minecraft.
It runs dedicated-server synthetic fixtures locally in the runner; no Earth data is uploaded.

The native experiment requires **both** the explicit `hj.lab=true` process flag and
a `LAB.json` marker under an `earth-completion-lab` directory.
Use only a separately confined runner that cannot access the original save.
The current Windows Core-only runner passed its boundary probe but failed Forge JAR
path resolution before world loading; do not bypass that boundary to run an Earth experiment.

Native safety controls:
- Required coordinates are fixed before starting.
- Chunk-generation steps outside the dataset or in another dimension throw.
- A step that would generate terrain through CARVERS throws.
- Spawn-region preparation and world simulation are disabled in the existing-only experiment.
- Source datapack functions are disabled through vanilla safe mode.
- No player, simulation or full Earth conversion is requested.
- No status field is directly edited or force-promoted.
- Unknown block IDs fail before decode.
- The native FULL conversion, heightmaps and lighting remain native operations.

Two explicit clone-only policies exist:
- `native`: observe unmodified native biome decoration and completion.
- `skip_decoration`: experimentally suppress the biome-decoration call while retaining
  actual native stage execution, heightmaps, border-tick marking, lighting and FULL conversion.

The second policy is **not approved for production**. It is not proof of preserved Earth
terrain, post-processing, fluid ticks, imported structures or third-party callbacks.

Snapshots separate:
1. DFU-upgraded persisted NBT (`dfu-before`).
2. Native-decoded/re-encoded baseline before completion (`normalized-before`).
3. Native chunk serialization after work (`native-after`).

The comparison decodes block palettes into individual block states and world positions,
and biome palettes into cells. Palette index/order changes are not terrain changes.
It separately reports all non-section metadata changes, block entities, structures,
pending ticks, lifecycle status, heightmaps and section lighting.
Examples are bounded; aggregate change counts are not truncated.
No comparison result is an approval to mutate a production world.
