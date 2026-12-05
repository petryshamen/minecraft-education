# World Wrap foundation — Core 0.19.1

This release implements an original coordinate kernel and datapack-only activation, **not playable seamless traversal**. Minecraft 1.21.8 / Forge 58.1.18. Physical crossing uses the existing 0.18.4 group/lifecycle/protocol/ticket/rollback code. No new rendering, packet rewriting, terrain preparation, migration, Xaero modification or automatic installation.

## Coordinate contract
Server storage, blocks and entity UUIDs stay canonical. X interval is [-12288,12288), period 24576 blocks / 1536 chunks; Y/Z are unchanged. CoordinateSpace has separate block/chunk floor-mod algebra, bounded finite doubles and nearest aliases (half-period ties choose higher X). Client presentation is U=C+chart*period. These functions are not called by live movement or rendering.

CoordinateFrame is a **future** per-connection session UUID + monotonic epoch + chart + ACK fence. Wrong-session, stale or unacknowledged epochs are rejected. A rebase produces a new unacknowledged epoch and an explicit presentation delta; canonical identities do not change. Recommended rebase threshold is 2^24 presentation blocks; charts are bounded to +/-1,000,000 and all presentation numbers to 2^40. Rebase is math only: no network protocol is registered. Future adapters must translate every position-bearing packet and relative-entity baseline, validate reach, and fence/ACK old frames before resuming. The kernel's decode is normalization, **not movement authorization**.

SeamlessPorts defines inactive preparation, alias-delivery/cache, rendering, interactions and movement/vehicle interfaces. ready() is always false. A SEAMLESS request selects OFF with SEAMLESS_CAPABILITIES_UNAVAILABLE, never PHYSICAL as a silent fallback. Only SafetyRuntime is registered for physical movement; the old WrapRuntime tick loop remains unregistered.

## Developer datapack contract — schema 2
Resource: **data/human_journey/core/world_wrap.json**. The datapack is the sole world opt-in. No local trust file, world-directory hash, terrain fingerprint, import provenance or enrollment is required. Any old trust file is ignored and can be left in place.

```json
{
  "schema_version": 2,
  "enabled": true,
  "mode": "PHYSICAL",
  "dimensions": [
    "minecraft:overworld"
  ],
  "x_bounds": [
    -12288,
    12288
  ],
  "z_bounds": [
    -6144,
    6144
  ],
  "arrival_inset_blocks": 32
}
```

The separate example-world-wrap-datapack contains this enabled PHYSICAL example. Installing/enabling it is the opt-in. Install it only in the intended world. To turn it off, set enabled=false and mode=OFF, or remove the resource.

Schema 2 removes schema 1's id and identity fields. HJ Developer must set schema_version=2 and remove both fields. Schema 1 is rejected clearly; no production datapack is modified automatically. Strict required fields/types, unknown/duplicate-field rejection, maximum 16 KiB, dimension and exact boundary validation remain. Only the existing Overworld interval X [-12288,12288), Z [-6144,6144) is supported. arrival_inset_blocks remains integer 0..64 with unchanged physical semantics. JSON Schema: schemas/world-wrap.schema.json.

## Activation and reload safety
A valid enabled PHYSICAL manifest selects physical wrapping and requests Earth Protection. Exact native safety hooks must still verify before crossing can run. No manifest, disabled manifest, malformed data or unsupported SEAMLESS request selects OFF at startup. No independent TOML switch or world identity file authorises activation. Legacy activation fields remain readable but ignored; logging remains configurable as before.

Startup selection occurs before level loading. Enabling for the first time in an already running unprotected session returns RESTART_REQUIRED_FOR_PROTECTION; restart after installing the datapack. Reload decisions wait for existing transfers, rollback and post-transfer observation watches. New crossings pause while the decision drains.

Protection remains latched once active during a server session. Removing/disabling/rejecting the manifest stops new crossings after safe draining but retains containment until restart. Restart with no enabled valid manifest returns OFF and releases the latch. These are the existing 0.19.0 safety rules.

Diagnostics /hj wrap status and /hj wrap diagnostics report schema 2, activation=datapack-only, mode, protection readiness, pending reload and rejection reasons. SEAMLESS remains unavailable, never an automatic fallback to physical movement.

No terrain audit, preparation, repair or chunk generation algorithm changes are included. Existing destination lifecycle checks still reject unavailable/incomplete destinations. No automatic installation or production deployment.

## Future opposite-side preparation (not active)
Approach direction chooses the opposite canonical edge at the same Z. Plan horizon from measured preparation latency plus stopping margin and velocity; include view distance, simulation and exact native lifecycle dependencies. Prefer verified stored/resident FULL data, never use CARVERS completion as a travel-time fallback. A wider view footprint is not proven by the current eight-chunk audit strip.

Use global/per-player fair budgets for concurrent requests, bytes, disk reads, tickets, chunk count and deadlines. Deduplicate canonical leases across players with reference counts; cancel on retreat, disconnect, dimension/frame change or expiry; unload only owned tickets. Bound cache and mesh memory separately. The current pure planner rejects oversized footprints; a future provider must additionally clip protected Z, enforce residency, timings and actual byte/ticket limits. No future port is registered here.

## Next approved task proposal / manual checklist
First validate a small, read-only client seam-view prototype on an expendable test world with an audited **already FULL** destination strip. Requirements: exact Forge 1.21.8 packet/cache/renderer inspection, separately negotiated frame protocol, read-only alias views, bounded prefetch/cleanup, canonical storage assertions, unsupported-mod fail-closed policy and real client mesh observations. Initially show opposite terrain only; do not enable crossing or block interaction until all coordinate domains are covered. Keep physical transfer mutually exclusive.

Manual tests:
1. No manifest or enabled=false/mode=OFF: OFF.
2. Install the schema 2 enabled PHYSICAL example in the intended test world and restart: PHYSICAL with protection ready, without a trust file.
3. Malformed/schema 1/unsupported bounds or dimension: clear safe rejection.
4. Request SEAMLESS: explicitly unavailable, no movement/rendering activation.
5. Remove/disable through /reload during/after a transfer: drain safely, stop new crossings, retain protection until restart.

No live gameplay testing or terrain preparation is claimed by this patch.
