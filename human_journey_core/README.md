# Human Journey Core 0.25.0 — experimental unmounted seamless traversal

Single-player walking/creative-flight prototype with canonical server storage, continuous native client presentation, bounded acknowledged handoff and safe source recovery. **Use a disposable Earth copy and an isolated profile without Xaero or renderer replacements.** Native terrain, basic block interaction and explicit test-pack activation; no vehicles, entity mirroring or production multiplayer. [Activation, contracts, limits and manual checklist](docs/SEAM-TRAVERSAL.md). No automatic installation or production enablement.

# Human Journey Core 0.24.0 — Seam Preview performance and visibility

Experimental, datapack-only visual preview; matching client/server JARs required (preview protocol 3). Adaptive bounded prefetch, immediate ACK-driven delivery within unchanged bandwidth limits, incremental section/frustum notifications and bounded support for two distance-8 footprints. Native completion concurrency and all terrain/write safeguards remain unchanged. See [measurements, limits, installation and manual checks](docs/SEAM-PERFORMANCE.md). No production enablement or automatic installation.

# Human Journey Core 0.20.3 — experimental seam terrain preview

0.20.3 retains ready aliases during transient refresh/heartbeat delays, recovers bounded missing ACKs and invalidates neighbouring meshes on snapshot replacement. Preview protocol 2 requires matching 0.20.3 client/server. The saved-FULL test route and report checker remain available. Native terrain/water aliases beyond either Earth X edge, isolated from gameplay and normal client storage. Disabled by default; requires only a separate enabled test-world preview pack alongside the valid World Wrap manifest. No custom JVM launch arguments are needed. Rendering hooks are installed at startup but remain dormant outside an active preview. **No seamless movement, alias interactions, entity mirroring or Xaero map repetition.** Read [activation, limits and manual tests](docs/SEAM-VIEW-PREVIEW.md). Existing schema 2 PHYSICAL operation is preserved when preview is off.

# Human Journey Core 0.19.1

Small activation patch: the schema 2 datapack manifest is the sole opt-in; local world trust, fingerprint and provenance checks are removed. Physical transfer, Earth Protection/reload safety and the inactive seamless foundation are preserved. See [the updated manifest and installation guide](docs/WORLD-WRAP-FOUNDATION.md). No automatic installation.

# Human Journey Core 0.19.0

Original seamless coordinate foundation and fail-closed datapack world activation. Seamless gameplay/rendering remains unavailable. **Old TOML activation no longer authorises worlds**; use the [manifest, operator trust and reload guide](docs/WORLD-WRAP-FOUNDATION.md). No automatic installation, terrain completion or production activation.

# Human Journey Core 0.18.4

World Wrap Stage 1 corrective candidate: native entity-lifecycle readiness, observed client group confirmation and whole-group rollback. Requires matching updated clients and server. No automatic installation or gameplay acceptance. See [the focused guide](WRAP-LIFECYCLE-CORRECTIONS.md).

# Human Journey Core 0.18.3

Stage 1 destination proof and native vehicle/player handoff correction. Read [configuration, diagnostics and manual tests](WRAP-TRANSFER-CORRECTIONS.md). Automated verification is distinct from integrated-client gameplay acceptance. No automatic installation or production configuration changes.

# Human Journey Core 0.18.2

Stage 1 chunk-loading repair. Read [the repair/configuration guide](CHUNK-LOADING-REPAIR.md) before testing. Not production accepted; no automatic installation or crossing enablement.

# Human Journey Core 0.18.1

See [safety corrections/configuration/manual tests](SAFETY-CORRECTIONS.md). Both physical wrap and independent protection default off. No production enablement or gameplay acceptance.

# Human Journey Core 0.18.0

Disabled-by-default physical Earth wrap prototype; [scope, safety limits, Xaero feasibility and manual tests](WORLD-WRAP.md). No visual repetition is shipped.

# Human Journey Core 0.17.0

Verified0.17.0: [Actions build45948107689](https://github.com/petryshamen/minecraft-education/actions/runs/45948107689), source `8b40d6678a3673cd28aed6018bcff50a5f66492b`.580tests pass,0failures;17no-world Forge checks including actual pinned UI Mixin transformations under headless datagen. 371prior runtime classes byte-identical; only main registration and retirement of the old dashboard entry/polling/status change existing bytecode. JAR SHA-256 `7761cc1b8ffd75ed679f25496aaab3295d0b461baf17fd1ea32aac93613eda5a`. No live Minecraft visual/gameplay test, installation or production data change.


Native advancement enhancement: normal Minecraft Advancements now supports optional datapack positions, extra visual links and Era regions while retaining native frames/tooltips/visibility/input. Old HJ Progress entry/key retired; Dashboard foundation retained dormant. [Native contract, limits and integration checklist](NATIVE-ADVANCEMENTS.md). No production progression or datapack edits.

Verified0.16.0: [Actions build45300539036](https://github.com/petryshamen/minecraft-education/actions/runs/45300539036), source `26a10502424fc0bce0cb9cc0f9249d0cf7c51976`.550tests pass (504unchanged prior+46new), zero failures;16no-world Forge checks. 337prior runtime classes byte-identical; only existing bootstrap class adds one isolated registration. Runtime SHA-256 `705bf8a2aa837fb953e5f796459acadfd7f4b741158ab36b4fbd7c6fe064649e`. No live Minecraft gameplay/visual testing, installation or production progression/data changes.


New read-only Civilization Progress graph: multiple explicit prerequisites, continuous cross-Era canvas, server-authoritative shared-score snapshots, hidden-content filtering and additive vanilla advancement/key access. No progression migration or gameplay changes. [Developer contract, schema and manual checklist](CIVILIZATION-PROGRESS.md). Example graph is a separate optional datapack, not production content.

Verified0.15.3: [Actions build44961394509](https://github.com/petryshamen/minecraft-education/actions/runs/44961394509), source `49dd222b6f7aaeb0291971fbbb627c569a6e48a6`.504tests/15no-world checks passed; only BoundaryControlLayout bytecode changed,337prior classes byte-identical. Visual/gameplay testing remains manual.


Fullscreen button correction: HJ Borders/Features are anchored at the top (y8/32), just right of centred coordinates. A compact36GUI-unit compass guard replaces the oversized pair-only reservation; collision fallback stays horizontal, never down into the map. At the screenshot-equivalent472×248GUI size the pair starts x307. Single-control legacy layout, appearance, input, modes, protocols, geography and gameplay unchanged.

Previous0.15.2 verification: [Actions build44871786464](https://github.com/petryshamen/minecraft-education/actions/runs/44871786464), source `2da36e2a0d143d3ed61b1bdc226dd85e6ce33f78`.503tests/15no-world checks passed; only BoundaryControlLayout bytecode changed,337prior classes byte-identical. Visual/gameplay testing remains manual.


Button-placement patch only: HJ Borders/Features are centred three quarters across the fullscreen map, below the coordinate strip (y64/88), with nearby right-half collision fallbacks. The extreme-edge-only placement is removed. Geography-map protocol3 and all gameplay/data/HUD behaviour remain unchanged. No config or datapack migration.

**Previous 0.15.1 verification:** [Actions build 44841342335](https://github.com/petryshamen/minecraft-education/actions/runs/44841342335), source `48caf041085bc71755efa2cb421df1dd293fc1d0`. 500 tests passed, zero failures; 15 no-world Forge checks. 329 prior runtime classes byte-identical. JAR SHA-256 `ff05f1206a753b32beb0e0cb4bbf1ae0b85ec0f87236edaad04abfac952532b6`. No Minecraft gameplay testing, installation, production-data or live-server changes.

Macro/Local geometry capacity only: schema2 **512rings /16384vertices per area**, retaining catalog quotas and indexed resolution. JSON2MiB/resource and serialized area288KiB;16KiB fragments,48KiB packets,24MiB staging unchanged. Geography-map protocol3 requires matching updated server/clients; context/discovery and Feature channels unchanged. Test-only frozen Europe review validates original coordinates, not content/coverage approval. **[Current contract, limits and Geography handoff](GEOGRAPHY-GEOMETRY.md)**. No production data, gameplay or automatic installation.

**Core0.15.0 baseline:** [GitHub Actions build 44800372832](https://github.com/petryshamen/minecraft-education/actions/runs/44800372832), source `ea34c69737ce4e8bbc92b7c0ae3a4921d2c5dd01`. 488tests passed (462retained+26new; two superseded packet-limit/button-position assertions updated), zero failures;15no-world Forge checks and exact0.14.2 same-runner reference benchmark passed. 300prior runtime classes are byte-identical, including all Map Feature/HUD classes, SavedData/discovery, water/juice/temperature/fishing and NPC economy/adapter. Runtime SHA-256 `8cda56aec9f1e1af6c2a439902a88cf25f51f9722f68f800dbc21b118f17c092`. No Minecraft gameplay testing, automatic installation, production geography or live-server changes.

Historical 0.15.0 release: Macro/Local geography schema2 adds holes/multipolygons, bounded4096vertices/128rings per area, authoritative component-indexed resolution and discovered-map fragmentation/rendering. Existing schema1, metadata, profiles and stable discovery IDs remain. **[Exact schema, quotas, architecture, protocol compatibility and Europe pilot handoff](GEOGRAPHY-GEOMETRY.md)**. Server/clients must update together for geography-map protocol2; feature/context channels unchanged. Map buttons stay on the far-right rail with no leftward fallback. No production data or automatic installation.

**Core0.14.2 baseline:** [GitHub Actions build 44783613526](https://github.com/petryshamen/minecraft-education/actions/runs/44783613526), source `d93a10f7acd02d8fd6f756adbbb33973bf93730a`. All 462 tests passed (444 retained +18new; one old quota method migrated to expanded limits), zero failures, plus14 no-world Forge checks and an identical benchmark harness against exact0.14.1 source. 316 prior runtime classes are byte-identical, including HUD/buttons/discovery/transport state/Xaero and unrelated systems. Runtime SHA-256 `89228db1e711913b99903de897821c88cffdb9ae1829710a3d561c621c0d035a`. No Minecraft gameplay testing, installation, production geography or live-server changes.

Map Feature capacity expansion only: schema-v2 **512rings /16384vertices per feature**, with unchanged global catalog quotas and schema1 limits. JSON resource2MiB, serialized feature288KiB; existing16KiB fragmentation/48KiB packet/24MiB staging caps remain. Construction-time segment BVHs improve topology pruning without weakening validation. HUD, buttons, discovery, SavedData and unrelated systems unchanged. **[Current budgets, validation, network compatibility and Geography handoff](MAP-GEOMETRY.md)**. Server and clients must update before larger features are used; protocol2 wire format is unchanged. No production geography or automatic installation.

**Core 0.14.1 baseline:** [GitHub Actions build 44653798462](https://github.com/petryshamen/minecraft-education/actions/runs/44653798462), source `c32acc0c18ac3df2915b88d2d92104c1a5fa89d8`. All 444 tests passed (424 retained +20new), zero failures, and14 no-world Forge checks passed. 323 prior runtime classes are byte-identical; only GeographyHud and BoundaryControlLayout changed, plus the new pure FeatureLocationHud resolver. Runtime SHA-256 `86e50b3c2463d1ba7db058e972d81d8b5373cf37f1f44c19c2670058ea4bcb02`. No Minecraft gameplay testing, automatic installation, production datapack or live-server change.

Discovered Map Features now provide the physical-location HUD primary line, with current Local (otherwise Macro) as secondary. Exact polygon/multipolygon containment respects holes and existing priorities. Rivers use a fixed **2-block horizontal location tolerance**, independent of discovery radius and map zoom. No matching feature preserves the previous HUD exactly. Uses only the already synchronized discovered-only mirror, independent of fullscreen HJ Features Hover/All/Off or drawing enabled; no new protocol, server resolution or discovery changes.

The two fullscreen HJ buttons prefer the right edge **below the reserved compass**, clearing the top coordinate strip. At 1000x600 GUI size they move from x762/y8,32 to x874/y108,132 (112 GUI pixels right); sizes/click handling/mode persistence are unchanged. Existing collision-free fallback handles occupied native widgets; very small/fully occupied screens may hide controls as before. Actual coordinate readability at your GUI scale remains a manual check.

Manual acceptance (no Minecraft gameplay testing performed):

1. Stand in the discovered Sea of Japan at the tested Japan position: `Sea of Japan` / `East Asia`.
2. Move into an excluded island hole, including its edge: sea disappears and normal Local/Macro returns (unless another valid feature independently contains it).
3. Enter discovered Korea Strait: configured higher-priority `Korea Strait` replaces the broader sea.
4. Move outside known features: exact previous Local/Macro or hidden HUD remains.
5. Near a discovered river: label within 2 horizontal blocks, normal geography outside; discovery radius is irrelevant. HJ Features Off must not change this location HUD.
6. Open the fullscreen map: verify both buttons clear coordinates and compass, still cycle modes, and remain clickable after resizing/UI-scale changes.

Limitations: the HUD represents configured X/Z geometry, not actual water blocks/Y/terrain. Existing direct-river precedence and equal-priority ambiguity (fallback geography) are retained. An undiscovered/removed/not-yet-synchronized feature cannot display. No schema/config migration or new datapack is required; existing labels and geometry are used. Existing HUD offsets/scale/opacity/fonts/colours are unchanged. Optional exact Xaero1.39.13 gate remains; location HUD itself does not depend on Xaero.


**Core 0.14.0 baseline:** [GitHub Actions build 44214582660](https://github.com/petryshamen/minecraft-education/actions/runs/44214582660), source `44d2b5dedacf258024e0de20ed2054b780e6472e`. All 424 tests passed (384 prior tests byte-identical + 40 new), zero failures; all fourteen no-world Forge checks passed. 288 prior runtime classes are byte-identical, including geography/HUD/controls, feature SavedData, NPC/economy and unrelated gameplay. Existing changes are confined to feature geometry/index/catalog/discovery/transport/diagnostics and the Xaero feature renderer. Runtime SHA-256 `39ac922532501161bdbcbd614aeb8e8a76bb6fe88d08f3010e2dc71378b1067c`. No Minecraft gameplay testing, installation, production pilot/main-datapack or live-server change.

Map Feature geometry schema v2: island holes and disconnected polygon parts, stable discovery IDs, part-aware hover/rendering and bounded fragmented feature transport. **[Exact v2 schema, migration, budgets and manual checklist](MAP-GEOMETRY.md)**. Schema1 JSON and SavedData remain valid. Update server/clients together for feature protocol2; Macro/Local protocol stays1. No production pilot edits or automatic installation.

**Core 0.13.0 baseline:** [GitHub Actions build 43654163293](https://github.com/petryshamen/minecraft-education/actions/runs/43654163293), source `cf07119d2bb7b44044a4ce286bdbe5a3711b37f2`. All 384 tests passed (330 retained + 54 new), zero failures; all thirteen no-world Forge checks passed. 265 existing class files are byte-identical to0.12.0; nine changed old files are confined to bootstrap/client config/map presentation/diagnostics. Existing Macro/Local transport, discovery, resolver, NPC/economy and unrelated gameplay classes remain unchanged. Runtime SHA-256 `018ea3536f265eb7a644654dc93bbc3095da37c5d1cbde0e89a8a63abff3caa9`. No Minecraft gameplay testing, automatic installation, production datapack or live-server modification.

Independent discoverable water Map Features (polygon/polyline), separate shared SavedData/private transport, near-cursor feature hover and independent Hover/All/Off controls. Shared dual map controls reserve compass space. **[Feature schema, integration contract, commands and manual checklist](MAP-FEATURES.md)**. No production catalog or geography-context/economy changes; manual installation only.

**Core 0.12.0 baseline:** [GitHub Actions build 43621360320](https://github.com/petryshamen/minecraft-education/actions/runs/43621360320), source `63c43b90af0ed659813efef074691774c8b9c170`. All 330 tests passed (296 retained + 34 new), zero failures; all twelve no-world Forge checks passed. 253 existing runtime classes are byte-identical to 0.11.0; eight changed class files are confined to presentation/configuration, shared hover selection and client diagnostics. Map protocol/transport/server sync/discovery state and all unrelated gameplay classes are unchanged. Runtime SHA-256 `cd6f282030c15b9a86191d715617b027337b918e3a06cb8da584cd6fb9215631`. No gameplay testing, automatic installation, live-server or production datapack modification.

Hover-first Xaero geography presentation: Hover / Locals / All / Off, shared tooltip/highlight selection, distinct Local/Macro styling and a compact persistent client map control. **[Map configuration, migration, architecture and manual checklist](WORLD-MAP.md)**. Core 0.11.0 discovery/network protocol, HUD and unrelated mechanics remain unchanged; no production datapack migration. Manual installation only.

**Core 0.11.0 baseline:** [GitHub Actions build 43557161882](https://github.com/petryshamen/minecraft-education/actions/runs/43557161882), source `e9b2150633ac9575f3eef1b82bf1e115855b8b90`. All 296 tests passed (256 existing + 40 new), zero failures; all twelve no-world Forge checks passed. 217 existing runtime classes are byte-identical to 0.10.0; six changed class files are limited to geography bootstrap, transport integration, diagnostics and client config. All old tests, examples, schemas and existing packaged data/assets are unchanged. Runtime SHA-256 `ee96bf39d8e675300e300b2478b9caee35ebe0a1045fbcc83c04082734908519`. No Minecraft gameplay testing, automatic installation, live-server or main-datapack modification.

Optional Xaero World Map **1.39.13** integration: discovered Local outlines and Local/Macro hover, backed by bounded atomic discovered-only geometry synchronisation. No Xaero server dependency; HUD, shared discovery and other mechanics remain independent. **[Architecture, exact dependency/hook evidence, configuration, diagnostics and manual checklist](WORLD-MAP.md)**. Install manually on server and participating clients. No production datapack migration or gameplay testing.


**Core 0.10.0 build verified:** [GitHub Actions run 43528787371](https://github.com/petryshamen/minecraft-education/actions/runs/43528787371), source `da4417d46b2fd500801e8100c40d496c330a05bd`. All 256 tests passed (221 prior tests retained/migrated + 35 new), zero failures; all eleven no-world Forge checks passed. Exact-unit planning/removal tests include normal/repeated takes, native quick-craft recipe clearing, split/tag/shifted grids, v1 defaults and custom bottle/canteen source/healing/persistence. Native data checks exercise registered six-tier canteens, shared item/model name/codecs, v2 recipes and bounded resource accounting. 201 existing classes are byte-identical to Core 0.9.0; existing class changes are confined to juice integration. Runtime SHA-256: `ca7324d31ff86d377dddddaf8b57a941438e26169ff1fa4ef404a4a3d6fa40be`. No Minecraft gameplay, automatic installation, main-datapack change or live-server deployment.

Juice schema v2 adds separate bottle/canteen ingredient-unit costs and one reusable custom juice bottle. V1 remains loadable with native mode and one-unit costs. **[Current juice reference, migration and checklist](JUICE.md)**. No production juice definitions, ingredient prices or Carrot behaviour profile are supplied. Manual installation only.


**Core 0.9.0 baseline:** [GitHub Actions run 43347893280](https://github.com/petryshamen/minecraft-education/actions/runs/43347893280), source `76967a2c2f77805a9cf9c9a7ab51224ee0dc5c39`. All 221 tests passed (179 existing + 42 new), zero failures; all ten no-world Forge checks passed. Native checks cover six TAN canteen tiers, seven native JuiceItem registrations, dynamic recipe JSON/network codecs, item NBT/component persistence and depletion. Tests execute TAN's real thirst/hydration/effect handler on mocked player dependencies; no gameplay world/player was constructed. 183 existing classes are byte-identical to Core 0.8.1, including NPC/economy, geography/discovery/HUD, fishing, temperature and unmodified water mechanics. Five existing class files change only for bootstrap and marked-juice guards, including WaterContainers' generated switch helper. Runtime SHA-256: `6135de5fdaaf75624ab045dba7263a331790359eb80e42c60f08b0019e39b721`. No automatic installation or live-server/main-datapack modification.

Reloadable juice canteens and configured bottled-juice healing. **[Juice schema, native TAN integration, Developer setup and manual checklist](JUICE.md)**. No production juice catalog/ingredients are bundled. Core 0.8.1 HUD defaults and all existing systems are retained. Manual installation only.


**Core 0.8.1 baseline:** [GitHub Actions run 43343851204](https://github.com/petryshamen/minecraft-education/actions/runs/43343851204), source `8e1d148007abffd3bd4fb91dfeabbf56100cd381`. All 179 tests passed (174 existing plus five config-default/correction/range tests), with zero failures; all nine no-world Forge checks passed. Only GeographyClientConfig.class differs from the prior runtime classes; rendering, discovery and other systems are byte-identical. Forge's actual correction path preserves valid custom values and fills only missing/invalid settings. Runtime SHA-256: `5306950b4f296d63af7dbba8e87690c483cd9c83d27d192e4dd295fc2126e484`. No gameplay testing or automatic installation.

Core 0.8.1 changes only geography HUD defaults: enabled=true, X=85, Y=10, scale=0.8, opacity=0.35. Existing custom configs and all ranges are retained; no config migration or rendering/discovery change. Manual installation only. The 0.8.0 build evidence below documents the unchanged geography implementation.


**Core 0.8.0 baseline build:** [GitHub Actions run 43119081927](https://github.com/petryshamen/minecraft-education/actions/runs/43119081927), source `4260cd2d84c335662ac820c5bfbf2f03facada6b`. All 174 tests passed (all 144 existing + 30 new geography/discovery tests), with zero failures. All nine no-world Forge checks passed, including native compressed SavedData NBT and context/discovery packet codec round trips. 155 existing classes are byte-identical to Core 0.7.1, including economy/families/payment diversity/safe wandering/fishing/water/temperature; only Core bootstrap and additive NpcGeography parsing changed. Root pack.mcmeta format 64 and Java 21 metadata are verified. Runtime SHA-256: `cbe47eb6f84f6175d8757fe4e120b3758e9626402ddd3b2ed092b168f08aff08`. No world/player/NPC was created, no Minecraft gameplay testing, installation or deployment was performed.

Geography HUD and persistent civilisation-wide exploration. **[Geography architecture, commands, client settings and manual checklist](GEOGRAPHY.md)**. Install the runtime JAR manually on both server and participating clients. No Xaero dependency, production geography rewrite or main-datapack change is needed. Existing NPC/economy, safe wandering, fishing, temperature and water integrations remain unchanged.

The server resolves context using the existing datapack geography and production participant tags. Students discover stable macro/local IDs for everyone; teachers can view the same HUD but never contribute through movement. No Minecraft gameplay testing or automatic deployment is performed.

Data-driven NPC economy engine: commodity/family/profile schemas, deterministic value barter, native stack limits, frozen family payments, spawn-time persisted offers, native XP and bounded generic movement. **[Economy integration, schema reference, limitations and checklist](ECONOMY.md)**. Core supplies no production prices/catalogs or real regional mappings. The separate economy pack is synthetic test-only. Existing progression, story/WE CAN STAY, NPC context, fishing, temperature and water systems remain intact.


Optional fishing timing policy: the separate `HumanJourney-Fishing-0.6.1.zip` configures a 20–60s base wait and 5s/level Lure reduction. Missing policy preserves vanilla behavior. **[Fishing installation, JSON reference, exact timing semantics and manual checklist](FISHING.md)**. Existing NPC/water/temperature content and dependencies are unchanged.


Spawn-time NPC context: `/hj npc spawn hunter` and `/hj npc spawn fisher` resolve a datapack-defined era, optional geography and optional Serene Seasons before passing the composed template to the unchanged Easy NPC 6.5.2 adapter. Permission level 2 required. Generic economic role names; static/story templates remain compatible. No automatic refresh or stock-persistence replacement.

**[NPC installation, complete context reference and manual checklist](NPC.md)** · [Static/story format](NPC-STATIC.md) · [Changelog](CHANGELOG.md).

Install `human_journey_core-0.10.0.jar` and the separate `HumanJourney-NPC-Integration-0.6.0.zip` manually in a test world. Keep the real Human Journey 0.3.15 progression and existing temperature/water settings unchanged. The integration pack needs no geographic database and writes no scores. Era 1 is recognized but has no demo economic roles. `/hj npc context` diagnoses era/season/geography; `/hj npc status` reports load outcomes.

Schemas: [era resolver](docs/npc-context.schema.json), [archetypes](docs/npc-archetype.schema.json), [geography](docs/npc-geography.schema.json), [unchanged static templates](docs/npc-template.schema.json). Core 0.5 temperature/water/audio and native adapter behavior are preserved. No Minecraft gameplay testing or automatic deployment.

## Compatibility patch 0.4.1

- Added `classification.ocean_connection_radius` (integer 0â€“16, default/example 16; 0 disables the connected-water extension). Existing water packs remain valid; all earlier balance values and the Caspian polygon remain unchanged.
- The fallback classifies otherwise NORMAL water as SALT when face-connected WATER fluid reaches a direct configured ocean/salt biome tag within that many water steps. It searches in all six directions, including flowing/waterlogged water; diagonal contact and proximity across dry land are insufficient. Explicit geographic NORMAL/DIRTY/PURIFIED/SALT overrides, TAN DIRTY/PURIFIED and direct salt-tag classifications win before any search. Geographic salt polygons do not become new ocean seeds or expand into neighbors.
- Search only examines loaded chunks and never generates/loads chunks. Radius is path length, not straight-line proximity. At radius 16 a fully wet search checks at most 6,017 positions. A per-level LRU holds at most 256 origin results for fewer than 20 ticks; water/biome/chunk changes may take up to one second to refresh. Any water-policy reload outcome invalidates this cache immediately; server shutdown clears it. There is no persistent quality cache on items, so collected salt still uses its saved marker.
- Purifier intakes, container filling, hand drinking and `/hjcore water` share this classifier. No purifier/treatment/temperature algorithms were changed.
- Fixed the bottle audio delivery: Core 0.4 called `Player.playSound` server-side, which excludes that player. The isolated TAN DrinkItem hook now sends a direct Level broadcast with no excluded listener, so the drinker and nearby players receive one sound per use tick cadence. It stays server-only, skips Consumable-bearing/silent items, has no final-tick sound and does not target vanilla items or TAN canteens. Structural bytecode checks verify the old excluded-player argument and the new null argument. Audibility remains a manual gameplay check.

**Manual patch checklist:** (1) Beach-biome water connected to ocean within 16 steps should show SALT with `/hjcore water` and reject purifier filling. (2) A coastal lake separated by land stays NORMAL; opening a water connection makes it SALT after the cache refresh, closing it restores NORMAL after refresh. (3) Reload radius 0/4/16 and verify the boundary; invalid 17/negative/fractional values retain the last valid policy. (4) Listen as drinker and nearby observer to TAN bottles/juices; compare vanilla Water Bottle/canteen, including interrupted drinks and finish, for duplicates. (5) Recheck Caspian, swamp/mangrove, stored salt canteens, partial-canteen filtering/boiling, purifier capacity, Rain Collector and temperature cooling.



Adds persistent Salt Water, geographic classification, instant filter-capacity Water Purifier filling and TAN bottle/juice sound compatibility, retaining data-driven treatment and state-preserving canteens for Minecraft 1.21.8 / Forge 58.1.18 / TAN 21.8.0.2. The temperature integration below is unchanged.

**Water setup, JSON schema, controls, compatibility migration and tests: [WATER.md](WATER.md).** Install the companion water datapack above the old Human Journey pack to neutralize its obsolete blanket potion-to-dirty conversion. Keep existing temperature balance settings.

## Install manually

Stop the test server/client, back up the world and replace the old Core JAR with `human_journey_core-0.10.0.jar` in the test profiles/server. Keep exactly one Core version. Teacher and students should use the same Core/TAN dependency stack. Nothing in this project installs into Minecraft or edits live mods, worlds or the Human Journey progression datapack automatically.

## Debug command

```text
/hjcore status
/hjcore status <player>
/hjcore water
```

Permission level **2** required. The first form reports the executing player; server console should use the second form. Output includes Core version, dimension, actual TAN temperature and target, thirst, hydration, exhaustion, hyperthermia exposure/threshold, Climate Clemency, active policy source/revision/reload result and all effective balance values. It only reads state. Teacher/Student tags do not bypass the admin permission check.

## Datapack balance

Place the JSON at exactly:

```text
<datapack>/data/human_journey/core/temperature.json
```

The external `example-datapack/` directory is a minimal optional datapack for this API. Its `pack.mcmeta` uses **data pack format 81** for 1.21.8. The Core JAR's root `pack.mcmeta` remains **resource pack format 64**. The example JSON is deliberately NOT embedded under the JAR's data directory, so missing external data really uses the compatibility fallback.

Either copy only `data/human_journey/core/temperature.json` into the Human Journey datapack, or install the standalone example pack in a TEST world's datapacks directory manually. The example reproduces the existing default balance. If your server TOML has custom values, copy those into the JSON before enabling the example pack. Existing world progress, advancement/function IDs and NPC data are not changed.

```json
{
  "schema_version": 1,
  "thirst": {
    "warm_exhaustion_per_second": 0.10,
    "hot_exhaustion_per_second": 0.50,
    "nether_hot_exhaustion_per_second": 0.50
  },
  "overworld": {
    "hyperthermia_damage": false,
    "heat_damage_interval_ticks": 40,
    "heat_damage_amount": 1.0
  },
  "nether": {
    "hyperthermia_damage": true,
    "heat_damage_interval_ticks": 40,
    "heat_damage_amount": 1.0,
    "remove_climate_clemency": false
  },
  "water": {
    "heat_relief_ticks_per_tick": 20,
    "cooling_interval_ticks": 10
  }
}
```

Change JSON and run **`/reload`**. Use `/hjcore status` afterward to confirm the source, revision, effective numbers and `last reload=OK`. Players do not need another JAR or reconnect for a successful balance reload. Changes to these numbers/policies normally require only a datapack update; new engine capabilities/schema extensions can still require a Core update.

### Field rules and units

| Field | Meaning / accepted range |
| --- | --- |
| `schema_version` | 1; may be omitted |
| `thirst.warm_exhaustion_per_second` | Extra TAN exhaustion/sec at WARM in Overworld and Nether; 0Ã¢â‚¬â€œ20 |
| `thirst.hot_exhaustion_per_second` | Extra exhaustion/sec at HOT; 0Ã¢â‚¬â€œ20 |
| `thirst.nether_hot_exhaustion_per_second` | Independent HOT rate for Nether; 0Ã¢â‚¬â€œ20; inherits supplied HOT if omitted |
| `overworld.hyperthermia_damage` | Enable Overworld heat health damage; boolean |
| `nether.hyperthermia_damage` | Enable Nether heat health damage; boolean |
| `overworld/nether.heat_damage_interval_ticks` | Independent interval for each dimension; integer 20Ã¢â‚¬â€œ72000 |
| `overworld/nether.heat_damage_amount` | Damage health points per scheduled hit; 0Ã¢â‚¬â€œ20 (2 points = 1 heart) |
| `nether.remove_climate_clemency` | Remove TAN Climate Clemency in Nether from active Survival/Adventure players; boolean |
| `water.heat_relief_ticks_per_tick` | Net heat exposure relief in Overworld water; integer 0Ã¢â‚¬â€œ140 |
| `water.cooling_interval_ticks` | Body-temperature step interval; integer 1Ã¢â‚¬â€œ200 |

Rates assume 20 game ticks/sec. Extra exhaustion is not a direct decrement of thirst icons: TAN still processes hydration/exhaustion normally. Zero rates disable only Core's extra costs. Heat damage retains normal Minecraft protection and invulnerability; the minimum 20-tick interval avoids promising damage through hurt immunity. Core uses TAN's full-hyperthermia condition, suppresses native TAN hyperthermia pulses in Overworld/Nether and schedules only one matching TAN damage-type pulse per configured interval. Default Nether timing remains 40 ticks, 1 health point. Intervals follow `player.tickCount`, with no persistent damage counters.

Climate Clemency removal defaults to **false**. Enabling it removes the actual effect; switching it off does not recreate an already removed potion effect. No temperature is artificially forced to HOT. The command reports the real TAN level/effect.

### Water behavior preserved

The existing pre-player-tick exposure reduction and post-server-tick net relief/temperature stepping are preserved. Default relief is **20**, step interval **10**. HOT Ã¢â€ â€™ WARM Ã¢â€ â€™ NEUTRAL remains the cooling path. Core never warms COLD/ICY, never pushes below NEUTRAL, and does not change cold targets, wetness, dehydration, drinks, fire/lava damage or other dimensions. Ordinary TAN cooling into cold remains possible. Overworld water still protects from direct heat damage while Core water relief is enabled. Relief **0** disables every additional Core water adjustment/protection; TAN's own water behavior continues.

### Precedence, fallback and errors

- The highest-priority enabled datapack supplying the exact JSON path wins as one file; fields are not merged between multiple packs.
- Present JSON fields override the old `<world>/serverconfig/human_journey_core-server.toml` settings. Missing fields inherit those settings; fields without a legacy equivalent use compatibility defaults (40-tick damage, amount 1, no Nether Clemency removal).
- Missing/disabled/deleted JSON resets to the existing server config/defaults on the next reload. It does not leave stale overrides behind. Without a pack, the old water settings remain effective.
- Wrong types, unknown fields, unsupported schema and out-of-range numbers reject the entire new policy. The last valid policy remains active. On first load, fallback remains active. `/hjcore status` shows `REJECTED` and the server log explains the error. Vanilla `/reload` may report success even when this custom policy was rejected; inspect status.
- Publication is one immutable policy snapshot. Server shutdown clears policy state so another singleplayer world cannot inherit the previous world's overrides.
- Keep using the existing TOML only as a compatibility fallback. JSON is the intended normal balance interface. Editing fallback TOML still follows Forge's restart requirements.

## Build and validation

Use JDK 21. Windows: `./build.ps1 -JavaHome 'C:\path\to\jdk-21'`. Linux/macOS: `chmod +x gradlew` then `./gradlew --no-daemon test build`. The included wrapper is Gradle 9.3.1; ForgeGradle is pinned to 7.0.3. Expected runtime output: `build/libs/human_journey_core-0.10.0.jar` (the `-sources.jar` is not an installable mod).

Repository workflow: `.github/workflows/human-journey-core.yml` runs from the `human_journey_core` folder on Core pushes or manual dispatch. `check/build` verifies root resource-pack metadata in the actual JAR. Unit tests cover strict policy validation, sparse fallback, independent Nether rate, damage intervals, disabled damage, reload replacement/removal, invalid reload retention and the existing water/cold policy invariants.

## Manual acceptance checks

1. Start a dedicated TEST server and matching client. Check `/hjcore status` on yourself and another player (console included), permission rejection for non-admin students and correct live TAN values.
2. With no policy JSON, compare water cooling to 0.1.1, including any custom TOML values. Test entering/exiting water, HOTÃ¢â€ â€™WARMÃ¢â€ â€™NEUTRAL, COLD/ICY, death/respawn and dimension changes.
3. Enable the example policy, `/reload`, confirm source/revision. Change only thirst rates (including independent Nether HOT), reload and check effective values and timed exhaustion.
4. Change water numbers in JSON, reload and verify; restore **20/10** for the established default behavior. Relief=0 should leave only TAN's native water behavior.
5. Test fully hyperthermic Overworld/Nether players at 20/40/100-tick intervals with normal thirst to isolate heat damage. Confirm no double hits; disabled dimension damage must protect only against heat. Recheck dehydration and fire/cold behavior.
6. Set `remove_climate_clemency` true/false, reload and test the effect in Nether versus Overworld. Creative/Spectator stay exempt from active Core mechanics.
7. Try malformed JSON, wrong types and invalid bounds; confirm `REJECTED`, previous values retained, and useful log output. Correct it and reload; then delete/disable the JSON and confirm fallback is restored.
8. If multiple packs define the path, change their order and confirm the winning pack name. Restart/switch worlds to check no stale overrides. Repeat Survival checks for Teacher and Student; progression tags do not alter these mechanics.

Source/API evidence and previous build history remain in `docs/API-EVIDENCE.md`. Old release JARs are preserved under `releases/original/`. No Minecraft files are modified automatically.
