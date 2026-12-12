# Core 0.21.4 — Experimental existing-only chunk completion

**World-data-modifying test feature. Use a disposable backup only.**
This is an implemented Core capability, not a replacement world generator or seamless movement.
No JVM launch arguments are required for gameplay activation.

## Install and enable

1. Stop Minecraft. Keep the original Earth save untouched and use a disposable copy.
2. Manually replace the old Core JAR with `human_journey_core-0.21.4.jar` on the test client/server.
   Keep Minecraft 1.21.8 / Forge 58.1.18 and the current mod dependencies.
3. Put `HumanJourneyCore-0.21.4-experimental-completion.zip` in the disposable world's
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

## What works and what remains blocked

- Existing FULL preview chunks retain their original path.
- An incomplete preview request can submit preparation through the shared queue.
- Approaching the east seam also submits the nearest supported western interior seed
  (chunk X=-757); the west seam submits eastern X=756, preserving Z. This is separate
  preparatory work, never a replacement alias for a blocked edge chunk. Seeds are shared,
  have a 60-second retry cooldown and a bounded 128-entry history; queue limits still apply.
- Interior targets with a complete readable in-bounds native dependency halo can reach FULL.
- Once complete, the normal preview backend accepts their native resident state and packets.
- **Cross-boundary generation dependencies are not translated.**
  A closure touching outside X [-768,768) or Z [-384,384) fails with
  `SEAM_DEPENDENCY_UNSUPPORTED`. No padding chunks are substituted.

The full native halo has radius 11 (23×23 / 529 chunks).
An interior target therefore requires chunk X in **[-757,756]** and Z in **[-373,372]**.
Preflight additionally requires all 529 records to exist, be readable and have at least
CARVERS status after Minecraft's native data upgrade.
This conservative proof deliberately includes the complete unmodified native closure.

**Practical preview limit:** the current 2–8 view-distance preview shows no more than
nine columns from the opposite edge. Those columns do not have an in-bounds radius-11
halo. Consequently their incomplete records remain blocked in this release.
Do not interpret this JAR as a fix for all missing CARVERS terrain at the seam.
Interior preparation runs automatically on approach and can also be exercised through
 the command below. It does not make the blocked edge columns render. Translating seam
dependencies remains the next required implementation.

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

For an intentional safe rejection:
```
/hj wrap completion prepare 767 0
```
Expect an unsupported seam-dependency message and no ticket/native work.

## Mechanics and isolation

- One global active operation, at most eight queued canonical targets; duplicate target requests share work.
- The proof reads one record at a time using native upgraded storage, retaining no chunk NBT.
- Maximum 529 records, 36 MiB accumulated NBT size and a 288 MiB conservative native-memory
  estimate per proof. These are input/footprint budgets, not a JVM heap partition.
- One owned loading-only ticket; the private native scheduler may also create its normal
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
- No coordinate translation, outside-Earth generation or terrain repair is implemented.
- No fake FULL record, empty terrain substitute or ordinary decoration fallback exists.
- Preview keeps its already-ready aliases; other requests do not reset healthy views.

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

Automated dedicated Forge tests use a newly generated disposable synthetic fixture.
They test native CARVERS → FULL, decoration suppression, 25 neighbour block fingerprints,
missing/corrupt rejection, unsupported seam rejection, preview proof/packet handoff and ticket cleanup.
These are not tests on the user's Earth copy and not visual gameplay acceptance.

Manual:
1. In the disposable Earth copy, verify all three datapack resources and protection/exclusivity.
   Approach either seam and watch diagnostics for the opposite interior seed (-757 or 756)
   at the same chunk Z. Expect visible edge CARVERS requests to remain explicitly rejected.
2. Request one inspected interior sample without visiting it first; watch diagnostics until success.
3. Inspect its terrain afterward; compare to a separate untouched backup and note any block,
   vegetation, biome, structure, block-entity or later-fluid changes.
4. Repeat at a second sample / Z coordinate, restart, then inspect saved FULL availability.
5. Test the explicit edge rejection; verify no missing terrain is generated.
6. Recheck existing FULL seam views for retained aliases and ordinary block interactions.
7. Disable/remove the completion resource and reload after jobs settle; ensure new requests reject.
8. Keep production completion disabled until manual acceptance and a separate rollout decision.

## 0.21.3 palette correction

Retained Earth chunk [-740,0], DataVersion 2860, has a single water[level=0] palette entry with 256 zero longs at section Y=2. Native DFU to Minecraft 1.21.8 / DataVersion 4440 keeps that redundant representation and upgrades liquid_carvers to minecraft:carvers. Minecraft's singleton decoder uses zero-bit storage. The validator now accepts omitted/empty storage or the recognized full-length all-zero legacy minimum-width array (256 longs for blocks, one for biomes); nonzero, truncated, oversized and wrong-type data still rejects. Multi-value validation is unchanged.

Manual retest: `/hj wrap completion prepare -740 0` in the disposable test copy with the existing three opt-ins. This resolves the reported palette failure only. Other records in the 529-chunk proof may still reject; cross-seam dependencies remain unsupported. No automatic terrain repair, status promotion or production activation was added.

## Focused status commands (0.21.3)

- `/hj wrap completion status`: activation/hooks, active target/queue, counters, last attempted target/failure, current-or-last estimate with the 288 MiB cap, stages and observed block changes. Values reset on world shutdown; a new attempt clears its previous failure. The estimate is not actual peak RAM.
- `/hj wrap preview status`: current invoking player's view; console aggregates sessions. Includes mode, ready/rejected/preparing, last failure, client-reported cache/meshes. Cache/meshes are `unknown` until a client report arrives; counts are observations, not proof of visual correctness.
- Both require permission level 2. Existing full `/hj wrap diagnostics` remains available. No datapack schema change.

## 0.21.4 budget attribution

The old generic estimate error also covered the separate cumulative decoded-NBT `sizeInBytes()` input guard. Actual logs show the manual [-740,0] request itself rejected below the 288 MiB estimate cap; this was not merely a different automatic request. A retained sample's native DFU/NBT accounting reproduced the old 32 MiB input rejection at record 523/529: input=33,558,870 and estimate=288,474,456 bytes. The full retained footprint totals input=33,952,774 and estimate=291,819,544 bytes. This justifies a bounded input-only adjustment to 36 MiB. The estimate cap stays 301,989,888 bytes (288 MiB). Neither counter measures actual peak RAM. This was read-only metadata accounting, not chunk completion; the currently played copy may differ.

`COMPLETION_INPUT_BUDGET`, `COMPLETION_MEMORY_ESTIMATE_BUDGET` and invalid-accounting failures are now distinct. Every job has a session-scoped attempt ID and captured limits. Status shows one coherent attempt, not a previous failure mixed with an active job's counters. Up to 32 immutable attempt snapshots are retained in memory; logs preserve completed attempts. No progress or world SavedData is added.

Use `/hj wrap completion status -740 0` to inspect the latest active, queued or retained attempt for that target even while automatic seam work runs. It includes input and estimate bytes/limits, checked/total records, proof-passed flag, phase, native stages and observed changes. A rejected partial proof is not a full-footprint estimate. Missing history is reported explicitly. Existing no-argument status, preview status and full diagnostics remain available.
