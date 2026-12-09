# Opposite-side terrain preview — Core 0.20.3

This is an original HJ **terrain/water visual prototype**, not seamless traversal. Matching Minecraft 1.21.8 / Forge 58.1.18 clients and server are required. Physical transfers remain available when preview is off. No Xaero implementation was changed, no terrain preparation/repair is performed, and no production pack or world is installed automatically.

## Enable only in a separate Earth world copy
1. Manually install Core 0.20.3 on the test client and test server.
2. Set both client render distance and server view-distance to **2–8 chunks**; start with **6** or **4**. Higher effective distances are explicitly rejected rather than silently truncated.
3. Install the separate `HumanJourneyCore-0.20.3-preview-example.zip` in the copied world's datapacks. It provides the unchanged schema 2 PHYSICAL world_wrap.json plus the following development-only resource:
```json
{
  "schema_version": 1,
  "enabled": true,
  "development_test_world": true
}
```
Path: `data/human_journey/core/wrap_preview.json`. The extra file is at most 2 KiB, rejects unknown fields and never requests SEAMLESS. The normal schema 2 manifest still supplies the canonical world bounds. There are no world identity/trust files.
4. Restart Minecraft and enter the copied world. No custom JVM argument is needed. `/hj wrap status` should show physical wrapping inactive; `/hj wrap diagnostics` should show `exclusive=true`, `VISUAL_ONLY_BOUNDARY_HELD` and the preview counters. The selected schema 2 mode remains PHYSICAL, but the transfer handler is paused by preview ownership.
5. Approach X=12288 or X=-12288 at a known complete destination strip, same Z. Pause to allow bounded preparation, acknowledgement and native mesh compilation. Missing/incomplete records are reported, never completed. The boundary remains a barrier.

The preview resource and the valid schema 2 PHYSICAL manifest are both required. Without an enabled preview resource, normal World Wrap behavior is preserved; ordinary worlds without the manifests remain unaffected. A malformed preview resource in an active PHYSICAL world holds the boundary and reports rejection rather than falling through into a physical crossing. Client rendering hooks are installed at startup on supported native renderers but fall through to vanilla behavior until the server supplies an active preview session. Old `humanjourney.wrapVisualPreview` JVM settings are unnecessary and ignored. A client without compatible native hooks receives no alias data; the test world still holds its boundary.

## Coordinate, transport and render isolation
Canonical server chunks stay at X [-768,768), Z [-384,384). Alias cells use X +/-1536 chunks (24576 blocks), with identical Z. The existing CoordinateSpace math and CoordinateFrame session/epoch/ACK contract are used. Player positions and camera coordinates remain canonical; there is no player-frame rebase or movement translation.

Approach footprints use the effective native server/requested view distance plus one renderer-neighbor ring. Only cells beyond the approaching X edge are mirrored; protected Z is clipped, never wrapped. At the seam, radius 4 needs 55 columns; radius 8 needs 171. Both directions use identical rules.

A shared pool deduplicates canonical target leases across viewers. Every stored target must satisfy FULL, and every native LOADING_PYRAMID dependency must satisfy its exact minimum status before a **loading-only** ticket is added. No simulation ticket is requested, no missing chunk is generated and no CARVERS completion is requested. Failed entries remain rejected until the viewer retreats/reconnects/restarts the preview; this prototype does not continuously retry a bad import.

Native ClientboundLevelChunkWithLightPacket STREAM_CODEC carries sections, biomes, heightmaps and sky/block light. Byte payloads are fragmented and acknowledged. One full snapshot may be outstanding per viewer; malformed bounds, wrong session/epoch, unavailable client capability and stalled delivery fail safely. Reports are observations, not authority to select chunks or move players.

The client creates detached LevelChunks at alias positions in a separate cache. It never installs aliases into ClientChunkCache.Storage, never calls ClientLevel.onChunkLoaded and never posts Forge chunk-load events for aliases. General world reads, ray casts and interaction targets therefore do not see the preview blocks. Earth Protection also rejects authoritative outside writes/positions.

Only the native RenderRegionCache section-copy path, render-neighbor readiness, renderer empty-section view, renderer-only brightness lookup, and native biome tint path can use aliases. Light masks/arrays are copied into immutable renderer-only snapshots. RenderSectionRegion brightness methods consult those snapshots for alias cells and use native lighting for everything else. The preview never queues, enables, clears or updates sections in the world's native light engine. Native chunk, light and unload packets always run normally, including outside void padding. Removal invalidates render meshes but does not clear native light. Mesh installation and renderer-copy counters are observable; they are not proof that a particular pixel was visible.

Terrain changes are sent as budgeted replacement snapshots, not per-block alias delta packets. A source failure removes the corresponding allowed alias once any outstanding snapshot has drained. Retreat, disconnect, dimension change, resource disable and server stop clear views and owned leases. Late heartbeats retain the bounded cache; one snapshot timeout does not clear the view. Cancelled proofs stop scheduling further dependency reads; already-issued reads retain a global permit until completion. Configuration changes wait for existing physical transfers/observation watches; preview and physical crossing never own movement simultaneously.

## Supported visuals and limits
| Element | Prototype |
|---|---|
| Native terrain block meshes, water/fluid meshes | Supported through native section copies |
| Biome palettes, native water/grass/foliage colors | Copied palettes; direct native biome tint, no additional seam blending |
| Sky/block light | Native packet masks/data at alias coordinates |
| Entities, NPCs, players, vehicles | Not mirrored |
| Block entities / their special renderers, signs and inventories | Not instantiated or mirrored |
| Alias interactions/collision/gameplay | Intentionally unavailable |
| Xaero world map/minimap repetition | Not implemented; aliases are not supplied to ordinary world/chunk-load consumers |
| Sodium/Embeddium/Rubidium, Oculus/Iris/OptiFine | Explicitly unsupported; preview hooks skip and capability diagnostics reject |
| Other renderer modifications | Unverified; use native rendering for acceptance |

No coast reconstruction, water leveling or fake ocean is used. A real imported seam discontinuity remains visible. Unavailable columns remain absent with an action-bar count and coordinate/status failures in diagnostics; the renderer does not substitute synthetic terrain.

Hard limits: two nearby preview viewers, 256 shared canonical leases, eight concurrent storage proofs and globally at most eight native storage reads (including cancelled owners), 200-tick preparation deadline; two canonical snapshot serializations per server tick; 64 MiB serialized server cache. Each viewer has at most 256 detached columns, 32 MiB encoded-size accounting, one <=1 MiB packet/reassembly in flight, 24000-byte fragments, four fragments per viewer/eight globally per tick, and a 200-tick chunk ACK wait after final dispatch or actual receipt progress, with at most two same-ID retries. World height above 32 sections is rejected.

These counters are not OS RSS or GPU-memory guarantees. Detached palette/light objects and native compiled meshes have additional overhead. Native render sections remain limited by the configured native view area; no second unbounded mesh scene is allocated. Snapshot refresh is at least 40 ticks and budgeted fairly; at the full 256-target pool, a complete serialization pass takes about 128 ticks (6.4 seconds at 20 TPS), plus delivery/client work. Initial availability and FPS must be measured manually on the actual Earth copy. An independently configured vanilla world-border wall may overlay the seam; this prototype does not change world-border settings. CI verification.json records measured synthetic preparation latency and actual packet bytes.

## Diagnostics and manual acceptance
`/hj wrap diagnostics` reports preview state/exclusivity, canonical X/Z, epoch, radius/footprint, ready/rejected counts, failure coordinates/status requirements, maximum preparation latency, shared lease/ticket/cache counts, client decoded-cache size, renderer copy lookups and installed mesh count. Action-bar messages give a concise ready/rejected summary. There is no per-tick log spam.

Test:
1. With preview off, confirm existing PHYSICAL behavior and schema 2 activation still work.
2. Enable only in the copy. Approach the east seam at a complete western destination. Confirm actual opposite terrain/water appears beyond +12288, cache counts rise and renderer/mesh counters advance. Walk/fly toward it: the server must hold you inside.
3. Repeat westward: eastern terrain appears below -12288, at the same Z.
4. Try to target/place/break/drink from preview-only blocks: they must not become authoritative targets. No player, boat or passenger may cross.
5. Alter a canonical opposite-side test block using an ordinary authorised canonical action, then watch its alias refresh after the budgeted snapshot cycle. No alias-side editing is supported.
6. Retreat, change dimension, disconnect/reconnect and disable the preview pack: aliases and owned tickets/cache should clean up. Check late native updates cannot resurrect old session views.
7. Visit a missing/CARVERS/corrupt destination: diagnostics must identify rejection, with no terrain completion or fake replacement.
8. Check native water/biome colors, lighting at day/night, mesh rebuilds and both seams at several GUI/render settings. Entity/block-entity/Xaero visuals are outside this test's supported elements.

Automated native server checks use disposable CI terrain only. The connected client check opens a copied disposable CI world, uses the real integrated server and preview channel, and waits for decoded aliases, renderer section-copy lookups and installed native meshes at BOTH seams after the loading screen closes. It verifies four transformed native targets without a preview launch flag, dormant vanilla fallback before activation, and alias/ticket cleanup after disabling the fixture preview resource and reloading. It does not assess pixels or claim manual visual/gameplay acceptance; that acceptance belongs to the user.

## Next phase
After manual visual acceptance on a known FULL strip, design a separately negotiated presentation-frame movement/interaction protocol with canonical reach/collision validation, acknowledged coordinate rebasing, native entity/vehicle replication and rollback. Keep the physical fallback mutually exclusive. This release does not authorise terrain completion or seamless gameplay.

## 0.20.2 visibility correction and verified saved-data route
The old neighbour hook returned false for a planned but unready alias. Minecraft 1.21.8 calls that method for all eight horizontal neighbours of a canonical render section. That could prevent canonical meshes from compiling. The old packet hooks could discard void-padding packets before any alias arrived; alias cleanup also disabled that padding column's native light, which the same native neighbour gate requires. These are verified code-level failure mechanisms, not proof that every invisible chunk in the user's session had this cause.

The new neighbour hook is additive: a ready alias may satisfy a renderer neighbour, but a missing/rejected alias never forces false. Native packet handlers are no longer intercepted. Alias light is isolated in render snapshots, so rejected requests and cache cleanup cannot remove native chunks/light. The disposable connected-client test exercises native canonical/padding light digests, neighbour readiness with a controlled no-data/rejected plan, native unload/chunk handler passthrough and cleanup. It also still checks both alias seam meshes. No claim of visual gameplay acceptance is made.

Use the saved-data route from [SEAM-VIEW-TEST-ROUTE.json](SEAM-VIEW-TEST-ROUTE.json):
- Client render distance AND server view-distance: **4**.
- Eastern viewing point: **X=12280, Z=-1976** (chunk 767,-124), look east.
- Western viewing point: **X=-12280, Z=-1976** (chunk -768,-124), look west.
- Choose a safe flight height manually; the metadata audit does not certify Y, support or collision.
- Each direction has 55 alias targets and 23 loading-halo cells. All 78 are saved FULL in the audited snapshot. Eastern view sources X chunks [-768,-763]; western view sources [762,767]; both require Z chunks [-130,-118], inclusive.
- Evidence: audit snapshot dated **2026-12-05**, fingerprint `d020cfef5b8a2d09`, metadata SHA-256 `7c4ab81625c2f35e3c509354b01b6866e7ca17beeafdb9e27500269544a51164`. This is a proof about that saved snapshot, not certification of a different/current copy or runtime light readiness.
- At the viewing point, expect the requested footprint to be 55; a different player chunk/view distance changes the footprint. Wait for native loading and diagnostics. FULL alone still does not certify `isLightCorrect`, nonempty imported terrain, client receipt or pixels.

If the tested save differs, use the existing auditor on a **stopped offline copy** for this small strip only (replace the example paths):
```powershell
python -X utf8 -B earth_border_audit.py --world "D:\\Earth-offline-copy" --offline-copy --output "D:\\HJ-preview-route-audit" --z-min-chunk -130 --z-max-chunk -117 --strip-chunks 8 --require-status full
python -X utf8 -B preview_route.py --audit-dir "D:\\HJ-preview-route-audit" --centre-chunk-z -124 --radius 4
```
The auditor may return 1 because extra sampled cells are incomplete; the postprocessor checks the exact preview footprint and reports specific failures. It reads existing audit JSONL only, retains only the necessary cells, and never reads/modifies a world. A successful result means `saved_requirements_satisfied=true` for both sides. Its dependency union is tested against an export from the exact native Forge loading pyramid; it is not the old physical-arrival route profile. No full-world audit, chunk completion or repair is required.

Manual retest: first revisit the original all-rejected location and confirm canonical ground remains rendered; then try the verified snapshot route above in both directions. Retreat/disable preview and verify canonical ground and lighting remain. Report any remaining invisible terrain with canonical X/Z, diagnostics and renderer/mod details. Seamless movement remains disabled.

## 0.20.3 stability corrections
Install matching **0.20.3 clients and server**: preview protocol is now 2 because receipt, cache-generation and diagnostic fields were added. World-wrap schema 2 and preview schema 1 remain unchanged. No JVM preview flag is needed.

Confirmed mechanisms corrected:
- A late client heartbeat previously cleared the whole cache after 120 client ticks. The server could still consider those revisions delivered. Late heartbeats now record **HEARTBEAT_LATE_RETAINED**, while disconnect/level identity changes still clean up. An unexpected client cache-generation change explicitly resynchronizes delivered state.
- Pool readiness used an initial 200-tick preparation deadline even after a snapshot was valid. A temporary readiness lapse or refresh exception could therefore delete valid data. Only initial proof/preparation failures reject the source. Refresh failures preserve the last complete snapshot and ticket, expose **retained_stale**, and retry with a bounded 40–200 tick backoff. The retained view is historical, not proof of currently fresh source data.
- The old chunk ACK clock began at stream creation, and one timeout retired the whole session. The clock now starts after the last fragment is dispatched; strictly increasing receipt progress may extend it, repeated generic heartbeats may not. Two retries resend the exact immutable snapshot with the same session, epoch and transfer ID. After exhaustion, only that cell is suppressed for 600 ticks; other aliases remain, and its next attempt can resume after cooldown. Maximum transfer lifetime after initial dispatch is 1200 ticks. A silent client pauses new delivery after 600 ticks but keeps its bounded visual cache and leases until an explicit cleanup event.
- Unchanged-policy reloads retain sessions. In-flight epoch changes retain overlap leases while awaiting the new frame acknowledgement. Unsupplied columns take priority over refreshes, then oldest-delivered columns, avoiding hot-nearby refresh starvation.
- Snapshot dispatch advances the fragment index before sending, avoiding a same-process final-ACK ordering race. Duplicate successful snapshots are acknowledged without reinstalling meshes. Raw native heightmap-map ordering is ignored when comparing otherwise identical visual snapshots.
- Native `onChunkReadyToRender` notifies the occlusion graph; it does not mark neighbouring meshes dirty. Install/refresh now queues bounded neighbour invalidation (two columns/client tick) and keeps the previous compiled mesh until native replacement. Renderer regions also capture immutable alias light references for consistent worker-side lighting.

The black water lines from the user's Earth copy have **not** been visually reproduced in CI. Stale neighbour meshes and changing worker light views are corrected rendering defects. Missing/incomplete neighbours remain genuine diagnosed gaps; real imported water/height mismatches are not blended or repaired. Native rendering is the supported baseline; alternate renderers remain unsupported.

`/hj wrap diagnostics` now distinguishes source **ready / rejected / preparing / retained_stale**, stream ID, sent/received fragment counts, retry/abandon counts, cache-generation resynchronization, heartbeat age, last delivery failure and bounded session/removal events. Client reports include encoded cache bytes, removals, resets, mesh invalidations, refresh failures, decoder-to-main-handler queue delay and recent events. **TRANSPORT_OR_CLIENT_QUEUE_UNOBSERVED** means no processed receipt was reported; it is not proof of TCP packet loss. Full receipt without final ACK is **CLIENT_DECODE_OR_ACK_PENDING**. Mesh counters are cumulative observations, not a pixel-visibility guarantee. Action-bar status continues for failed/paused sessions so a delivery failure is not mislabeled as missing source terrain.

Automated checks use only the disposable CI fixture: bounded retries, progress versus generic heartbeat, retained snapshot on readiness/refresh/budget failure, native visual equivalence, stationary cache retention past the former expiry, a deliberately withheld ACK followed by same-ID recovery, unchanged-policy reload, atomic block/light refresh with frozen worker light, retreat/re-approach, canonical light isolation and cleanup. No Earth auditing or terrain preparation is added.

Manual retest:
1. At the already working FULL route, remain stationary for at least one minute. Watch cached counts, resets/removals and delivery events; ready aliases should remain.
2. Walk a few chunks along/away from the edge and return. Only footprint/retreat removals should occur; diagnose any full reset.
3. Repeat east and west. If delivery stalls, capture diagnostics including sent/received counts, queue delay and retry state. A delayed snapshot must not erase previously ready terrain.
4. Inspect water boundaries after all available neighbouring columns arrive and after a refresh. Record persistent lines with coordinates and which neighbours are rejected, to distinguish data discontinuities from remaining rendering issues.
5. Disable preview or change worlds, confirming cleanup and normal canonical rendering. Physical wrapping remains independent when preview is off; no seamless movement is implemented.
