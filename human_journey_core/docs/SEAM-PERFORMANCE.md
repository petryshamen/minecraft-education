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
