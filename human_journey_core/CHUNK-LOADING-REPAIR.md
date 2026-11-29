# World Wrap Stage 1 — 0.18.2 chunk-loading repair

Automated validation passed. No production or integrated-client gameplay acceptance, and no automatic installation.

## Cause

Read-only inspection matched the installed 0.18.1 JAR SHA-256 to the archived release. The Earth 1500 level name matches the crashed world. Its crash-B chunk (-682,-269), and all 24 sampled neighbours, contain valid imported terrain with `Status=liquid_carvers`, DataVersion 2860 and 24 sections. The level metadata itself is newer; that does not mean every saved chunk is FULL. Native Minecraft must upgrade/finish such chunks.

The old global FULL-only proof rejected these imports, as well as some native dependencies. Returning failed required futures makes `getChunk(..., FULL, true)` unable to fulfil vanilla's required-chunk contract. Both normal player fluid reads and Dynamic Lights block reads can consequently throw. EarthLevelMixin appearing in an audit alone was not proof; the concrete global rejection and legacy chunk data establish the failure mechanism. Both standalone crash reports were also inspected read-only. Dynamic Lights' native removeLight path makes an ordinary Level.getBlockState call; no Dynamic Lights patch is needed.

Failed proofs were removed from the cache; persistent native tickets retried the same unavailable chunks, while cancellation cleared futures. The single denied counter mixed these failures with protection activity and destination proofs. Hundreds of thousands of denials did not mean hundreds of thousands of prohibited terrain generation attempts.

## Corrected boundary contract

Inside canonical Overworld X=[-12288,12288), Z=[-6144,6144), chunk reads/status upgrades and native completion/generation follow Minecraft unchanged. No global proof gate, fake in-bounds air, failed future, or cancellation injection. Existing non-FULL imported terrain can complete through the native pipeline. **Missing in-bounds chunks also follow vanilla generation.** This is an extent protection policy, not an immutable disk-only map. If every in-bounds generation/completion must be forbidden, first converting/verifying a complete imported map is a separate prerequisite; vanilla required chunk accesses cannot safely be denied as in 0.18.1.

Outside the extent, only the native EMPTY load-provider step supplies Minecraft's EmptyLevelChunk wrapped in a read-only ImposterProtoChunk. Native holder/future/status/light/full registration and unloading continue normally. There is no Core padding cache. Padding is volatile, contains no terrain, is not a replacement file and never reads/overwrites existing outside chunks. Writes and chunk saves outside are refused. No noise/surface/feature generation runs there. Removing protection exposes any previously saved outside terrain again; nothing is deleted. Native storage may create empty files, so tests compare allocated chunk records rather than file size.

Canonical block/fluid reads are unmodified. Genuine disk corruption/I/O failures retain native handling and are diagnosed; this does not catch/suppress arbitrary exceptions. No Dynamic Lights source changes or bundled mod copies. The old 16-block inner band is removed; whole-group bounding-footprint plus one-block movement clearance remains. No north/south wrap or Xaero repetition is added.

## Configuration / safe update

Close Minecraft. Back up the separate test world. Manually replace only Core with 0.18.2; remove the previous Core JAR from that test installation to avoid duplicates. Do not change production. No save reset, datapack migration or terrain cleanup.

In `<test-world>/serverconfig/human_journey_core-world-wrap.toml`, first test both off, then protection alone:
```toml
[world_wrap]
enabled = false
log_crossings = true
arrival_inset_blocks = 0
[earth_protection]
enabled = true
```
Both enabled settings still default false on fresh configuration. Existing user values remain respected, so explicitly confirm crossing false before testing. Restart required. Physical wrapping without protection still refuses startup. This repair does not turn on crossing; Stage 1 manual acceptance comes first. Previous arrival-inset values remain valid but irrelevant with crossing off.

`/hj wrap status` and `/hj wrap diagnostics`, permission2. Status separates requested/active/crossing readiness and actual previous crossing. Diagnostics retain at most 32 samples with repeat counts: coordinates, inside/outside, native requested step/status, generation request identification, disk present/absent/error and persisted status, outside padding/write/save reasons, failed native reads and separate destination proof failures. No per-tick log spam. Native loads and padding allocations are not counted as denied gameplay loads.

## Automated and manual limits

CI uses a new flat fixture, patches only that disposable fixture to DataVersion 2860/liquid_carvers, then runs real dedicated Forge restarts, native unload/reload, required reads, actual pinned Dynamic Lights removeLight, native ServerPlayer.doTick / fluid-on-eyes, position teleports, boundary return and outside record checks. It is not a real integrated-server/network login or visual gameplay test. No production world or installed mod is executed by tooling.

Manual: in a disposable Earth copy test protectionoff first, then protectionon with wrappingoff. Revisit the crash-B coordinates (-10901.5,71.5,-4303.5), carry/move a torch for Dynamic Lights, travel/teleport repeatedly between distant existing regions, return from both map edges, wait for unloading and revisit, save/restart and repeat. Verify native block/fluid interaction and water/TAN state, no stuck loading or 400k-style retries, and no new outside chunk records. Test Nether/End and existing progression/NPC/geography/Xaero systems. Capture fresh latest.log and both diagnostic commands if anything fails. Old generated outside terrain/cache is not deleted. Keep crossing disabled and do not use production until manual acceptance.
