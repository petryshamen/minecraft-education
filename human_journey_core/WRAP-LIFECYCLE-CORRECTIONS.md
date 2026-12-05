# World Wrap Stage 1 — 0.18.4

Corrective candidate for Minecraft 1.21.8 / Forge 58.1.18. Both feature switches remain disabled by default. Existing test-world settings are respected. Never enable this in production before manual acceptance.

## Test-world configuration

Use a backed-up Earth copy. Manually update both server and all clients to 0.18.4; the new isolated wrap_transfer protocol requires both ends. Keep the existing test-world `serverconfig/human_journey_core-world-wrap.toml` with `earth_protection.enabled=true`, `world_wrap.enabled=true`, and the previously tested `arrival_inset_blocks=32`. Restart. No main datapack, progression, geography or discovery migration is required.

## CARVERS is not a memory-residency flag

The native order is CARVERS -> FEATURES -> INITIALIZE_LIGHT -> LIGHT -> SPAWN -> FULL. Imported legacy liquid_carvers can upgrade to carvers. Existing blocks do not prove FEATURES or lighting completion. Ordinary in-bounds native loading/view-distance activity can advance those statuses, save them and make nearby future wraps possible. A restart only preserves saved completion. World-level DataVersion does not certify individual chunk stages.

Wrap never promotes a status tag, decorates CARVERS data, generates replacement terrain or substitutes padding for an in-bounds destination. Insufficient stored and resident data is explicitly held. The server also rejects an all-air arrival footprint; the client must report received, non-air terrain sections. No fake terrain is rendered. Native ordinary loading remains inherited from 0.18.2 and can complete/generate in-bounds chunks; outside canonical bounds remain unsaved read-only padding. An authoritative completed-map import/preparation is required for complete unvisited coverage. Do not use incidental crossing as a map-preparation procedure.

Fresh proofs distinguish disk-native status and an actual resident FULL chunk. Resident completion is accepted as current world state, with identity rechecked before tickets are acquired; if an identity unloads during proof, a single bounded fresh disk reproof replaces all resident assumptions; a cross-attempt positive cache is not used. Changes after save/restart are tested separately. The actual crossing footprint needs loaded native entity storage and entity-ticking readiness, not merely resident FULL blocks. Tickets are centred on native entity sections, rather than every collision-margin cell. Its simulation halo is fully proven before adding temporary loading+simulation tickets. Limits are 25 centre chunks, 81 FULL halo chunks and 121 dependency chunks. Outside halo cells use the existing native padding contract; actual group collision/support footprints must remain inside Earth.

## Transfer state

All members are preflighted, moved as the original objects, then published through native movement/tracking. Mounted player reports validate player footprints; only controlling vehicle position packets initiate a mounted crossing. A passenger seat offset is never treated as the vehicle centre. Native entity streams are flushed to keep codec baselines consistent. Unchanged passengers are not redundantly ejected/remounted by a manual passenger-list packet. Survival state, equipment, inventories, UUIDs and native mount references are retained.

SYNCING is not CROSSED. While the transaction is staged, native server group movement is held. Original movement is retained for successful release. Native chunk delivery/teleport acknowledgements are followed by two bounded client observations, separated by a short stabilization interval. The client reports its actual root/player UUIDs, observed passenger graph, positions and received chunk availability; it does not echo an expected graph or move entities. Unknown/stale nonces and other-player reports cannot complete a transaction. Payloads contain at most 16 nodes and no world geography data. Client code is isolated from dedicated-server class loading.

If confirmation times out, the complete group is rolled back to the retained, revalidated source, then source confirmation is required before leases are released. ROLLING_BACK and FAILED/rolled_back diagnostics distinguish this from CROSSED. If the source became obstructed or a mod prevents complete rollback, the group is retained at a canonical server position and recipients are disconnected, or the server fails closed after an unrecoverable position-write failure. Never partially teleport or recreate one passenger. These exceptional paths are not normal gameplay acceptance.

A bounded post-crossing riding-state watch observes the same group for 60 seconds, at most 64 groups, once per 40 ticks. Legitimate server-side dismount/topology changes stop that watch. Repeated unexplained client/server mismatch, missing client terrain or a client position outside canonical Earth fails closed with a reconnect message; it does not reset game mode or survival state. Report any such message during acceptance testing.

## Diagnostics and manual acceptance

`/hj wrap status` and `/hj wrap diagnostics` remain permission level 2. Inspect stored/required stage, resident versus disk origin, lifecycle halo/entity-ticking readiness, client proof results, rollback and actual source/destination. First distinct failures are logged without ordinary per-tick spam.

1. Test both directions on foot, in flight, and with one then two boat riders. Verify the same boat UUID, passengers and cargo.
2. Immediately place/break/use blocks after CROSSED. Continue moving for at least 60 seconds so old source chunks unload. Check both clients for mount, terrain and camera consistency.
3. Cross at several separated northern/southern Z coordinates without first visiting the opposite coast. Complete stored data must load cold; genuinely incomplete data must stay held with a precise reason.
4. Repeat routes after full restart. Compare diagnostic stored/resident stages. Do not accept a success that depends on undocumented native completion.
5. Test safe failure/rollback in the copied world, repeated back-and-forth crossings, retreat/remount and reconnect. No invisible client-only movement beyond Earth should persist.
6. Verify ordinary loading, outside protection, native advancements, geography/discovery, NPC/economy and survival remain unchanged.

Automated server fixtures and packet replicas are not a real Minecraft client. No visual/gameplay acceptance or production deployment is claimed. Full mod-stack interference, latency and actual imported coverage remain manual acceptance requirements. Xaero visual wrapping and fake ocean rendering are not implemented.

Native test capacities: one rider in a chest boat with cargo; two riders in a normal boat. The fixture uses normal mounting rules, never forced over-capacity chest boats.
