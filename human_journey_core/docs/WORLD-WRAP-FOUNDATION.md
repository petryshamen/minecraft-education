# World Wrap foundation — Core 0.19.0

This release implements an original coordinate kernel and datapack activation, **not playable seamless traversal**. Minecraft 1.21.8 / Forge 58.1.18. Physical crossing uses the existing 0.18.4 group/lifecycle/protocol/ticket/rollback code. No new rendering, packet rewriting, terrain preparation, migration, Xaero modification or automatic installation.

## Coordinate contract
Server storage, blocks and entity UUIDs stay canonical. X interval is [-12288,12288), period 24576 blocks / 1536 chunks; Y/Z are unchanged. CoordinateSpace has separate block/chunk floor-mod algebra, bounded finite doubles and nearest aliases (half-period ties choose higher X). Client presentation is U=C+chart*period. These functions are not called by live movement or rendering.

CoordinateFrame is a **future** per-connection session UUID + monotonic epoch + chart + ACK fence. Wrong-session, stale or unacknowledged epochs are rejected. A rebase produces a new unacknowledged epoch and an explicit presentation delta; canonical identities do not change. Recommended rebase threshold is 2^24 presentation blocks; charts are bounded to +/-1,000,000 and all presentation numbers to 2^40. Rebase is math only: no network protocol is registered. Future adapters must translate every position-bearing packet and relative-entity baseline, validate reach, and fence/ACK old frames before resuming. The kernel's decode is normalization, **not movement authorization**.

SeamlessPorts defines inactive preparation, alias-delivery/cache, rendering, interactions and movement/vehicle interfaces. ready() is always false. A SEAMLESS request selects OFF with SEAMLESS_CAPABILITIES_UNAVAILABLE, never PHYSICAL as a silent fallback. Only SafetyRuntime is registered for physical movement; the old WrapRuntime tick loop remains unregistered.

## Developer datapack contract
Resource: **data/human_journey/core/world_wrap.json**. Highest-priority active server resource wins normally. Maximum 16 KiB, strict required fields/types/bounds, unknown fields/duplicate keys rejected. JSON Schema: schemas/world-wrap.schema.json. The separate example-world-wrap-datapack is inert until deliberately configured.

Example for a reviewed test import (replace the digest with the reviewed source archive/provenance SHA-256):
```json
{
  "schema_version": 1,
  "enabled": true,
  "mode": "PHYSICAL",
  "id": "human_journey:earth",
  "dimensions": ["minecraft:overworld"],
  "x_bounds": [-12288, 12288],
  "z_bounds": [-6144, 6144],
  "identity": {
    "method": "operator-terrain-pins-v1",
    "provenance_sha256": "REPLACE_WITH_64_LOWERCASE_HEX_SOURCE_PROVENANCE_DIGEST"
  },
  "arrival_inset_blocks": 32
}
```
enabled=false requires mode=OFF; enabled=true requires PHYSICAL or SEAMLESS. Only the fixed 0.18.4 Overworld bounds are implemented; other dimensions/intervals are rejected rather than pretending the fixed containment mixins support them. Inset accepts integer 0..64, with the same physical fallback semantics as 0.18.4.

No manifest, invalid manifest or unverifiable world => OFF on startup, no Earth bounds imposed. Unknown/new schemas fail closed. Rejection diagnostics do not expose source paths/root digests. No gameplay/progression data schemas need migration.

## World identity and operator trust boundary
A datapack cannot authorise itself. The local operator must independently verify the imported Earth source and explicitly attest to it. Core verifies a separate **config/human_journey_core-earth-trust.json** under the server/game instance config directory (not a datapack file). It binds:
- schema 1, reviewed_import=true;
- exact manifest ID and reviewed source-provenance SHA-256;
- SHA-256 of the canonical local world directory;
- 16 exact raw stored terrain-record SHA-256 pins distributed across four X bands and four Z bands.

Samples are selected within 8 chunks of X [-767,-256,256,766] and Z [-320,-128,128,320], one per cell, inside Earth. Hashes cover compression marker + compressed/internal payload, excluding timestamp and allocation. No seed or private path is displayed in diagnostics. Maximum trust JSON 32 KiB; one record <=4 MiB; 16 bounded synchronous reads at start/reload, not every tick. External .mcc/type4 samples are unsupported; enrollment selects another existing sample or fails.

**This is operator attestation, not cryptographic proof of geographic meaning.** The operator/provenance review is the root of trust; the pins prevent accidental copied-datapack activation, and detect replacing the reviewed terrain in the same directory. An administrator able to edit the local allowlist can authorise any world. The pin set is not a full-world authenticity/integrity audit and certifies no lifecycle/entity/render readiness. Missing/corrupt/incomplete destination rules remain 0.18.4 existing-only rejection. Do not confuse the earlier audit's level.dat fingerprint with this identity scheme.

### Offline enrollment on Windows
No enrollment is performed automatically by Core or this release. Close the world; review an authoritative import/backup and its provenance first. From the source project's human_journey_core folder, using Python 3.11+:
```powershell
python -B tools/earth_identity.py --world "D:\Earth-test-copy" --output "D:\review\human_journey_core-earth-trust.json" --manifest-id human_journey:earth --provenance-sha256 ACTUAL_64_LOWERCASE_HEX_DIGEST --i-confirm-reviewed-offline-import
```
The output parent must already exist, output must be new/outside the world, and all world opens are rb. This helper fingerprints stored records without completing/decoding them and does not install its output. Review the JSON, then manually place it in the selected instance's config directory. Add the configured example datapack to the **test world**, restart, inspect /hj wrap status and /hj wrap diagnostics. No manual TOML activation is needed.

Moving/restoring a world to another path or changing a pinned record invalidates trust. Normal gameplay/native saving can change compressed pins even if terrain looks the same: restart/reload then rejects activation. Re-attest only offline after reviewing the changes; never automatically refresh pins. This conservative first version trades convenience for avoiding accidental authorization. It requires a locally available world with at least one stored sample in every grid cell; narrow region-only subsets cannot enroll an entire Earth.

## Session, reload and old configurations
Startup selection happens in ServerAboutToStart before level loading. Native safety-hook verification still must pass before any player can cross. Protection is coupled to validated PHYSICAL activation; unfinished SEAMLESS cannot start. A rejected native safety setup refuses startup.

Old world_wrap.enabled / earth_protection.enabled TOML values no longer authorise production worlds. Their defaults/format remain readable, so stale configs cannot accidentally bound a normal world. Logging remains configurable in TOML; arrival inset comes from the manifest. The separately excluded dedicated-server fixture harness can exercise old independent protection-only tests; that bypass class is not shipped in the runtime JAR.

Reloads queue a new decision. Active transfer, rollback, and post-transfer client observation watches defer changes; no mode/protection switch happens mid-transaction. Newest queued resource wins. Once protection is active it is **latched for that server session**. Removal/invalidity/OFF stops new wraps once safe, but keeps containment and outside-generation protection until restart. Restart without a valid enabled/verified manifest is OFF/unbounded vanilla behavior. Do not remove policy while expecting Earth protection to survive the next restart.

Enabling for the first time in an already running unprotected world returns RESTART_REQUIRED_FOR_PROTECTION. This prevents activation after arbitrary chunk pipelines have already begun. Re-enabling PHYSICAL in the same already-protected session is permitted after validation. SEAMLESS is unavailable in every case. Diagnostics report selected mode, manifest presence/schema, identity validity, protection ready, coordinate period, pending reload, latch, and rejection reason. Existing LOADING/HELD/CROSSED/FAILED/rollback diagnostics remain intact.

## Future opposite-side preparation (not active)
Approach direction chooses the opposite canonical edge at the same Z. Plan horizon from measured preparation latency plus stopping margin and velocity; include view distance, simulation and exact native lifecycle dependencies. Prefer verified stored/resident FULL data, never use CARVERS completion as a travel-time fallback. A wider view footprint is not proven by the current eight-chunk audit strip.

Use global/per-player fair budgets for concurrent requests, bytes, disk reads, tickets, chunk count and deadlines. Deduplicate canonical leases across players with reference counts; cancel on retreat, disconnect, dimension/frame change or expiry; unload only owned tickets. Bound cache and mesh memory separately. The current pure planner rejects oversized footprints; a future provider must additionally clip protected Z, enforce residency, timings and actual byte/ticket limits. No future port is registered here.

## Next approved task proposal / manual checklist
First validate a small, read-only client seam-view prototype on an expendable test world with an audited **already FULL** destination strip. Requirements: exact Forge 1.21.8 packet/cache/renderer inspection, separately negotiated frame protocol, read-only alias views, bounded prefetch/cleanup, canonical storage assertions, unsupported-mod fail-closed policy and real client mesh observations. Initially show opposite terrain only; do not enable crossing or block interaction until all coordinate domains are covered. Keep physical transfer mutually exclusive.

Manual tests:
1. Normal world, no manifest (including stale enabled TOML): OFF, no imposed Earth bounds.
2. Copy only the example manifest into a normal world: local trust rejection, OFF.
3. Reviewed test import + matching manual trust + PHYSICAL manifest: protection ready and existing physical transfer retained.
4. Request SEAMLESS: explicit rejection; no alias rendering/movement.
5. Remove/alter manifest via /reload during/after boat transfer: wait for synchronization, then stop new wraps while retaining protection until restart.
6. Restart without manifest: OFF. Restore trusted policy offline and restart to resume.
7. Move/alter pins or malformed/duplicate/unsupported manifest: clear rejection, no automatic completion.
8. Retest 0.18.4 boats, passengers, orientations, interactions, missing destinations and cleanup manually. No client/gameplay acceptance is claimed by server tests.

No CARVERS completion, world repairs or production activation is authorised by installing this code.
