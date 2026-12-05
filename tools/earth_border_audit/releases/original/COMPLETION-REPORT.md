# HJ Earth Border Audit 1.0.0 — completion report

This is a standalone tooling release. Core remains **0.18.4**; no replacement Forge JAR, terrain preparation or seamless gameplay implementation is included. Inspected repository baseline: e59e56d3d8ce1b32d0811a81f803316bb8c71475. Validated tooling source: 526df9895321ad63196f75bfea5021790f4897dc.

## Deliverables and local execution

The portable ZIP contains the standard-library Python auditor, Windows launcher, source, 56 tests, independent CI validators, JSON schemas, synthetic example output, audit findings, native lifecycle evidence and pinned-reference architecture study. Python 3.11+ is required; Minecraft and external packages are not required for execution. Follow README.md for exact Windows commands, sample scans, cancellation, custom strip width and exit codes. Use a stopped-world backup, a new output directory outside that world and --offline-copy. Partial copies are supported with level.dat, selected region files/external payloads, --subset and explicit Z bounds; missing subset data is not proof that the original world lacks it.

## Automated verification

Local Windows Python 3.12: **56 tests passed**, 11.551 seconds. GitHub Actions run [47569178153](https://github.com/petryshamen/minecraft-education/actions/runs/47569178153) passed on Windows/Python 3.11 and Linux/Python 3.13 (55 passed and one Windows-only launcher test skipped on Linux). Each platform also passed eight independent nbtlib fixture comparisons, JSON Schema validation including 144 chunk records, and bounded synthetic measurements. The initial Windows run found two test-fixture short-path comparisons; resolving fixture paths corrected them without changing the auditor.

Synthetic full-latitude sparse scan: 12,288 slots, 5.906 seconds, 415,227 bytes Python-traced peak allocation, 144 retained rolling results. Synthetic small FULL example: 144 records, 0.235 seconds, 251,039 bytes traced peak. These are Python allocations, not OS RSS.

Original Core runtime/build sources were protected by CI. No existing Core regression suite was newly executed: this release adds standalone tooling without changing Core Java or gameplay. The complete baseline blob-preservation check is performed when archiving. No Minecraft gameplay tests were conducted.

## Real snapshot audit

The user-selected Earth snapshot was scanned read-only: 12,288 border slots, 12,166 present records, 8,674 incomplete, 3,491 at least INITIALIZE_LIGHT, 122 absent records and one compression failure. The conservative paired dependency profile passed saved-data requirements on both sides for 118 of 768 route rows; this is **not** a guarantee of runtime or visual arrival. Details and exact status counts are in AUDIT-FINDINGS.md; full JSONL reports remain local.

The real scan took 115.047 seconds, read 77,266,169 bytes, incrementally decompressed 469,244,758 bytes and peaked at 2,254,992 Python-traced bytes. Identity/size/mtime/header checks of 1,153 observed source files detected no changes. They are not full real-world content hashes or proof that a live save is consistent. Fixture tests additionally prove rb-only opens and unchanged full input hashes. The independently confirmed damaged record is chunk [761,-3]; no repair was attempted.

## CARVERS and future preparation

8,189 legacy DataVersion 2860 records contain raw liquid_carvers. Native schema 3450 remaps that status to minecraft:carvers, explaining the apparent offline/runtime naming difference. CARVERS is still before FEATURES and lighting. FEATURES invokes biome decoration and can alter imported blocks/vegetation/structures; the supplied generator has normal overworld noise settings and features enabled. Approaching can upgrade/complete native chunks, but an offline status cannot prove that happened in a historical session. No blanket block-preserving completion method is established.

Future preparation must be a separately approved, allowlisted clone experiment with immutable backups, exact mod/settings pinning, dependency/write guards and semantic before/after comparisons. Do not promote status strings or generate absent chunks. Recovery of the damaged/missing records also needs a separate task.

## Seamless architecture recommendation

SEAMLESS-ARCHITECTURE.md compares extending transfer/preloading/visual copies with a coordinate-virtualization layer across correctness, complexity, CPU/network/memory, compatibility, tests and code reuse. Preferred: **separate X-only canonical-server/per-client coordinate virtualization**, with existing physical transfer retained as a mutually exclusive fallback. Preloading alone cannot provide continuous blocks, interactions or entities.

Circumnavigate was inspected at 5d662fb3ab0fd5563f9c5af7cb4a70576847c258 (Fabric 1.21.1; AGPL-3.0-only headers). Seamless World Wrap was inspected at 41534c0877a10bfc9a2ebd354df1095b4e5b161f (Fabric/NeoForge 1.21.1; MIT). Neither establishes Forge 1.21.8 compatibility. No reference implementation was copied. Pinned links, dependencies, packet/view mechanisms and limitations are documented, including canonical client rebasing in the latter project rather than an assumed unlimited client coordinate plane.

Phases: facts/tooling now; approved clone-only terrain preparation; pure Forge coordinate kernel; read-only alias-view prototype; interactions; vehicle/mod compatibility. Open issues include lighting/fluid/redstone topology, seam terrain continuity, per-client network frame/ACK correctness, third-party payloads, modded entity state, memory and view budgets, licensing and Xaero canonical map storage. No universal mod compatibility is promised.

Main Planner approval is required before implementing virtualization, choosing code reuse/license terms, permitting any clone completion experiment and its allowed data changes, or modifying production world data. Xaero visual repetition remains a separate future integration. No gameplay/world modification follows automatically from this report.
