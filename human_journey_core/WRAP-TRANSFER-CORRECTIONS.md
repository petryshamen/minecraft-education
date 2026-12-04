# World Wrap Stage 1 — 0.18.3 transfer corrections

This is an opt-in corrective build for Minecraft 1.21.8 / Forge 58.1.18. It does not provide Xaero visual wrapping. No production world or client/server configuration is installed or changed by the build.

## Configuration

Use a backup/copy test world. Stop it before changing its `serverconfig/human_journey_core-world-wrap.toml` (retain the existing file and other settings):

```toml
[earth_protection]
enabled = true

[world_wrap]
enabled = true
arrival_inset_blocks = 32
```

Restart and inspect `/hj wrap status` and `/hj wrap diagnostics`, permission level 2. Both switches remain disabled by default; physical crossing requires verified protection readiness. No datapack migration is needed. The inherited canonical bounds are X [-12288,12288), Z [-6144,6144), Overworld only; no north/south wrap.

## Destination availability

Memory residency is diagnostic, not proof of stored coverage. Each attempt makes fresh, bounded native upgraded-storage reads, including Minecraft's pending write queue. Collision/support target chunks must already be FULL. Their surrounding loading dependencies need the exact minimum status required by the pinned native LOADING pyramid, rather than FULL everywhere. A complete target can therefore load while a legitimate surrounding lighting dependency is not FULL.

Only after every required record passes are loading tickets acquired. Unknown status, wrong coordinates, invalid section structure, absent record, insufficient status, outside extent, timeouts and queue budget failures are explicit failures. No wrap-specific generation fallback is supplied. A failed attempt holds the group on the source side. Visiting a destination may legitimately save/complete chunks through ordinary vanilla loading; it must not be necessary merely to make an already sufficient stored destination resident.

Read-only inspection after the reported visits found stored FULL at [764,-124] and [764,-179], but legacy liquid_carvers at [764,-231] and [766,-231]. These current samples cannot establish the pre-visit status of a past failed attempt.

This does not certify every imported Earth chunk. Different Z coordinates can have genuinely different coverage/statuses. Use the failed chunk, stored status, required status and role in diagnostics; do not infer disk completeness from a region filename or world-level DataVersion. Inherited 0.18.2 ordinary in-bounds native completion/generation remains unchanged; protection prevents outside-Earth terrain persistence, not all ordinary in-bounds generation.

## Native handoff and diagnostics

`LOADING`: no group committed; fresh proof/load in progress. `HELD`: safely retained/no completed crossing. `FAILED`: explicit proof, placement, topology or synchronization failure. `SYNCING`: server group committed, awaiting normal native teleport acknowledgement, target chunk delivery and FIFO chunk-batch acknowledgement. `CROSSED`: native acknowledgements completed and final pairing/rotation refreshed. A synchronization timeout explicitly disconnects affected recipients for reconnect rather than silently leaving an indefinite interaction lock. Do not interpret `committed=true` alone as completed client synchronization.

Source and destination leases remain owned through handoff (bounded 200 ticks preparation plus 200 ticks synchronization; ticket lifetime 441 ticks). Existing recipient pairing of the original riding hierarchy is retained during target chunk delivery; unrelated observers keep native behavior. Late source-side player/vehicle movement packets are ignored during the short committed synchronization phase; native acknowledgements remain active. Final forced vehicle position, passenger lists, native player rotation and movement baselines are refreshed without changing game mode or bypassing native interaction/teleport validation. Pre-commit mount changes cancel the transaction and prevent accidental immediate on-foot fallback; move inland or remount to retry. Deliberate post-commit dismount is respected.

A mounted client normally ignores the ordinary player-position update, so acknowledging that packet alone does not prove the boat is known or target terrain delivered. Target delivery and passenger identity are separate requirements. The server keeps the same entity UUIDs/objects and inventories; no clone/recreation or persistent world migration occurs. Position translation preserves Y/Z, yaw/pitch and captured native movement vectors; no vector or longitude-facing rotation is applied. Arrival inset remains an intentional inward adjustment.

## Manual acceptance checklist — user only

1. Restart the copied Earth world with protection/wrap enabled and inset 32. Cross east and west on foot and in flight at several Z coordinates, including previously failing locations. Repeat after a full restart without manually visiting the opposite coast.
2. Immediately place a block, break it and use a lever/container after each completed `CROSSED`. Verify no persistent interaction lock or camera flip.
3. Cross both ways in a boat, then a chest boat with cargo, and repeat in the same boat. Verify every rider, the boat UUID/cargo and attachment survive. Test a second rider separately; inspect both clients.
4. Compare heading and movement before/after both crossings; distinguish normal boat steering/camera effects and inset relocation from reversal. Re-enter the seam repeatedly and test simultaneous groups.
5. At genuinely absent/incomplete destination data, verify the full group remains contained, diagnostics identify the dependency/status failure, and no terrain is generated by destination preparation.
6. Reconnect/restart after successful and failed attempts. Confirm inventory, thirst, health, geography/discovery and ordinary chunk loading are unchanged. Inspect logs for unknown-vehicle/passenger warnings and capture `/hj wrap diagnostics` if any remain.

Automated results and precise evidence/limitations are delivered in the release verification report. Headless packet peers are not a rendered Minecraft client; appearance, integrated-server gameplay, network timing with real clients, steering and manual acceptance remain unverified until you test them. No terrain deletion, production deployment or automatic enablement is performed.
