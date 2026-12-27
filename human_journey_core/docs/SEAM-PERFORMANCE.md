# Seam Preview 0.24.0 — performance and fixed-camera validation

Experimental preview only; install matching 0.24.0 on server and client (preview protocol 3).
Keep the existing schema-2 world_wrap.json, schema-1 wrap_preview.json, and explicit development-only completion opt-in. No datapack migration and no JVM flag. Use a disposable Earth copy; native completion remains world-data-modifying. No automatic installation.

## Changes

* Incremental section-nonempty notifications and event-driven frustum refresh after alias installs/mesh installation. These use the pinned 1.21.8 SectionOcclusionGraph path. No allChanged(), global mesh rebuild, or camera movement workaround.
* First snapshots precede refreshes, with round-robin ownership, at most four snapshots or 2 ms of completed work per tick (one indivisible snapshot may exceed 2 ms). Old refresh snapshots remain usable.
* A valid chunk ACK can immediately pump the next snapshot. Limits are unchanged: four 24,000-byte slices/player/tick, eight globally, one acknowledged in-flight chunk/player. Epoch validation and bounded retry remain intact. This removes the mandatory next-tick idle gap without a wider pipeline.
* Adaptive prefetch uses observed native and proof latency, movement direction/speed, and view distance. Prediction horizon 80–240 ticks, Z lookahead at most 192 blocks, approach band at most 48 chunks. Visible columns are retained before speculative columns under the per-player 256-descriptor cap.
* Shared pool: 384 descriptors/loading leases instead of 256. Two disjoint distance-8 footprints require 342. Per-client encoded cache stays 32 MiB, shared encoded cache 64 MiB. These are encoded-byte limits, not total heap guarantees.
* Native completion remains one active operation. Its 529-record existing-only proof, no-decoration/native-write guards, budgets, invalidation fences, and unsafe-failure latch are preserved. No measured justification for overlapping native scopes was established.

## Diagnostics

Use /hj wrap preview status, /hj wrap completion status, and /hj wrap diagnostics.
Ready/preparing/rejected are server snapshot states; cached/meshes are client observations.
Global deferred, temporary, blocked and prefetched counts remain separate.
Full diagnostics include count/mean/max timing samples for:
disk+DataFixer read, palette validation, proof, queue residency, native completion,
snapshot, equivalence comparison, dispatch-to-ACK, client queue, decode/install,
mesh compilation, CPU mesh installation and install-to-mesh latency.
Native read combines disk and DataFixer work; it is not a pure physical disk benchmark.
Mesh latency includes waiting and is separate from compiler CPU time.
An installed/visible-list mesh is not proof of correct rendered pixels.
Server average MSPT and used/max JVM heap are provided; heap sampling is not allocation profiling.

## Validation method

The build runs focused completion/preview tests, the existing two-seam no-decoration
native fixtures with 2,484-record semantic comparisons, a real Forge server with
two owner footprints at distances 4/6/8, and an integrated native client with a
fixed camera at both seams and all three distances. It also runs the connected
lost-ACK/refresh/retreat/cleanup/native-light isolation regression.
Synthetic FULL records are cloned only inside disposable CI build directories.
No real Earth save is accessed or changed by these tests.

The baseline branch measures 0.23.1 with timing probes and the same FULL client
fixture. First-ready latency is recorded separately from the stationary soak.
Software-rendered CI is capped at 30 FPS. Its frame times do not establish
performance on the user's GPU. Native two-owner tests are not two simultaneously
rendering real clients. See verification.json and the release measurements below.

## Manual retest

1. Back up the disposable Earth copy; install matching 0.24.0 JARs manually.
2. Keep the existing explicit preview/completion test datapacks. Set both server and client distance to 4; restart.
3. Approach each seam, stop and keep the camera fixed. Confirm eligible cached terrain appears without turning. Record both concise status commands and full diagnostics.
4. Travel north/south along the seam, reverse, retreat beyond 768 blocks, return, then reconnect. Ready aliases should remain until a legitimate footprint/session change.
5. Repeat at distances 6 and 8. Missing/corrupt records must remain blocked; temporary pressure must drain while stationary.
6. Repeat with two nearby participants. Observe server MSPT, heap, deferred work, cache limits and client frame times.
7. Disable preview through its datapack, reload, and confirm canonical terrain and physical fallback remain normal.

Incomplete/unsafe/missing/corrupt records are never repaired. Fast flight may still
outpace single-operation native completion. Large real-Earth packets may reach the
unchanged encoded-byte ceilings. Unsupported renderer mods remain rejected.
No seamless traversal, cross-seam interactions, entity rendering, vehicles,
Xaero tiling or production activation is added.

## Recorded measurements (candidate build 52036613903)

Pinned source: 5065fa5df52c7337cd6fd940ef0287eee0633943.
Baseline build 52035870740; probes do not change 0.23.1 delivery/render behaviour.
Each result is one hosted-runner sample; comparisons are indicative, not a hardware guarantee.

| Effective distance | Columns/client | Baseline first-ready, mean east/west | Candidate | Reduction |
| --- | ---: | ---: | ---: | ---: |
| 4 | 55 | 3.93 s | 2.60 s | 33.9% |
| 6 | 105 | 5.48 s | 3.52 s | 35.8% |
| 8 | 171 | 8.77 s | 5.61 s | 36.0% |

The new ACK pump removes the next-tick idle gap. On the FULL fixture, proof averaged
12.5 ms, snapshot creation 0.084 ms, client decode 0.021 ms, installation 0.151 ms,
and dispatch-to-ACK 33.7 ms. Delivery/frame cadence dominated full-footprint latency.
Client mesh compilation averaged 1.79 ms; CPU mesh installation 0.003 ms; install-to-
mesh latency averaged 299 ms (max 2.97 s), including queued work. Native section/
frustum notifications improved fixed-camera visible nonempty alias sections:
baseline east/west 32/7, 12/11, 8/10 versus candidate 32/32, 62/62, 96/96 at distances
4/6/8. These are native visible-list and mesh observations, not a screenshot/pixel
quality assertion or manual Earth-world acceptance.

Two disjoint native owner footprints reached 110/110, 210/210 and 342/342 ready in
1.54, 2.69 and 4.39 seconds, with 1.62, 3.10 and 5.05 MiB encoded server snapshots.
Native server heap samples were 392–449 MiB; MSPT 0.79–2.60. Integrated-client heap
samples were 413–763 MiB and server MSPT 2.66–5.06. Candidate frame means were
33.64–33.93 ms under the software renderer's 30 FPS cap; baseline 33.73–36.87 ms.
Neither these sampled heaps nor frame means are measured peak RAM or user-GPU FPS.
Preview-tick CPU averaged 0.88 ms, max 35.1 ms; the 2 ms snapshot budget is cooperative
and cannot preempt one expensive operation, JIT, GC or OS scheduling.

In the native CARVERS fixture, completion queue residency averaged 2.12 s, proof
114.6 ms and native lifecycle 181.7 ms. The serial queue dominated this batch, unlike
the FULL delivery case. Native data read+DFU averaged 0.195 ms/record; palette
validation 0.029 ms/record. 1,272 immutable proof-cache hits were observed with
8,783 misses before deliberate failure injection. Existing cache revision checks
and queued-write invalidation fences remain unchanged; cache capacity/TTL and
native concurrency were not increased speculatively. Timers are inclusive where
stages contain other stages; do not add all means together.

Controlled scheduler-only comparisons (immediate synthetic immutable 8 KiB backend):
171 initial snapshots took 85 ticks before and 42 after; two disjoint distance-8
windows moving one Z chunk/20 ticks had 107,999/171,000 ready samples before and
154,342/171,000 after (63.2% → 90.3%). These measure scheduling/capacity, not actual
Earth CARVERS throughput. The real connected-client FULL test separately establishes
the delivery improvement. Manual sustained-Z flight and two real client frame rates
remain acceptance checks.

168 focused unit tests passed, zero failures/errors/skips; 34 native preview checks;
51 native completion/mutation checks (42 west including shared checks + 9 east).
2,484 saved fixture chunks had zero final block/biome changes, zero outside saved
records and preserved canonical identities. Connected stationary, refresh, bounded
lost-ACK recovery, retreat/re-approach, datapack-disable cleanup and native-light
isolation passed. All tests use disposable synthetic worlds. No user Earth save
was audited, modified or gameplay-tested for this release.

The final build's verification.json contains its own timing samples; the pinned
measurement JSON files preserve the comparable baseline/candidate experiment.
Effective preview distance is min(server view distance, requested client distance),
and must be 2–8. Use the same value on both sides for reproducible manual tests.
