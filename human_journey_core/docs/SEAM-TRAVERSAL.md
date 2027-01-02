# Experimental unmounted seam traversal — Core 0.25.0

This is a disposable-world prototype for Minecraft 1.21.8 / Forge 58.1.18. It is not production multiplayer, vehicle wrapping or a universal mod-coordinate adapter. Manual visual acceptance remains required.

## Install and opt in

1. Back up the Earth save and use a separate disposable copy. Close that world before changing files.
2. Use an isolated matching 0.25.0 client/server profile **without Xaero World Map, Xaero Minimap or renderer replacements/shaders**. Core rejects the known incompatible IDs rather than recording presentation coordinates into map files. Keep the normal profile/map files separate.
3. Manually replace the previous Core JAR with `human_journey_core-0.25.0.jar`; do not retain two Core versions. Keep the normal required TAN/GlitchCore dependencies. No JVM arguments.
4. Enable only the supplied `HumanJourneyCore-0.25.0-experimental-traversal.zip` in the disposable world's datapacks. Remove/disable older experimental packs that override the same resources. Restart Minecraft and enter the copy.
5. The pack supplies schema-2 `data/human_journey/core/world_wrap.json` with PHYSICAL selection, existing preview/completion resources, and this new resource:

```json
{
  "schema_version": 1,
  "enabled": true,
  "development_test_world": true,
  "single_unmounted_player_only": true
}
```

Path: `data/human_journey/core/wrap_traversal.json`. All four keys are required; unknown keys/versions fail closed. No file/disabled file leaves traversal inactive. The global `SEAMLESS` manifest mode remains unavailable; this separate explicit test resource selects the prototype and excludes the physical movement handler. Earth Protection must be ready. The example also explicitly enables **world-data-modifying experimental no-decoration completion**; it is only for the disposable copy. To test only already-FULL destinations, disable its `wrap_completion.json` independently.

Use `/hj wrap traversal status`, `/hj wrap preview status`, `/hj wrap completion status` and existing full diagnostics. A known valid FULL test location is preferable; no new real-Earth route was audited for this release. Existing proof failures are not converted into readiness.

## Coordinate and transition contract

The authoritative Overworld remains X in [-12288,12288), period 24576 blocks/1536 chunks; Y and Z are unchanged. A client frame has session UUID, monotonically increasing epoch and integer chart. Presented X = canonical X + chart × 24576. Crossing updates the chart, so the native client player and camera continue through 12288 or -12288 while the server player occupies the opposite canonical side. Frame/chart data is ephemeral, never a second world ledger; canonical storage, geography and discoveries retain their IDs.

Only the explicitly active client projects supported native terrain/light/block-update/teleport packets and basic block interaction/player-movement packets. Approved opposite-side snapshots enter the native client chunk cache as bounded aliases; outside padding packets cannot overwrite them. Former native source columns remain visible during handoff, and destination columns transfer to vanilla ownership. Other worlds retain the renderer-only preview and normal native storage paths.

Crossing requires:
- one connected, alive, unmounted player; walking or creative flight;
- native FULL/light-correct existing terrain halo and successful ExistingDestination source/arrival lifecycle leases;
- acknowledged native alias terrain after its light-update FIFO fence;
- matching block states in a bounded arrival/prediction corridor (at most 2048 samples per tested column), not unrelated far-away fluid or lighting changes;
- split canonical collision checks and native world-border acceptance.

A custom version-1 optional channel (`human_journey_core:seam_traversal`) fences each session/epoch/sequence. Server COMMIT precedes the native canonical teleport; native teleport acknowledgement and HJ frame acknowledgement are both required before RELEASE. Input prediction is bounded to 1.5 blocks while awaiting acknowledgement; invalid/unready transitions hold safely and are reconsidered as preparation advances. Native movement and reach checks remain in use.

The server timeout is 100 ticks per commit/recovery; the client timeout is 300 ticks, allowing the source recovery acknowledgement. Rollback restores pinned canonical source/frame and deliberately stops velocity while waiting for recovery acknowledgement. A failed recovery disconnects instead of accepting an inconsistent frame. Normal successful crossings preserve orientation and movement direction. Gameplay camera appearance still needs manual assessment.

## Safety, reload and resource bounds

Existing completion concurrency, budgets, no-decoration policy, native-write guards and canonical save protection are preserved. No missing/corrupt terrain is repaired. ExistingDestination leases are released on retreat/disconnect/death/dimension change/stop and renewed before expiration. Snapshot retention adds at most 15 acknowledged seam-near columns / 16 MiB encoded references; the existing preview cache/bandwidth/column limits remain. Source and arrival leases are bounded by the existing native dependency limits.

Datapack changes wait for an active transfer to finish. Disabling/changing the mode while a nonzero frame is active causes a safe reconnect at canonical coordinates rather than abruptly rebasing the live camera. Death/native respawn and dimension changes clear client projection. Disconnect/reconnect starts a new chart-zero session. Never treat cancellation as rollback of native completion already underway.

## Deliberate limitations

- Exactly one player; no production multiplayer, boats, passengers, mounts, swimming, sleeping, elytra or spectator mode. Unsupported active-frame states stop safely.
- Native renderer only; known map/renderer replacement IDs are rejected. No Xaero integration or map repetition.
- No entity mirroring: NPCs, dropped items and other entities are not projected into aliases; native entity interactions are withheld during traversal. Do not use this profile for ordinary survival play.
- Basic placement, breaking, native block updates and use interactions are projected. TAN 21.8.0.2's hand-drink BlockPos is also canonicalized on the client main thread; Core's existing canonical server ray/reach/water validation remains authoritative. Other mods' coordinate-bearing custom packets are unvalidated.
- Native block sounds/events/crack effects are projected; particles and every possible modded effect are not a universal coordinate layer.
- Charts are bounded to ±16; reconnect before reaching the limit. F3/client coordinates are presentation coordinates; server commands use canonical coordinates.
- Alias block entities/entities and their complete client-side behavior are not guaranteed. Cross-boundary block/entity interactions are excluded.
- Native server collision is canonical; split-seam preflight is not a claim of globally seamless chunk physics. Abrupt imported terrain discontinuities can safely hold/reject a crossing.
- Missing/incomplete/corrupt data and insufficient lifecycle/collision readiness hold the player; no empty destination is declared safe.

## Focused validation

The archived `verification.json` records actual unit/native/connected results and source commit. CI uses a disposable synthetic Forge world with verified stored FULL chunks, native light/chunk codecs, native input, water-flight and land-walking routes, native place/break/use and collision, forced missing frame acknowledgement/rollback, missing destination hold, death/respawn and dimension cleanup. Software rendering and nonempty native visible-section checks do not establish pixel-level camera quality or real Earth gameplay acceptance.

No production save, installed mods or main datapack was changed. The fixture preparation scripts refuse user-save locations. Development automation is excluded from the runtime JAR.

## Manual test checklist

1. Confirm the isolated no-Xaero profile and disposable copy; check protection ready and traversal requested/active. Only one player.
2. At an eligible FULL ocean seam, creative-fly east across X=12288, then west across the opposite edge. Watch the coastline/water and camera for jumps, gaps or rubber-banding.
3. Repeat on land, walking both directions. Verify yaw/pitch, momentum, collision and several back-and-forth crossings.
4. After arrival, place and break a block and use a lever/door. Verify inventory/components and survival values are unchanged by the crossing itself.
5. At a missing/unready destination, keep approaching: player must remain held while eligible preparation continues; missing/corrupt records remain explicitly diagnosed.
6. Retreat/re-approach, disconnect/reconnect, die/respawn and change dimension. Confirm no stuck input, stale aliases or temporary ticket growth. Reconnect starts at canonical coordinates.
7. Disable the test pack/restart and check ordinary physical fallback with its separate valid manifest, or normal worlds without any wrap manifest.

Next work requires manual acceptance of this narrow prototype before vehicles, multiplayer, entity projection or map adapters.
