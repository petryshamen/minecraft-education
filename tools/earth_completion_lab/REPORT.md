# Safe on-demand completion investigation — 2026-12-09

## Decision

**Do not enable incomplete-chunk completion in production.**
Ordinary native completion is not a block-preserving operation.
A constrained no-decoration policy is promising in a synthetic fixture, but has not been
validated on the imported Earth dataset. Core remains 0.20.3 unchanged.

Tooling: **HJ Earth Chunk Completion Lab 1.0.0**.
Baseline repository: `25a3da0a4e1b4abf52828adadff68b9205cea80a`.
Pinned native environment: Minecraft 1.21.8, Forge 58.1.18.

## Confirmed native behaviour

Inspection of the exact installed Minecraft/Forge bytecode established:
- `ChunkStatusTasks.generateFeatures` primes heightmaps, invokes
  `ChunkGenerator.applyBiomeDecoration`, and invokes Blender border-tick marking.
- Biome decoration includes structure placement and placed features.
  `generate-structures=false` only guards structure placement; it does not disable the
  independent biome-feature loop.
- FEATURES permits writes in neighbouring chunks (write radius 1).
- `initializeLight` and `light` use the real threaded light engine.
- FULL converts the ProtoChunk to LevelChunk, registers block entities/ticks and calls
  Forge's chunk-load event. Those are observable lifecycle operations, not status edits.
- Preview's loading-only proof and the generation pipeline have different dependencies.
  A readable CARVERS record is present terrain, but fails a requirement for INITIALIZE_LIGHT.
  A normal player approach may invoke generation steps that preview deliberately refuses.

The exact GENERATION_PYRAMID was executed in the pinned Forge runtime.
FULL's accumulated radius is 11 chunks: SPAWN at radius 0, INITIALIZE_LIGHT at 1,
CARVERS at 2, BIOMES at 3, and STRUCTURE_STARTS at 4–11.
See the packaged `NATIVE-DEPENDENCIES.json` and [PREPARATION-DESIGN.md](PREPARATION-DESIGN.md).

## Executed native experiment — synthetic terrain, not Earth

A dedicated Forge server generated a flat forest fixture **to CARVERS using the actual
native pipeline**. It was never made partial by downgrading a FULL status.
A second disposable exact-record clone supplied each completion cohort.
World simulation and spawn preparation were suppressed during completion;
heightmaps, lighting and FULL conversion ran natively.

First successful evidence run:
[GitHub Actions 48454937209](https://github.com/petryshamen/minecraft-education/actions/runs/48454937209).

| Measurement | Ordinary native policy | Skip-decoration experimental policy |
| --- | ---: | ---: |
| Compared neighbour records | 529 | 529 |
| FEATURES / INITIALIZE_LIGHT executions | 9 / 9 | 9 / 9 |
| Target reached FULL natively | yes | yes |
| Biome-decoration calls suppressed | 0 | 9 |
| Changed block positions | 7,170 | 0 |
| Chunks with block changes | 22 | 0 |
| Changed biome cells | 0 | 0 |
| Missing comparison baselines | 0 | 0 |
| Native completion interval | 1,314 ms | 1,120 ms |

These are single-fixture measurements, not production performance guarantees.
Native feature order can affect the exact placement total; the regression requirement
is real block changes for ordinary completion and none for this controlled
no-decoration fixture, rather than a permanent 7,170-block constant.

Observed ordinary changes included oak/birch leaves and logs, leaf litter, ores,
tuff, cave air and lava. Examples: 2,771 air→oak-leaf positions,
847 stone→tuff positions, 232 stone→diamond-ore positions and
80 grass-block→lava positions. This demonstrates meaningful terrain mutation even
with structure generation disabled.

Ordinary completion also changed heightmaps, post-processing, block-tick metadata,
lighting and statuses. The no-decoration fixture changed status and lighting,
plus ProtoChunk `entities: []` disappearing from the FULL chunk serializer.
That serialization difference is **not** evidence of preserved separate entity storage.
Block-entity and structure tags did not change in this fixture; it is not a test of
populated imported structures or modded block entities.

The full compact semantic reports are packaged. They compare decoded block state
and position, not compressed bytes or palette order. DFU-upgraded NBT and a native
decode/re-encode baseline are captured separately.

## Real Earth sample — read-only preparation completed, native run blocked

The user's confirmed offline Earth source was read only.
Four target samples were selected from actual persisted data:
- ocean: chunk `[-740,0]`, legacy `liquid_carvers`, DataVersion 2860;
- forest land: `[50,-250]`, CARVERS, DataVersion 4440;
- forest/ocean biome boundary: `[100,-250]`, CARVERS, DataVersion 4440;
- mixed lifecycle: `[50,-200]`, INITIALIZE_LIGHT, DataVersion 4440.

All full native dependency halos were copied: **2,116 records**, **16,656,767 bytes**
per clone. Counts: 923 legacy liquid_carvers, 745 current CARVERS,
72 INITIALIZE_LIGHT, 376 FULL. Compressed chunk payloads were copied unchanged.
Thirteen touched original files were SHA-256 verified unchanged.
No full Earth audit was repeated.

Measured clone preparation: **4.688 s**, process peak working set **48,144,384 bytes**
(about 45.9 MiB). Native Earth generation time and memory were **not measured**.

The source's actual generator is vanilla noise / overworld with multi-noise biome source
and `generate_features=true`. Legacy `liquid_carvers` maps to CARVERS through Minecraft's
data upgrade; it does not mean the existing block arrays are absent.

The Core-only native execution probe succeeded. Forge bootstrap then failed resolving
a Core-local Forge JAR through `jdk.zipfs / WindowsPath.toRealPath` with
`AccessDeniedException`. This occurred **before world loading or completion**.
A confined Win32 diagnostic reproduced the specific restriction: exact-path
\`FindFirstFileW\` lookups through the Core root and its ancestors returned error 5
(access denied), while the library file and descendants below Core returned success.
Java's real-path resolution enumerates those ancestors. The folder-write boundary
was not expanded and no unrestricted fallback was used.
A complete official Oracle Java 21.0.11 archive was checksum-verified; the failure is
not explained by a missing JDK or missing ZIP filesystem module in that runtime.
The earlier launcher-provided JRE lacked ZIPFS and was not used for a completion run.

Consequently:
- **No Earth before/after completion result exists.**
- **No Earth terrain change count of zero is claimed.**
- The real samples remain available locally for a safely confined rerun.
- No original world, installed mod, client configuration or production server changed.
- No Earth chunk records, block arrays or world metadata were uploaded to GitHub.

See [reports/EARTH-SAMPLE.json](reports/EARTH-SAMPLE.json) for the shareable evidence.

## Safety limitations and recommendation

The lab rejects missing/corrupt dependencies, unknown block IDs, earlier terrain-generation
steps and coordinates outside its exact existing-record inventory.
The preflight refuses closure outside canonical Earth; at the literal seam that is a real
architectural obstacle. Do not disable Earth Protection to get through it.

The no-decoration policy is a clone-only method-level interception, not a fake status
promotion. Native stages and lighting still run. It changes generation semantics,
so it requires explicit approval and evidence before any writable pilot.
No live rollback mechanism, new preview scheduler or automatic completion is delivered.

The experiment does not simulate player arrival, later block/fluid ticks, leaf/shape
post-processing, entity/POI persistence or the complete HJ mod stack.
Those are required before calling a preparation method safe for gameplay.

Next: repair the restricted local Forge bootstrap, execute both retained Earth cohorts,
review all neighbour deltas, and assess seam dependencies and later post-processing.
Then obtain explicit approval for a narrow on-demand integration. Until then, keep
incomplete destinations rejected and preserve the current stable FULL-only preview.

## Validation and compatibility

**20 focused Python tests passed locally** inside the verified Core-only boundary
(final run: 0.290 s). The dedicated Forge synthetic cohorts also completed successfully.
Focused Python tests cover exact-record copying, source immutability/change detection,
missing/corrupt records, coordinate validation, legacy statuses, bounded decompression,
palette semantics, independent packed-value decoding, block/biome/metadata/light deltas
and saved-region inventory. The workflow also executes native dependency extraction and
both dedicated-server synthetic completion cohorts.

No Core source, progression data, production geography, wrapping activation, preview
rendering, world map, NPC/economy or survival system was modified.
Existing Core regressions were not rerun because this separate tooling does not build Core.
No Minecraft client gameplay or visual acceptance testing was performed.
