# Core 0.23.1 — Experimental existing-only chunk completion

**World-data-modifying test feature. Use a disposable backup only.**
This is an implemented Core capability, not a replacement world generator or seamless movement.
No JVM launch arguments are required for gameplay activation.

## Install and enable

1. Stop Minecraft. Keep the original Earth save untouched and use a disposable copy.
2. Manually replace the old Core JAR with `human_journey_core-0.23.1.jar` on the test client/server.
   Keep Minecraft 1.21.8 / Forge 58.1.18 and the current mod dependencies.
3. Put `HumanJourneyCore-0.23.1-experimental-completion.zip` in the disposable world's
   `datapacks` folder. This separate example contains all three resources below.
   Existing HJ content need not be edited.
4. Start Minecraft and enter the test copy. Check `/datapack list enabled`.
5. Run `/hj wrap diagnostics`. Expect preview exclusivity, protection ready and
   `completion_enabled=true`, `hooks_ready=true`.
6. Keep client and server preview render/view distances in the existing supported 2–8 range.

The normal world-wrap manifest remains schema 2 / PHYSICAL; this does not enable seamless movement.
The preview resource selects exclusive visual-preview mode and holds the boundary.
The completion resource is an additional explicit opt-in:

`data/human_journey/core/wrap_completion.json`
```json
{
  "schema_version": 1,
  "enabled": true,
  "development_test_world": true,
  "world_data_modifying_acknowledged": true,
  "policy": "no_decoration_existing_only"
}
```

It also requires valid enabled `core/world_wrap.json` and `core/wrap_preview.json`.
Missing/disabled/malformed completion data fails closed. A production PHYSICAL manifest alone
cannot activate completion. There is no new TOML or Java launch flag.

## Approved cross-seam completion

Existing FULL chunks keep their normal preview path. Incomplete existing requests use the shared queue.
Automatic preview preparation uses the prioritized opposite-edge window described below, including current and projected Z.
Manual per-chunk seed commands are not required.

The pinned native FULL dependency radius is 11: 23×23 / 529 canonical records.
X dependencies wrap with period 1536: -769 becomes 767; 768 becomes -768. Z never wraps.
All 529 records must exist, decode and upgrade successfully, validate their palettes and have at least CARVERS status.
A halo crossing protected Z [-384,384) remains unsupported. Missing, corrupt and earlier-stage records reject before native work.

Only explicitly approved native generation-task caches map logical neighbour positions to actual canonical holders.
Neither ChunkAccess positions nor saved coordinates are rewritten. Native WorldGenRegion lookups retain logical
neighbour relationships while returning canonical data. Full-accessibility range lookups receive the same narrow mapping.
No global chunk-coordinate override is installed.

Seam jobs need two owned loading leases to establish both canonical holder grids; interior jobs use one.
Native accessibility promotion waits for the grids. The opposite anchor's independent FULL promotion is deferred,
so it cannot silently expand the approved generation closure. Owned leases are released afterward; independent
ordinary holders resume their genuine native accessibility path. Conflicting native work fails explicitly.
Native generation, lighting and FULL conversion remain real operations, never saved-status edits.

This is completion support, not toroidal lighting, collision or traversal. Native lighting remains canonical.
The visual preview remains boundary-held. Existing terrain can have genuine discontinuities.

## Admin test command — chunk coordinates

```
/hj wrap completion prepare <chunk_x> <chunk_z>
```

Permission level 2. It works only while the explicit completion + preview test opt-ins are active.
It reports a queued request and then success/rejection. This is real world-modifying native work.

Previously inspected Earth samples (revalidate against your current copy):
```
/hj wrap completion prepare -740 0
/hj wrap completion prepare 50 -250
/hj wrap completion prepare 100 -250
/hj wrap completion prepare 50 -200
```
These correspond to the lab's ocean, forest, biome-boundary and mixed-status samples.
No real Earth completion or gameplay acceptance is claimed.
Do not teleport into incomplete chunks first: ordinary player loading could complete them
with ordinary generation before this isolated policy has a chance to run.

Seam targets can now be tested directly:
```
/hj wrap completion prepare -768 0
/hj wrap completion status -768 0
/hj wrap completion prepare 767 0
/hj wrap completion status 767 0
```
These are chunk coordinates. Success requires every canonical dependency in your current copy to pass proof.
Do not visit the target first, because ordinary loading has a different decoration policy.

## Mechanics and isolation

- One global active operation, at most eight queued canonical targets; duplicate target requests share work.
- The proof accounts for every record; cache misses use native upgraded storage one record at a time, retaining no chunk NBT.
- Maximum 529 records, 48 MiB accumulated NBT size and a 352 MiB conservative native-memory
  estimate per proof. These are input/footprint budgets, not a JVM heap partition.
- At most two owned loading-only tickets for a seam target, one for an interior target; the private native scheduler may also create its normal
  short-lived UNKNOWN ticket. No simulation ticket or player teleport is requested.
- Completed work retains its ticket for two further ticks so the preview pool can acquire
  its own lease without an unload gap. The public native chunk-future API performs a managed wait on the server thread.
  This feature uses an invoker of the underlying native scheduling method instead.
  Completion is polled across ticks; it never joins an unfinished native future.
- No saved status is directly edited. Native FEATURES heightmaps/border ticks,
  lighting, SPAWN and FULL conversion still execute.
- Biome decoration/structure/placed-feature application is suppressed only in the
  approved operation's FEATURES execution scope.
- Earlier generation stages through CARVERS are refused inside the approved footprint.
  Missing/corrupt/unsupported records are rejected before native tickets.
- Scoped X dependency translation is implemented; no outside-Earth generation or terrain repair is allowed.
- No fake FULL record, empty terrain substitute or ordinary decoration fallback exists.
- Preview keeps its already-ready aliases; other requests do not reset healthy views.


## Real-Earth test routes and corrective limits (0.22.1)

Read-only checks of the stopped supplied backup found both X-edge targets at chunk Z=16 have
complete readable 529-record halos, all originally DataVersion 2860 / liquid_carvers.
Native Minecraft 1.21.8 data upgrading, without loading a world or completing terrain, measured:

| Target chunk | Decoded native input bytes | Estimated native bytes |
|---|---:|---:|
| [-768,16] | 34,497,338 | 293,997,800 |
| [767,16] | 34,515,561 | 294,070,692 |
| [-768,-210], reported budget-failing route | 48,882,696 | 351,957,024 |

The first two already fit 0.22.0 limits. The third requires the 0.22.1 bounded caps:
48 MiB decoded input and 352 MiB estimated memory. One active job, eight queued jobs,
529 proof records, no-decoration policy and owned ticket bounds remain unchanged.
These numbers are accounting estimates, not actual completion peak RAM.

Before native tickets, Core now requires at least 2 GiB maximum Java heap and unused heap
of at least twice the job estimate plus 128 MiB. It rejects with COMPLETION_HEAP_LIMIT
or COMPLETION_HEAP_HEADROOM when those conditions fail. It does not force garbage collection.
A successful offline proof does not guarantee this runtime headroom or gameplay success.

The focused route scan checked 553 unique records in three region files; an additional
reported budget-failing footprint checked 530 records including the disputed record.
Full before/after source-file hashes matched. No world content was uploaded or changed.
Runtime resources were measured separately; no Java heap size was inferred from free system RAM.

[761,-3] remains an allocated but corrupt zlib record in the stopped backup. An independent
decompressor fails with invalid distance too far back. The gameplay log reports a truncated stream;
Minecraft's RegionFile reader can return null for that failure. Previously Core treated every
native empty result as DISK_MISSING. The failure-only read-only header check now distinguishes:
- absent region/slot: DISK_MISSING;
- invalid allocation/length/header: DISK_CORRUPT_RECORD;
- inaccessible storage: DISK_INACCESSIBLE / DISK_READ_FAILURE;
- allocated record with no native NBT: DISK_UNREADABLE_RECORD (consult storage log/offline audit);
- missing external payload: DISK_MISSING_EXTERNAL.
It never accepts a record because its allocation exists. Native exceptions still reject as READ_FAILED.
The Z=0 seam route containing this damaged dependency remains blocked. Recovery needs a separately
approved backup comparison/restoration task; no regeneration or substitute is provided.

Manual test on a disposable backup, without visiting the destinations first:
```
/hj wrap completion prepare -768 16
/hj wrap completion status -768 16
/hj wrap completion prepare 767 16
/hj wrap completion status 767 16
```
Expect proof 529/529, then native completion if all runtime requirements hold.
For automatic testing approach X approximately 12270 or -12270 at block Z=264 (chunk Z=16),
staying inside Earth and watching completion/preview status. X/Z here are block coordinates.
Restart and verify saved FULL terrain is reused. Treat this as a data-verified test route,
not a claim of real-Earth completion or client visual acceptance. The budget-heavier [-768,-210]
route is optional afterward; its runtime headroom check may still reject safely.

## Mutation ownership and safety (0.22.2)

The old LevelChunk observer treated every write anywhere in the active job's 529-record footprint
as a completion write, including ordinary player-side ticking and post-processing. It also compared
the method's requested state at RETURN instead of observing the actual section write. Caller positions
could be presentation coordinates or mutable objects. Those messages did not identify the owning chunk.

The observer now records actual section storage mutations immediately. Diagnostics retain requested
coordinates and the canonical storage coordinate derived from the owning chunk and local indices.
Normal updates remain visible as concurrent_runtime_changes, with postprocess_changes separately
identified from the native LevelChunk.postProcessGeneration / UpgradeData stack. They do not by
themselves fail an unrelated preparation. Normal fluid and plant simulation is not disabled.
Loading-only completion does not request simulation/post-processing.

Native operation ownership is carried into the asynchronous FULL conversion/load callback.
A changing setBlockState inside approved native work is refused at method entry, before section
storage, heightmaps or block callbacks can change. It increments native_writes_blocked and fails
the job with NATIVE_WRITE_REFUSED. Actual unexpected native changes remain counted and unsafe.
After either safety fault, completion latches OFF for the server session, queued jobs fail, and the
failed target cannot pass a fresh preview proof merely because native lifecycle metadata reached FULL.
Datapack reload/removal does not clear this latch. Existing healthy preview snapshots remain independent.

Use /hj wrap completion status [chunk_x chunk_z] for attempt-specific provenance and
/hj wrap diagnostics for the safety latch and aggregate counters. COMPLETION_QUEUE_BUDGET
is still the ordinary eight-job capacity rejection, not evidence of terrain damage.
No broad scheduling change is included.

Native completion is not a storage transaction. Failed attempts can retain native lighting/lifecycle
metadata, and ordinary concurrent gameplay changes can be saved. Core 0.22.1 observed block changes
after writing and could therefore report failure after a real modification. There is no automatic
rollback or repair. Restore an untouched disposable backup for clean comparisons. If an unexpected
native write escapes the guard, stop testing and restore that backup before explicitly restarting.
The guard does not claim to intercept arbitrary mods that mutate section palettes directly.

Focused synthetic Forge tests include water/kelp and saved post-processing lists, a native ticking
kelp transition during another preparation, immutable alias-coordinate reporting, and deliberately
changing FULL load callbacks at both X edges. Successful and failed footprints are saved/reloaded
and compared. These are automated fixtures, not visual/gameplay acceptance of the user's Earth.

## Progressive preparation (0.23.0)

No new datapack resource or JVM argument is needed. The same three explicit test-world resources
remain required. Existing PHYSICAL-only production activation cannot start preparation.

Preparation can begin max(12, 2 × view distance + 8) chunks from the X seam: 256 blocks at view 4,
384 blocks at view 8. Movement predicts at most 64 blocks along Z, with no latitude wrapping.
Ahead rows nearest the seam receive priority, then visible rows, then the rest of the projected window.
Turning back removes obsolete speculative work. Player service alternates fairly within the existing
two-player preview limit; shared canonical keys use one preparation/lease.

Each player contributes at most 256 lightweight requested keys. The shared preview pool remains at
256 entries, eight pending proofs, 64 MiB serialized server data and the existing packet limits.
Needed keys beyond those caps stay deferred and are reconsidered when room becomes available.
Two simultaneous maximum-view footprints can exceed the shared pool: lower priority work remains
resource-deferred. Use view 4 for the first multi-player test. No native concurrency was increased:
one active completion and eight admitted native jobs remain the hard limits.

Queue capacity, disk-proof pressure, dependency-busy, heap-headroom and serialized-cache capacity failures are temporary.
They retry after 20..160 ticks of bounded backoff; heap-pressure delays also pause new submissions globally for 100 ticks while ready snapshots continue refreshing. Missing, corrupt, invalid, unsupported and unsafe
data remains blocked. Native timeout/unsafe latches retain their 0.22.2 behaviour; retries never bypass them.
A prefetch-only success does not keep a native lease or serialized snapshot indefinitely. When it
becomes visible it receives a fresh FULL proof, then uses normal preview delivery. Ready visible
aliases and their refresh/ACK behaviour remain unchanged.

The proof cache holds at most 2048 validated accounting summaries, never NBT, for ten seconds.
Every hit rechecks source file revision. A native ChunkStorage.write hook invalidates the relevant
summary before submission, after submission and on write completion, and an epoch prevents in-flight validation from repopulating
stale evidence. Datapack reloads clear cached evidence and blocked memos after active work settles. Unknown/inaccessible file revisions are not cached. All 529 records still contribute
their complete bytes/estimate to every job, including cache hits; memory/input caps are unchanged.
Permanent failure memos are bounded to 256 targets and rechecked on changed source evidence.
Allocated corrupt-record fingerprints are hashed read-only in background with at most two workers;
unchanged broken payloads are not resubmitted merely because another record in the region was saved.

Use /hj wrap completion status for active target/queue plus deferred, blocked, temporary and prefetched counts.
Use /hj wrap preview status for ready/rejected/preparing, cache/meshes and those scheduling counts.
Full diagnostics add proof cache hits/misses and retained blocked memos. Counts are current work,
not claims of client rendering acceptance. No per-chunk chat spam was added.

Manual test, on a disposable backup:
1. Install Core 0.23.1 with the existing experimental datapack. Start with both view distances at 4.
2. Approach the east seam near block Z=264 from 200–250 blocks inland. Look for queued/deferred work
   before aliases become visible; keep moving slowly. No per-chunk prepare commands are required.
3. Travel along Z, reverse direction, retreat and re-approach. Completed eligible terrain should
   accumulate while still-needed temporary delays are reconsidered; ready aliases should remain stable.
4. Repeat on the western side and, if available, with a second player on another route.
5. Missing/corrupt data should remain explicitly blocked. Native write faults must still latch completion OFF.
6. Disconnect/retreat and inspect full diagnostics for released leases and cancelled obsolete work.
No real-Earth completion, live installation or client gameplay acceptance was performed by this release.

## Reload, timeout and shutdown

Reload/removal stops accepting new work; pending mode/protection changes wait for an active
operation to settle. Queued work is cancelled. Cancelling a requesting client does not roll
back native work already underway.

Proof timeout is 30 seconds. At 60 seconds, unsettled native work is reported as stalled,
listeners receive a failure and further jobs stop. Its owned ticket/guard are retained until
the native operation settles; this is safer than pretending native work was rolled back.
A stalled operation can require stopping the test world/Minecraft.

On server shutdown tickets are released. Any still-retiring native scope remains guarded;
new sessions do not activate completion while a retiring scope remains unresolved.
This feature is experimental; restoring the disposable backup is the recovery procedure.

## Diagnostics and limitations

`/hj wrap diagnostics` includes activation, queued/active target, ticket count, proof sizes,
suppressed decoration calls, unexpected worldgen block-write observations, successes,
rejections and the last reason. Routine per-tick logging is not used.

Native FULL conversion can still invoke Forge callbacks, block-entity/tick registration
and later post-processing. Suppressing decoration is not a universal block-preservation
guarantee for arbitrary mod stacks. Unexpected worldgen writes and observed actual block-state changes during the operation are diagnosed and the
operation is not reported successful. Concurrent player writes in the approved area can also trigger that conservative rejection.
Later simulation is outside the completion audit window.

## Focused validation and manual acceptance

Automated validation uses a generated, disposable Forge fixture, not the user's Earth save.
Two native CARVERS targets at X=-768 and X=767 exercise preview-triggered preparation, lifecycle stages,
opposite-side WorldGenRegion identity checks, FULL/light readiness, native chunk/light packet encoding,
missing/corrupt rejection and owned-ticket cleanup. An offline semantic comparison checks all 1058
canonical success-footprint records, block states, biomes, saved positions and absence of external records.
These tests do not establish client rendering or real-Earth gameplay acceptance.

Manual:
1. Install on a disposable Earth backup with the three existing experimental resources. Check protection,
   completion hooks and exclusive preview using the focused status commands.
2. Approach each seam at a Z away from the protected north/south edge. Watch queued/preparing counts and
   target-specific completion status. Ready aliases should remain visible while other requests prepare.
3. Try the two seam commands above. Missing/corrupt/below-CARVERS dependencies must reject with coordinates.
4. Inspect completed terrain against an untouched backup, including vegetation, biomes and later fluid behaviour.
5. Retreat/re-approach and restart; confirm saved FULL terrain is reused. Recheck ordinary FULL preview.
6. Remove/disable completion and reload after work settles; no new completion should start.
7. Keep production completion disabled until separate manual acceptance.

## 0.21.3 palette correction

Retained Earth chunk [-740,0], DataVersion 2860, has a single water[level=0] palette entry with 256 zero longs at section Y=2. Native DFU to Minecraft 1.21.8 / DataVersion 4440 keeps that redundant representation and upgrades liquid_carvers to minecraft:carvers. Minecraft's singleton decoder uses zero-bit storage. The validator now accepts omitted/empty storage or the recognized full-length all-zero legacy minimum-width array (256 longs for blocks, one for biomes); nonzero, truncated, oversized and wrong-type data still rejects. Multi-value validation is unchanged.

Manual retest: `/hj wrap completion prepare -740 0` in the disposable test copy with the existing three opt-ins. This resolves the reported palette failure only. Other records in the 529-chunk proof may still reject; cross-seam dependencies are supported only through the scoped 0.22.0 path described above. No automatic terrain repair, status promotion or production activation was added.

## Focused status commands (0.21.3)

- `/hj wrap completion status`: activation/hooks, active target/queue, counters, last attempted target/failure, current-or-last estimate with the 288 MiB cap, stages and observed block changes. Values reset on world shutdown; a new attempt clears its previous failure. The estimate is not actual peak RAM.
- `/hj wrap preview status`: current invoking player's view; console aggregates sessions. Includes mode, ready/rejected/preparing, last failure, client-reported cache/meshes. Cache/meshes are `unknown` until a client report arrives; counts are observations, not proof of visual correctness.
- Both require permission level 2. Existing full `/hj wrap diagnostics` remains available. No datapack schema change.

## 0.22.0 budget attribution

The old generic estimate error also covered the separate cumulative decoded-NBT `sizeInBytes()` input guard. Actual logs show the manual [-740,0] request itself rejected below the 288 MiB estimate cap; this was not merely a different automatic request. A retained sample's native DFU/NBT accounting reproduced the old 32 MiB input rejection at record 523/529: input=33,558,870 and estimate=288,474,456 bytes. The full retained footprint totals input=33,952,774 and estimate=291,819,544 bytes. This justifies a bounded input-only adjustment to 36 MiB. The estimate cap stays 301,989,888 bytes (288 MiB). Neither counter measures actual peak RAM. This was read-only metadata accounting, not chunk completion; the currently played copy may differ.

`COMPLETION_INPUT_BUDGET`, `COMPLETION_MEMORY_ESTIMATE_BUDGET` and invalid-accounting failures are now distinct. Every job has a session-scoped attempt ID and captured limits. Status shows one coherent attempt, not a previous failure mixed with an active job's counters. Up to 32 immutable attempt snapshots are retained in memory; logs preserve completed attempts. No progress or world SavedData is added.

Use `/hj wrap completion status -740 0` to inspect the latest active, queued or retained attempt for that target even while automatic seam work runs. It includes input and estimate bytes/limits, checked/total records, proof-passed flag, phase, native stages and observed changes. A rejected partial proof is not a full-footprint estimate. Missing history is reported explicitly. Existing no-argument status, preview status and full diagnostics remain available.
