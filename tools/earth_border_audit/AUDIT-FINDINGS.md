# Selected local Earth snapshot — read-only border findings

Audit tooling 1.0.0, Core reference 0.18.4. The user supplied the offline world directory. No world data was uploaded. This shared document contains aggregate metadata and a specific damaged coordinate, not block arrays, player information, private paths or the seed.

Snapshot fingerprint: `d020cfef5b8a2d09` (truncated hash of level.dat; not a permanent world UUID). The final audit covered chunk Z `[-384,384)` and both eight-chunk inward strips. The initial small sample covered route row `[-276,-275)` with its automatic dependency halo. The two runs agreed on the sampled legacy data. These are findings for this supplied snapshot, not a claim that every earlier gameplay session used identical files.

## Final full-scan results

| Measurement | Result |
|---|---:|
| Canonical region headers inventoried | 1,152 |
| Location slots inventoried | 1,179,648 |
| Border region files with payloads examined | 48 |
| Border chunk slots examined | 12,288 |
| Present chunk records | 12,166 |
| Known decoded statuses | 12,165 |
| Missing chunk slots in present region files | 122 |
| Saved status at least INITIALIZE_LIGHT | 3,491 |
| Below INITIALIZE_LIGHT | 8,674 |
| Compression failures | 1 |
| Missing border region files / inaccessible records found | 0 / 0 |

| Exact persisted status | Count |
|---|---:|
| liquid_carvers | 8,189 |
| minecraft:carvers | 431 |
| minecraft:biomes | 6 |
| minecraft:structure_starts | 48 |
| minecraft:initialize_light | 49 |
| minecraft:light | 2 |
| minecraft:full | 3,440 |

The 8,189 raw liquid_carvers records have DataVersion 2860. The 3,976 readable newer records have DataVersion 4440. The damaged record's version/status cannot be read. World-level DataVersion 4440 therefore does **not** mean all imported chunks were completed or upgraded.

The sample contained 144 readable liquid_carvers records, all below INITIALIZE_LIGHT. The native schema 3450 remap explains why an upgraded runtime diagnostic can say `minecraft:carvers` when this offline inventory says `liquid_carvers`; it does not imply the two tools disagree about completion. Completing CARVERS still needs FEATURES and later stages. The supplied world's safe generator metadata is normal `minecraft:noise`, `minecraft:overworld` settings and `minecraft:multi_noise`, with features enabled. Automatic completion cannot be assumed block-preserving.

## Paired saved-data assessment

The conservative Core 0.18.4 profile examined 768 route-centre chunk-Z rows:

- Both sides met all profile-specific saved requirements: **118**.
- Western side met them: **294**; western blocked: **474**.
- Eastern side met them: **118**; eastern blocked: **650**.
- At least one side blocked: **650**.

This is not a count of gameplay-accepted routes or a percentage of the world safe to traverse. The profile includes possible entity-centre offsets, FULL simulation halos and INITIALIZE_LIGHT loading dependencies; an exact runtime group may differ. Actual arrival additionally needs native upgrade/loading, entity storage, simulation, support/collision, vehicle identity and client/render readiness. A route's dependencies can fail FULL even where a record passes the global INITIALIZE_LIGHT reporting threshold.

## Independently confirmed damaged record

Chunk **`[761,-3]`**, region **`[23,-1]`**, zlib payload length **3,377 bytes**, failed the incremental reader. A separate single-shot `zlib.decompress` read from the location-table-selected record also failed with **invalid distance too far back**. NBT/status/version for that record are unknown. It was not deleted, regenerated, rewritten or repaired.

It lies in the audited eight-chunk strip; it need not belong to every exact physical-arrival footprint. Consult the per-route failures before attributing a specific physical crossing failure to it. A future wider visual view can need additional cells. Authoritative backup comparison/recovery requires a separate task.

## Resource and read-only evidence

Final scan: **115.047 seconds**, **77,266,169 source bytes read**, **469,244,758 bytes incrementally decompressed**, **2,254,992 bytes Python-traced peak allocations** (about 2.15 MiB), and a **144-result** rolling window. At most eight region handles/cache entries were retained. These measurements are for the audit process, not Minecraft or total OS RSS; independent follow-up reads are separate.

All source opens were `rb`. The final identity/size/mtime/header checks covered 1,153 observed source files and detected **zero changes**. This was default stat/header verification, **not a full before/after content hash of the real world** and not proof of a live snapshot. Controlled fixture tests additionally compared full input-file SHA-256 values and intercepted source open modes. Reading may affect filesystem access-time bookkeeping; the tool never writes source content or world metadata.

The final audit completed its requested coordinate coverage and returned **exit 1**, the documented outcome for a completed audit that found saved-data blockers. One record remains unreadable, so complete coordinate coverage does not imply all status metadata is known.

## Planner recommendation

Keep Core 0.18.4 and its accepted transfer repairs unchanged. Treat data preparation and seamless coordinate/render architecture as two independent workstreams. First investigate an explicitly bounded, clone-only preparation/recovery procedure; do not mass-promote statuses. For eventual continuous circumnavigation, prefer a separate X-only canonical-server / per-client coordinate-virtualization layer, retaining physical transfer as a mutually exclusive fallback. `SEAMLESS-ARCHITECTURE.md` gives the source evidence, alternatives, obstacles and approval gates. No seamless implementation or preparation is authorised or executed by these findings.
