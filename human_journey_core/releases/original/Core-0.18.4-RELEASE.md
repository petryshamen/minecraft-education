# Human Journey Core 0.18.4 — World Wrap Stage 1 corrections

Automated validation only. Stage 1 is NOT gameplay-accepted. No production installation, configuration/world edits, terrain deletion or Xaero visual wrapping.

## Baseline and evidence

Minecraft 1.21.8 / Forge 58.1.18 / Core 0.18.3, repository baseline `030c5949391cf87bbb85a337d81b1d8e9d2be329`. The installed 0.18.3 JAR matched its release SHA-256. Read-only latest.log contains CROSSED messages followed by 'Received passengers for unknown entity' and a vehicle moved-wrongly correction. Several logged CARVERS failures now have FULL records on disk. This proves completion state changed and persisted; it does not identify the exact activity responsible for every historical failure.

Validated source `7a6e7140b66db03d574687eda257faa678e4c2f8`. [Build and test run 47464172964](https://github.com/petryshamen/minecraft-education/actions/runs/47464172964). Concurrent repository content is preserved.

## Destination availability and CARVERS

The exact native order is CARVERS -> FEATURES -> INITIALIZE_LIGHT -> LIGHT -> SPAWN -> FULL. Upgraded legacy liquid_carvers may report carvers. Blocks already present are not proof that features/lighting ran. The reported mismatch is a real stage deficit, not merely an unloaded chunk. Ordinary nearby native loading can complete and save that data, explaining why routes can progressively become usable. The isolated fixture verifies rejection, separate ordinary completion, fresh resident acceptance, save and cold acceptance after a genuine server restart.

Per-attempt proof now distinguishes actual resident FULL objects from upgraded disk status. Resident identities are rechecked before tickets; an unload race automatically falls back once to fresh disk proofs for all dependencies, rather than repeatedly rejecting a complete saved route; no positive cross-attempt proof cache is used. Native entity storage and entity-ticking readiness are required in addition to block residency. The entire simulation halo is proven before adding bounded loading+simulation tickets. A cold but complete saved destination is loadable without a second player. CARVERS terrain is not silently promoted or decorated by wrap. Genuinely missing/incomplete/corrupt data stays held with stored/required status and dependency role. Complete-map import/preparation remains necessary where the source Earth data is incomplete.

## Transfer defects and fixes

A mounted native client acknowledges PlayerPosition but does not use it to move its vehicle. ACK alone therefore cannot prove an attached client boat or usable destination. Relative entity updates also have independent codec baselines. Redundant SetPassengers can eject/remount riders. A resident FULL chunk alone does not certify simulation/entity-storage readiness. These were concrete gaps in 0.18.3, consistent with the observed boat/interaction/sky symptoms; the historical log cannot prove which gap caused each individual incident.

The transaction retains original entities/UUIDs/native passenger links, both source and destination lifecycle leases, native tracking and chunk ACK fences. Native stream baselines are flushed before forced root publication; unchanged native passenger graphs are not manually ejected/remounted. CROSSED now requires two actual read-only client observations of root/player UUIDs, graph, positions and received non-air terrain. Movement is held during staging, with original motion released only after confirmation. No game-mode/reach/client-loaded/teleport validation bypass is used. All-air arrival footprints are rejected server-side too.

A failed confirmation restores the whole group to the retained collision-checked source and requires source confirmation. Rollback is explicit FAILED/rolled_back, never CROSSED. If source restoration is unsafe, retain complete canonical server state and disconnect recipients; unrecoverable partial native position writes fail closed. Connected-player and mounted movement containment no longer depends on the transient isAddedToWorld flag. Mounted PlayerPosition reports are checked as player footprints, never as root-vehicle coordinates: the expanded two-rider reverse test exposed that seat offsets could otherwise trigger repeated correction/teleport locks. Only the controlling vehicle position packet initiates a mounted crossing. A bounded 60-second post-cross watch detects later unexplained client riding-state/terrain loss and checks both observed positions stay canonical; legitimate native dismounts stop it. It never resets survival state or recreates entities.

Direction reversal is not established by the logs. Translation preserves Y/Z, yaw/pitch and native known movement. Automated vector and packet checks cover both directions; actual camera/steering feel needs manual testing.

## Changed systems and limits

Changes are isolated to the wrap integration, its new client observation module, wrap mixins/tests, validation tooling and documentation. ExistingDestination handles fresh lifecycle proofs/tickets. SafetyRuntime owns group containment, staging, rollback and diagnostics. WrapSync manages native stream delivery and observation. WrapProof/WrapProofNetwork provide bounded matching-client reports. WrapProofClient is registered only on the physical client and observes real client state. EarthPacketMixin, EarthMovementMixin, EarthMapMixin and WrapTrackerMixin preserve native authority/tracking. Dev fixture classes are excluded from the runtime JAR.

Limits: 4 concurrent jobs; 16 group members; 25 ticket centres; 81 FULL halo chunks; 121 total proof dependencies; 32 active/512 queued reads; ten-second disk-read timeout; 200-tick preparation, confirmation and rollback bounds; 641-tick non-persistent ticket expiry. Tickets use actual native entity-section centres. Post-watch: at most 64 groups, 40-tick polls, 60 seconds. Reports contain at most 16 nodes and approximately 1 KiB; stale/other-player nonces cannot complete a transfer. They never write authoritative positions.

## Executed tests

- 701 JUnit tests, 0 failures; 18 existing no-world Forge checks.
- Existing Earth safety dedicated-server fixture: 21 + 21 assertions across save/restart. Includes native legacy loading, pinned Dynamic Lights, outside padding/write/save protection and no new outside records.
- Expanded native transfer fixture: 209 + 206 assertions in two real dedicated-server processes. Each executes eight bidirectional foot/flight/one-passenger chest-boat/two-passenger normal-boat crossings at four separated Z routes, plus a separate CARVERS lifecycle route. Real native server entities, movement handlers, trackers, chunk senders, teleport/chunk acknowledgements and block placement/break/use handlers are exercised through bounded packet replicas.
- Delayed old-source unload and ordinary boat movement run for 400 ticks. Whole-group rollback is exercised by deliberate client terrain-confirmation rejection. UUID, native passenger links, cargo, orientation/velocity, leases, cold saved routes and zero wrap terrain-generation steps are checked. Ordinary CARVERS completion is explicitly separate and counted, never attributed to wrap.
- 431 old runtime classes are byte-identical. Unrelated assets/data/mixins/examples are unchanged. Java 21, root pack.mcmeta 64, version, exact source/JAR parity, client isolation and excluded dev harness are checked.

These are automated native-server/packet-replica checks, not a real Minecraft client, visual test or full installed-mod-stack gameplay acceptance.

## Configuration and remaining limitations

Update BOTH server and every client to 0.18.4. The required isolated human_journey_core:wrap_transfer channel is checked before mutation; an older client is safely rejected. Both switches remain off by default. In a backed-up disposable Earth copy, manually set `earth_protection.enabled=true`, `world_wrap.enabled=true`, `arrival_inset_blocks=32` in `serverconfig/human_journey_core-world-wrap.toml`, then restart. Protection must verify ready before wrapping activates. No datapack/progression/discovery migration is required.

Use `/hj wrap status` and `/hj wrap diagnostics`. LOADING/HELD/FAILED, committed SYNCING, ROLLING_BACK and confirmed CROSSED are separate. Reports include source/target, actual members, stage/role, resident versus disk origin, simulation readiness, client proof and rollback outcome. Capture latest.log if any mismatch/reconnect warning appears.

Incomplete imported data remains unavailable until legitimately prepared outside wrap. All-air rejection cannot certify that every non-air chunk is the intended Earth terrain. Inherited ordinary in-bounds native completion/generation is unchanged; outside padding is unsaved/read-only. No existing outside chunks or Xaero caches are deleted. The client observation certifies received non-air chunk data, not GPU rendering. Real clients, integrated server timing, arbitrary modded rideables, actual mounted-player save/login restoration, disconnect/death/respawn, latency, full mod-stack interference and simultaneous live groups require manual acceptance. Fail-closed disconnection/server halt are exceptional protections, not claimed smooth recovery. Xaero repetition remains separate.

## Manual acceptance checklist

1. Back up a separate Earth copy; install matching 0.18.4 on server and clients manually, with no duplicate JARs. Keep production untouched.
2. Cross east/west on foot and in flight at several northern/southern Z routes without visiting the far coast first. Repeat after a full restart. Complete saved data must load cold; incomplete data must remain safely held.
3. Use the same boat/chest boat with cargo, first one then two real riders. Reverse repeatedly. Verify UUIDs, passenger links and cargo; continue moving at least 60 seconds so old source chunks unload.
4. Immediately place, break and use blocks after every CROSSED. Confirm terrain, camera, movement direction and controls on both clients. Any empty arrival, separation or interaction failure rejects acceptance.
5. Exercise safe rejection and interrupted confirmation in the copy. The whole group must remain canonical or roll back together. Capture all FAILED/ROLLING_BACK/reconnect diagnostics.
6. Verify ordinary loading/protection, progression, geography/discovery, NPC economy, water/temperature/juice/fishing and Xaero controls are unchanged.

Detailed implementation/configuration guide: WRAP-LIFECYCLE-CORRECTIONS.md in the source project.

## Artifacts

- human_journey_core-0.18.4.jar — SHA-256 `1ece9cc7996c00728c5df35e40836c7e9d4c7cd1f5f6d8c5facfd9324b4e8b63`
- HumanJourneyCore-0.18.4-source.zip — SHA-256 `b8559a1f28f3826002da1b564576ea1dfc97b8349e43259725f598e13f60a5f1`
