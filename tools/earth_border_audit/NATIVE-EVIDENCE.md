# Native lifecycle evidence and runtime comparison boundary

Baseline Core source: `7a6e7140b66db03d574687eda257faa678e4c2f8`; archived repository baseline `e59e56d3d8ce1b32d0811a81f803316bb8c71475`. No native Java class or Minecraft source is redistributed here. The installed Core 0.18.4 JAR was read-only hash-checked against its archive (`1ece9cc7996c00728c5df35e40836c7e9d4c7cd1f5f6d8c5facfd9324b4e8b63`).

Read-only bytecode inspection used the Minecraft/Forge 1.21.8-58.1.18 client library SHA-256 `b24b4bf17178f1b36b272d550cb1fb65e887f760fa74e72aa59d45eda9261db7`. This is static inspection, not Minecraft execution.

| Evidence | Observed mechanism |
|---|---|
| `DataFixers.addFixers`, schema 3450 | `RemapChunkStatusFix` maps minecraft:liquid_carvers → minecraft:carvers; minecraft:heightmaps → minecraft:spawn. This tool implements only its explicitly documented liquid-carvers interpretation, not the DataFixer pipeline. |
| `ChunkStatusTasks.generateFeatures` | Primes heightmaps, calls `ChunkGenerator.applyBiomeDecoration`, then blending border ticks. Completion is not merely filling a status field. |
| `ChunkStatusTasks.initializeLight` | Initialises chunk light sources and threaded light-engine setup. |
| `ChunkStatusTasks.light` | Runs threaded light computation. |
| `ChunkStatusTasks.generateStructureStarts` | Uses configured world options/generator and structure manager. Earlier incomplete dependencies can require terrain work. |
| Forge `ChunkStatusTasks` patch | FULL conversion registers block entities/ticks and invokes the Forge chunk-load hook. |
| Core `ExistingDestination.requirements` | FULL simulation halo radius 2 plus native loading dependency radius 1. The offline planner adds an explicit possible entity-centre span; its union is conservative. |
| Core `EarthProtection.validate` | Requires expected coordinates and sections list, recognises the native registered status, and compares it with the requested minimum. It operates on native read/upgraded data, unlike this raw-file auditor. |

The established native 0.18.4 regression set includes:

| Input after native upgrade | Required | Native expected | Offline equivalent |
|---|---|---|---|
| minecraft:full | full | OK | sufficient saved status, runtime unknown |
| minecraft:carvers | initialize_light | INCOMPLETE | INCOMPLETE |
| minecraft:initialize_light | full | INCOMPLETE | INCOMPLETE |
| minecraft:light | initialize_light | OK | sufficient saved status, runtime unknown |
| unknown status | empty | UNKNOWN_STATUS | UNKNOWN_STATUS |
| wrong chunk coordinates | any | WRONG_COORDINATES | COORDINATE_MISMATCH |
| absent sections list | any | INVALID_SECTIONS | INVALID_METADATA |

The Python tests exercise these status relationships and independent NBT decoders. The prior validated Core build ran its native status/transfer checks; this tooling task does not rerun a Minecraft world or claim simultaneous offline/live equivalence. Raw legacy `liquid_carvers` can differ from the upgraded status shown by `/hj wrap diagnostics`. No offline row is a substitute for `ExistingDestination.ready`, collision/water checks, registered entity groups, native ACKs or client observations.

Reference projects are pinned separately in `REFERENCE-SOURCES.json`. Those metadata hashes/links identify the inspected external files; no reference-mod implementation was incorporated into the auditor.
