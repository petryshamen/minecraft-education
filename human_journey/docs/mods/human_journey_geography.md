# Human Journey NPC geography

## Current release — Southern Plains & Patagonia Local Geometry, 0.5.32

55 exact schema-v2 resources in `npc_geography/america_patagonia_refined/` replace `southern_plains_patagonia_locals.json` and its Falkland/Malvinas, South Georgia and South Sandwich aggregate files. Global totals remain 39 Macros / 1,549 Locals across 1,538 resources. IDs, metadata, profiles, priorities, labels, parents, dimensions and discovery identities are unchanged. All prior geometry, 435 Water Features and unrelated gameplay resources remain byte-identical. Attribution: `PATAGONIA_LOCAL_GEOMETRY_SOURCES.md` and `licenses/patagonia_local/` in the ZIP.

Installed Core 0.18.2 accepts all 10,545 supplied Patagonia fixtures: 10,204 covered land-grid samples remain, with zero sampled losses/errors. Prior Americas regressions exercise 93,846 fixtures and preserve all 91,300 protected matches. Dry-land coverage remains approximately 100% on the supplied source mask; approximately 0.00066 blocks² of source/numerical slivers remain. This does not establish Minecraft terrain coverage. One source-extent and one parent-interface concern remain deferred; no candidate correction, reparenting or discovery reset. The supplied README says 89 records, but the migration, actual files and stable IDs correctly contain 55.

Manual acceptance: Pantanal/Chaco/Ibera, Parana delta/Pampas, La Plata and Mar Chiquita water exclusions, Valdes/Chubut/Patagonian steppe, Tierra del Fuego and subantarctic islands. Reference coordinates are diagnostic samples, not guaranteed island land; compare actual terrain and Local/Water Feature hover separately. Check NPC names, Student discovery, Teacher non-discovery, reload and saved discoveries. Developer did not perform Minecraft gameplay tests.

## Historical release — Amazonia & Brazil Local Geometry, 0.5.31

89 exact schema-v2 resources in `npc_geography/america_amazon_brazil_refined/` replace six Amazonia/Orinoco/Guiana and Brazilian Highlands/East aggregate files, including coastal and offshore splits. The 39 Amazonian and 50 Brazilian records retain all IDs, metadata, priorities, profiles, parents, labels, dimensions and discovery identities. Global totals remain 39 Macros / 1,549 Locals across 1,487 resources. All prior refinements, including the 84 Mesoamerica/Andes files, 435 Water Features and unrelated gameplay/UI source remain byte-identical. Attribution: `AMAZON_BRAZIL_LOCAL_GEOMETRY_SOURCES.md` and `licenses/amazon_brazil_local/` in the ZIP.

Installed Core 0.18.1 reproduces all 29,625 supplied current-0.5.30 baseline/result pairs: 28,930 covered land-grid samples before/after, zero sampled losses/errors. Prior Americas regressions exercise 64,221 fixtures and preserve all 61,849 protected matches. Dry-land coverage remains approximately 100% on the supplied source mask; independently measured source/numerical sliver loss is approximately 0.000015 blocks². This does not prove actual Minecraft terrain coverage. No candidate corrections, reparenting or discovery reset.

Rocas Atoll keeps its existing geometry because the source mask lacks usable dry land in its parent; inspect actual terrain/imagery manually rather than treating this record as newly source-verified. Four named-source extent and two parent-interface concerns remain separate design work. Small shore/lake contours can be approximate; named Water Features remain independent and unchanged.

Manual acceptance: Llanos/Orinoco delta, Guiana/Rupununi, Amazon/Rio Negro/Marajo, Acre/Beni/Tapajos, Cerrado/Caatinga, Brazilian ranges and Atlantic coast, Fernando de Noronha/Rocas and offshore Saint Peter-Paul/Trindade/Martim Vaz. Reference coordinates are diagnostic samples, not guaranteed island land; compare actual dry land, coast and lake water. Check Local/Water Feature hover separately, NPC naming, Student discovery, Teacher non-discovery, reload and saved discoveries. No Minecraft gameplay or terrain testing performed.

## Historical release — Mesoamerica & Andes Local Geometry, 0.5.30

84 exact schema-v2 resources in `npc_geography/america_meso_andes_refined/` replace `mesoamerica_caribbean_locals.json`, `andes_pacific_west_locals.json` and `andes_pacific_west_offshore_locals.json`. The 42 Mesoamerica/Caribbean and 42 Andes/Pacific West records retain IDs, metadata, priorities, profiles, parents, labels, dimensions and discovery identities. Global totals remain 39 Macros / 1,549 Locals across 1,404 geography resources. All prior refinements, 435 Water Features and unrelated gameplay/UI source remain byte-identical. Attribution: `MESO_ANDES_LOCAL_GEOMETRY_SOURCES.md` and `licenses/meso_andes_local/` in the ZIP.

Installed Core 0.18.1 reproduces all 17,756 supplied baseline/result pairs: 15,646 covered land-grid samples before/after with zero sampled losses/errors. North America regressions exercise 46,465 fixtures and preserve all 44,476 protected matches. Dry-land coverage stays approximately 100% on the supplied source mask, with approximately 0.00022 blocks² of numerical/source sliver loss; this does not prove actual Minecraft terrain coverage. No candidate corrections, reparenting or discovery reset.

Backgrounds remain within 512 rings / 16,384 vertices (largest candidate 15,142 vertices); coast/lake contours can be approximate where capacity requires simplification. Eight named-source extent concerns remain separate design work. Named Water Features are unchanged and independent of Local polygons.

Manual acceptance: Mexican Plateau/Yucatan/Central America, Caribbean islands, Colombia/Ecuador, Galapagos and Pacific islands, Peru/Titicaca/Altiplano, Chile/Chiloe and Patagonian fjords. Treat the supplied reference coordinates as diagnostic samples rather than guaranteed island land; compare actual dry land, coast and lake water separately. Check Local/Water Feature hover independently, NPC naming, Student discovery, Teacher non-discovery, reload and saved discoveries. No Minecraft gameplay or terrain testing performed.

## Historical release — Western & Central/Eastern North America Local Geometry, 0.5.29

84 exact schema-v2 resources in `npc_geography/america_west_central_east_refined/` replace `western_north_america_locals.json`, `western_north_america_dateline_east_locals.json`, `western_north_america_mackenzie_locals.json` and `central_eastern_north_america_locals.json`. The 42 Western and 42 Central/Eastern records retain all IDs, metadata, parents, priorities, profiles, labels, dimensions and discovery identities. Global totals remain 39 Macros / 1,549 Locals across 1,323 resources. Prior Arctic/Boreal geometry, all other refinements, 435 Water Features and unrelated gameplay/UI files remain byte-identical. Attribution: `WEST_CENTRAL_EAST_LOCAL_GEOMETRY_SOURCES.md` and `licenses/west_central_east_local/` in the ZIP.

Installed Core 0.18.1 reproduces all 17,493 supplied current-catalogue baseline/result pairs with zero errors/lost land samples; 14,821 covered land-grid samples remain. Prior Arctic/Boreal regression exercises 28,972 fixtures and preserves all 27,838 protected matches. Dry-land coverage remains approximately 100% on the supplied source mask; this does not establish actual Minecraft terrain coverage. No candidate corrections, reparenting or discovery reset.

Backgrounds remain within 512 rings / 16,384 vertices (largest candidate 16,000 vertices); small coastal/lake contours can be approximate where capacity requires simplification. Two source-extent and two parent-interface concerns remain separate design work. Named Water Features stay unchanged and independent of Local polygons.

Manual acceptance: Alaska/Aleutians on both dateline sides, Vancouver Island/Rockies, Cascades/Sierra Nevada, western deserts, Prairies/Great Plains, Great Lakes shore versus water, Appalachians/Mississippi Delta, Florida/Keys and Nova Scotia. Some supplied island reference coordinates lie offshore; the Florida control falls inside the source lake mask. Check actual dry land and lake shores separately. Compare Local and Water Feature hover independently; confirm NPC naming, Student discovery, Teacher non-discovery, reload and existing saved discovery. No Minecraft gameplay or terrain testing performed.

## Historical release — Arctic & Boreal North America Local Geometry, 0.5.28

81 exact schema-v2 resources in `npc_geography/america_arctic_boreal_refined/` replace `arctic_america_greenland_locals.json` and `boreal_north_america_locals.json` (36 Arctic America/Greenland, 45 Boreal). Global totals remain 39 Macros / 1,549 Locals across 1,243 geography resources. Metadata, IDs, profiles, priorities, labels, parents, dimensions and discovery identities remain unchanged. All prior refinements, 435 Water Features and unrelated gameplay/UI source are preserved byte-for-byte. Attribution: `ARCTIC_BOREAL_LOCAL_GEOMETRY_SOURCES.md` and `licenses/arctic_boreal_local/` in the ZIP.

Validated with installed Core 0.18.1 (SHA256 `1936b5d0af0f77d9ca81d6ed45fc32c75e56a3915a74c8b562c9c273b2defc6b`); geography parser classes match the candidate Core 0.18.0 dependency. All 28,972 supplied baseline/result pairs reproduce exactly; land-grid coverage remains 25,344 with zero sampled losses/errors. This release improves boundaries and standing-water exclusions, not aggregate dry-land coverage. The handoff source mask reports 100% dry-land coverage before and after; this is not proof of Minecraft terrain coverage.

Both existing background Locals consume the full 512-ring budget. Arctic/Boreal fallback shorelines use conservative 2.5/1-block simplification, omitting some small lake holes to remain within Core capacity; remaining water overlap is an accepted source limitation. Named lake/bay Water Features remain independent and unchanged. Four source-extent and two parent-interface review flags are deferred without changing IDs/parents or the exact candidate.

Manual acceptance: Brooks Range/Mackenzie Delta, Arctic islands, Baffin and Greenland ice/fjords, Great Bear/Great Slave lake shores and water holes, Hudson/James Bay, Canadian Shield, Labrador/Newfoundland. Check Local and Water Feature hover separately, NPC naming, Student discovery, Teacher non-discovery, reload and saved discoveries. No Minecraft startup/gameplay tests; no discovery reset required.

## Historical release — Southeast Asia & Oceania Local Geometry, 0.5.27

Core 0.18.0 / Minecraft 1.21.8 / Forge 58.1.18. 233 exact schema-v2 per-area resources in `npc_geography/asia_oceania_refined/` replace `southeast_asia_locals.json`, `oceania_locals.json` and `oceania_dateline_west_locals.json`. Global totals remain 39 Macros / 1,549 Locals across 1,164 resources. IDs, profiles, priorities, parents, labels, dimensions and discoveries are unchanged. All prior refinements, 435 Water Features and unrelated gameplay/UI source remain byte-identical. Attribution: `ASIA_OCEANIA_LOCAL_GEOMETRY_SOURCES.md` and `licenses/asia_oceania_local/` in the ZIP.

Offline Core validation reproduces all 39,584 supplied baseline/result pairs: 35,035 -> 36,916 covered land-grid samples (+1,881, zero sampled losses/errors). Target dry-land coverage rises 94.08982% -> 99.18137%; exact sliver losses independently measured at approximately 0.24 blocks². Residual coastal/island gaps and the Pilbara/Hamersley named-source extent concern remain separate design work. No corrections, new IDs or reparenting were introduced.

Manual terrain acceptance remains pending: Mekong/Irrawaddy deltas, Indonesia/Philippines/Timor, New Guinea, Australia coast/interior/Tasmania, both New Zealand islands and Pacific islands on both dateline sides. Some supplied Fiji/Samoa reference points are offshore and correctly resolve none; test actual dry land. Check Local and Water Feature hover independently, NPC naming, Student discovery, Teacher non-discovery, reload and saved discoveries. No Minecraft startup/gameplay testing; no reset required.

## Historical release — South & East Asia Local Geometry, 0.5.26

Core 0.18.0 / Minecraft 1.21.8 / Forge 58.1.18. 194 exact schema-v2 per-area resources in `npc_geography/asia_south_east_refined/` replace `south_asia_locals.json` and `east_asia_locals.json`. Global totals remain 39 Macros / 1,549 Locals across 934 resources. IDs, profiles, parents, priorities, dimensions, labels and saved discoveries are preserved. Prior Africa, Europe and other Asia refinements, all 435 Water Features and all unrelated gameplay/UI files remain byte-identical. Attribution: `SOUTH_EAST_LOCAL_GEOMETRY_SOURCES.md` and `licenses/south_east_asia_local/` in the ZIP.

Offline Core validation matches all 49,060 supplied baseline/result pairs: 43,393 -> 46,350 covered land-grid points (+2,957, zero sampled losses/errors). Target dry-land coverage 93.00664% -> 99.69105%; independently computed exact sliver losses approximately 1.45 blocks². Remaining coastal/competing-parent gaps and four named-source extent concerns remain separate design work; no reparenting or silent geometry corrections.

Manual terrain checks remain pending: Himalaya/Indus/Ganges/Bengal/Sri Lanka, small Maldives/Lakshadweep islands, Qinghai and Tibet lake edges, Yellow/Yangtze rivers, Taiwan/Hainan/Korea/Japan islands and Tokyo Bay. Supplied island control coordinates can lie offshore and correctly return none; check actual dry land. Verify Local and Water Feature hover independently, NPC geographic prefixes, Student discovery, Teacher non-discovery, reload and saved discoveries. No Minecraft startup or gameplay tests were performed; no reset is required.

## Historical release — Central & Northern Asia Local Geometry, 0.5.25

182 exact schema-v2 per-area resources in `npc_geography/asia_central_north_refined/` replace `central_asia_locals.json`, `northern_asia_locals.json` and `northern_asia_dateline_west_locals.json`. 74 Central Asia and 108 Northern Asia records (including five western-dateline records) retain IDs, labels, profiles, priorities, dimensions and parents. Global totals: 39 Macros / 1,549 Locals / 742 resources. No discovery reset, Core changes or changes to existing gameplay, economy, Africa/Europe/Near East geometry or 435 Water Features. Attribution: `CENTRAL_NORTH_LOCAL_GEOMETRY_SOURCES.md` and `licenses/central_north_asia_local/` in the ZIP.

Offline Core 0.17.0 accepts the full current catalogue and resolves 37,951 supplied fixtures: 33,712 -> 36,033 resolved land-grid points (+2,321, zero sampled losses/errors). Both baseline and result include six more resolved grid points than the frozen geographer baseline due to the already integrated Near East release. Reported target dry-land coverage rises 92.97597% -> 99.39423%; approximately 8.95 square blocks of exact source sliver loss remain despite zero sampled grid losses. Residual coast/island/parent gaps remain, especially northern islands and Sakhalin interfaces. Seven supplied source/parent review flags are deferred; no IDs or parents are changed.

Standing-water holes intentionally return no Local at supplied Issyk Kul, Baikal and Severnaya Zemlya water controls; Water Feature hover is independent. User manual acceptance: lake shores versus water, Altai/Tian Shan/Pamir, West Siberia/Putorana/Yakutia, Lena delta, Kamchatka/Sakhalin/Kurils, both dateline sides and Arctic islands. Confirm Xaero terrain/Local and Water hover separately, Student discovery, Teacher non-discovery, reload and saved discovery persistence. No Minecraft terrain/gameplay tests were performed.

## Historical release — Near East & Arabia Local Geometry, 0.5.22

Core 0.16.0 / Minecraft 1.21.8 / Forge 58.1.18. The 117 existing Locals (74 Near East/Caucasus, 43 Arabia) move from `near_east_caucasus_locals.json` and `arabian_peninsula_locals.json` to exact supplied schema-v2 `npc_geography/asia_near_east_arabia_refined/<id>.json` files. Totals remain 39 Macros / 1,549 Local IDs in 563 geography resources. IDs, profiles, priorities, labels, parents, dimensions and saved discoveries are unchanged. All 227 Africa files including the Nile correction, European geometry and six prior refined Near East records, 435 Water Features, progression/UI and economy remain byte-identical. No reset or Core change is required.

Offline Core validation reproduces all 23,846 supplied baseline/result pairs: 21,521 → 22,613 covered land-grid points (+1,092; zero sampled losses), no resolution errors. Africa regressions check 87,932 fixtures with 85,138 protected resolutions unchanged, plus two Nile controls. Target dry-land coverage rises 93.45791% → 99.27984%; tiny exact sliver losses total approximately 1.72 blocks² despite zero sampled grid losses. Residual mainland/parent/interface gaps remain deferred. All five existing named lake/basin Local identities remain.

The supplied Farasan control (2869.248,-1142.101333) is about 0.51 block offshore in the source land mask, so none is expected there. Core accepts island-interior controls (2861.251446,-1142.263773) and (2860.632389,-1149.961940) as `farasan_islands`; use actual safe land/terrain for manual checks. Terrain, Xaero hover, Student discovery/Teacher non-discovery, reload and persistence are not verified by offline tests. Source attribution: `NEAR_EAST_ARABIA_LOCAL_GEOMETRY_SOURCES.md` and `licenses/near_east_arabia_local/` in the ZIP.

## Historical release — East & Southern Africa Local Geometry, 0.5.21

Core 0.16.0 / Minecraft 1.21.8 / Forge 58.1.18. Exactly 130 existing Locals (72 East Africa/Horn, 58 Southern Africa) move from `east_africa_horn_locals.json` and `southern_africa_locals.json` to exact supplied schema-v2 `npc_geography/africa_east_south_refined/<id>.json` resources. Totals remain 39 Macros / 1,549 Local IDs in 448 geography resources. Profiles, priorities, labels, parents, dimensions and saved discoveries are unchanged; no reset is needed. The deployed 97 North/West files and Nile correction remain byte-identical, as do all 435 Water Features and progression/economy policies.

Core checks cover 32,997 East/South fixtures, 54,935 North/West fixtures with 53,692 protected resolutions unchanged, and two Nile controls; no resolution errors. Current 0.5.20 baseline: 29,902 → 30,991 resolved grid points (+1,089, zero losses); target dry-land vector coverage 95.91166% → 99.65769%, with approximately 0.64 blocks² of tiny exact sliver losses. These are offline checks, not Minecraft terrain/UI/reload/persistence acceptance. The eight existing lake Locals are retained; new lake holes may legitimately yield no Local while Water Feature hover still identifies the water (e.g. Lake Kariba).

Residual Victoria/Tanzanian/mainland margins, Mauritius, Réunion, Seychelles and other external island/Macro proposals remain deferred. No prior candidate/audit/source/preview files are installed. Attribution is in `AFRICA_EAST_SOUTH_LOCAL_GEOMETRY_SOURCES.md` and `licenses/africa_east_south_local/` in the ZIP.

## Historical release — North & West/Central Africa Local Geometry, 0.5.20

Core 0.16.0 / Minecraft 1.21.8 / Forge 58.1.18. Exactly 97 existing Locals (42 North Africa, 55 West/Central Africa) move from `north_africa_locals.json` and `west_central_africa_locals.json` to schema-v2 `npc_geography/africa_north_west_refined/<id>.json`. Global totals remain 39 Macros / 1,549 Local IDs; 320 geography resources. Profiles, priorities, labels, parents and dimensions are unchanged; discovery/SavedData needs no reset. All 435 Water Features and the Civilization Progress graph are unchanged.

The user-approved Nile correction clips Delta at 30.1°N (`Z=-2054.826666666667`) near its apex at Cairo, transferring the southern footprint to Nile Valley without coverage loss beyond sub-0.00001-block² numerical cleanup. Luxor, Aswan, Asyut, Minya and Cairo controls resolve as Nile Valley; the existing Delta control remains Nile Delta. Geographic basis: [NASA, The Nile](https://science.nasa.gov/photojournal/the-nile/). Source ecoregion “Nile Delta flooded savanna” also covers upstream valley, so its entire footprint must not be labeled Delta. Other 95 candidate definitions are exact. Attribution: `AFRICA_NORTH_WEST_LOCAL_GEOMETRY_SOURCES.md` and `licenses/africa_north_west_local/` in the ZIP.

Native catalogue checks pass 54,935 supplied fixtures and seven Nile controls, with zero resolution errors and 211 additional resolved land-grid points (zero old grid losses). Same-domain target coverage rises 99.25560% → 99.66537%; approximately 7.06 blocks² of tiny exact sliver losses remain from the supplied candidate. Uncovered Sinai/island/parent-interface proposals remain deferred, and five legacy lake Locals stay unchanged in identity. These are offline checks; Minecraft terrain, HUD, NPC naming and discovery persistence remain manual acceptance.

## Historical release — Europe Local Geometry Refinement v2, 0.5.13

Geometry-only migration from 0.5.12: exactly 190 existing IDs now use the approved schema-v2 `geometry` objects (`polygon` outer/holes or `multipolygon` parts) in `data/human_journey/npc_geography/europe_refined/<id>.json`. Three superseded aggregates are removed: Eastern, Northern, Western/Central Europe. Mediterranean and Near East/Caucasus residual aggregates retain 13 and 74 identical records. All other files, 39 Macros, 1,549 Local identities, parents/dimensions/priorities/labels/era labels/profiles and 80 Water Features remain unchanged. Final 225 geography resources; no discovery migration/reset, no new backgrounds or coverage proposals.

Requires **Core 0.15.1 on server and every participating client**, Minecraft 1.21.8 / Forge 58.1.18. Geography schema-v2 capacity: 512 rings / 16,384 vertices per area; whole catalog 1,179,648 vertices / 65,536 rings. **Geography-map protocol 3** gates older 0.15.0 clients; context/discovery and Water Feature protocols remain unchanged. Exact installed/released JAR SHA-256: `ff05f1206a753b32beb0e0cb4bbf1ae0b85ec0f87236edaad04abfac952532b6`. Current catalog 163,763 vertices / 5,532 rings, largest revised area 9,020 vertices / 389 rings. The Earth transform is unchanged; supplied coordinates are used exactly. Missing Local remains valid; Core owns holes/components, parent/priority resolution, naming, discovery, transport and rendering. Content owns boundaries and existing profile metadata.

Same frozen physical-Europe domain (6,867,269.0484 blocks²), masks and 12-block grid reproduce 83.56889% → 83.61541% coverage, 3,195.0744 blocks² closed old gaps and 0.5934 blocks² newly uncovered. Global gap-area difference is 3,194.4746 blocks²; subtracting separately overlaid closed/lost polygons gives 3,194.4810 (0.0064 block² floating-overlay difference). Native 0.15.1 catalog/coordinate audit reproduces all 52,366 supplied rows exactly: zero resolution errors; 39,837 old resolved grid points retained, 18 gained, zero lost. This is offline data validation, not Forge reload or Minecraft gameplay/terrain/rendering/network acceptance.

Deferred: Svalbard/other Arctic islands, Shetland/Northern Isles, Jan Mayen, northern Russian plain and Northern Asia/Central Asia/Ural/Caucasus macro interfaces. No proposed new Local/Macro is installed. Åland and Outer Hebrides report samples are near shore and resolve `none`; check actual terrain before treating those samples as island interiors. Manual acceptance: refined island/coast/lake holes in Xaero; Gotland, Orkney, Hebrides, Lofoten; Scottish/Scandinavian mountain and Alps transitions; Crimea edge `Z=-3072`, X=2316…2412 step 12; HUD/context, unchanged Water Feature hover/discovery, Student versus Teacher discovery and shared knowledge after reconnect/restart. Do not reset existing SavedData.

## Historical release — Amazonia, Brazil & Southern Plains, 0.5.10

Reconciled against **0.5.9**, branch `main`, HEAD `72c41f7631b6754d81a3d7053649a34532894c40`. The previous 1,405-local handoff is already deployed, so only this trio’s **144 additions and eight replacements** are applied. Final: **1,549 locals / 39 technical macros / 38 runtime geography resources** (37 local files plus one global macro). All 1,405 IDs remain; **1,397 old objects are identical**, with no removals. Relative to historical 0.5.8, all **1,279 local objects remain identical** and there are 270 cumulative additions; 126 belong to the previous release, not this trio. Existing Mesoamerica macro/base numerical repair is carried forward, not reverted to the older handoff snapshot. A UTF-8 comparison confirms labels match; no label migration is needed.

Installed test runtime: **Core 0.13.0**, SHA-256 `018ea3536f265eb7a644654dc93bbc3095da37c5d1cbde0e89a8a63abff3caa9`; Minecraft Java **1.21.8**, pack format **81**, TAN **21.8.0.2**. The user replaced Core 0.12.0 with 0.13.0 during preparation. All 18 pure parser/resolver/economy source files from the completed 0.13.0 release match the checked 0.12.0 files and current repository hashes; their installed runtime class bytes are identical. Geography schema/contract remain unchanged. No Core rebuild, mod replacement or settings change is performed.

### Runtime content and preservation

| Technical parent (file `<id>_locals.json`) | Records |
| --- | ---: |
| `amazonia_orinoco_guiana` | 37 |
| `amazonia_orinoco_guiana_coastal_west` | 2 |
| `brazilian_highlands_east` | 43 |
| `brazilian_highlands_east_northeast_islands` | 3 |
| `brazilian_highlands_east_saint_peter_paul` | 2 |
| `brazilian_highlands_east_trindade_martim_vaz` | 2 |
| `southern_plains_patagonia` | 49 |
| `southern_plains_patagonia_falkland_malvinas` | 2 |
| `southern_plains_patagonia_south_georgia` | 2 |
| `southern_plains_patagonia_south_sandwich` | 2 |

Physical-region totals **39 / 50 / 55**, including all backgrounds/fragments, remain below 100. Their named physical units total **36 / 46 / 51**. Added macro priorities follow the handoff: Amazonia main/coastal **55/56**, Brazilian main/islands **53/54**, Southern Plains main/islands **51/52**. Existing South America fallback changes **57 → 50 only**; Andes main changes polygon only, retaining priority 58; all other existing macro objects are unchanged. Technical components retain their shared physical labels but separate discovery IDs.

Polygon-only replacements under stable IDs: `andes_guajira_dry_coast`, `andes_merida_cordillera`, `andes_colombian_eastern_cordillera`, `andes_northern_eastern_montane_forests`, `andes_northern_peruvian_highlands`, `andes_southern_peruvian_highlands`, `andes_peruvian_yungas`, `andes_pacific_west_base`. Exact preimages match deployed records; labels, profiles, parents, dimensions and priorities are unchanged. Only `andes_pacific_west_locals.json` among existing local files is rewritten; the other 26 local files retain exact bytes. Runtime changes are ten added files, the Andes local file and the cumulative macro file. Review snapshots/deltas/audits/scripts stay outside runtime loading. Original attachments remain unchanged.

### Minimal Core geometry accommodations

The user’s standing authorization permits minimal border corrections needed by Core. GEOS accepted the supplied near-touching edges, but Core’s 1e-7 segment tolerance rejected them. Two shared vertex adjustments, applied to the matching Amazonia and Andes macro/base polygons, resolve this without a block-scale geography change:

| Original X/Z | Corrected X/Z |
| --- | --- |
| `[-4840.559828694, -832.736388294]` | `[-4840.559828704, -832.736388294]` |
| `[-4810.608413284, -821.265633456]` | `[-4810.608413274, -821.265633456]` |

Affected pairs: `amazonia_orinoco_guiana_coastal_west`/base (first point), `amazonia_orinoco_guiana`/base (second point), `andes_pacific_west`/base (both). Each move is approximately **1e-8 block**. In Andes main/base, also removed the second/third consecutive copies of **[-5120.0, 2389.333333333]**, original indices **12/13**, retaining the first copy. These duplicate removals alone preserve the mathematical footprint. Combined point adjustments have symmetric-difference area at most **5.44955e-7 blocks²** per polygon and Hausdorff distance at most **9.28429e-9 blocks**. No other supplied geometry is changed; prior Mesoamerica repair is intact. Remaining full profile arrays and all IDs are exact.

One GEOS-generated reachability witness for the coastal-west background lies on an extremely thin beak treated as an Andes edge by Core. Its Core diagnostic witness is instead **X -4900, Z -863.573283333**, inside the existing wider background strip. This changes only a test point, not any resource or expected named-place outcome. The original point **-4830.093247682931,-815.7281941470001** resolves to Andes under Core and must not be advertised as an Amazonian gameplay control. Generic-background reachability is not proof of a whole saved block or meaningful new named landscape.

### Validation and evidence limits

All **108 archive checksums** verified before running supplied scripts. The unchanged final-stage/trio validators pass on integrated resources with review copies normalized only for documented compatibility corrections: **1,549 reachable records, 165 named stage controls, 514 earlier named assertions, 15,920 probes** (original handoff 15,960 before redundant-vertex removal). Counts overlap; they are not summed as unique locations. All ten new macro footprints have **zero uncovered polygon area**. Named generalized-land proxy coverage is approximately **99.999982% Amazonia, 99.999984% Brazil, 99.999968% Plains**. These are X/Z proxy measures, not equal-area Earth or saved Minecraft terrain surveys. Continental residual fallback strips remain as documented by the original audit.

Against deployed 0.5.9, macro union adds **133,507.60783028926 blocks²**; numerical loss **2.1635059965774417e-7 blocks²**, below the validator’s **1e-5** tolerance. Do not report that floating-point loss as exactly zero. Unmodified first-party Core pure parser/store/resolver accepts **39 macros / 1,549 locals / 38 resources, zero skipped**: **2,114 deduplicated coordinate/expectation cases, 83,358 whole-pack boundary samples, 23,835 NPC compositions**. All 50 commodities/four families/three Era-0-only roles validate; progression resolver remains read-only. Registry callbacks use inspected resource evidence, not a running registry. No installed JAR code, game or world is executed. Offline acceptance does not establish runtime reload/HUD/NPC/persistence success.

### Manual acceptance pending

Run `/reload`, `/hj npc status`, `/hj npc context`, `/hj geography status`; check logs for parse/skipped/parent conflicts. Use actual safe terrain Y; expected X/Z controls:

| Control | X, Z | Expected local |
| --- | --- | --- |
| Pucallpa | -5089, 572 | `amazon_maranon_ucayali_floodplains` |
| Manaus | -4096, 212 | `amazon_solimoes_amazon_floodplain` |
| Brasilia | -3270, 1079 | `brazil_goias_central_plateau` |
| Northern Pantanal (Caceres) | -3937, 1097 | `plains_northern_pantanal` |
| Southern Pantanal (Corumba) | -3936, 1298 | `plains_southern_pantanal` |
| Bodoquena (Bonito) | -3856, 1442 | `plains_bodoquena_karst` |
| Buenos Aires / La Plata shore | -3985, 2362 | `plains_la_plata_coast` |
| Staten Island Atlantic forest fringe | -4376, 3738 | `plains_staten_island_fringe` |
| Falklands/Malvinas (Stanley) | -3949, 3529 | `plains_falkland_malvinas` |
| South Georgia | -2492, 3707 | `plains_south_georgia` |

Traverse the eight revised Andes seams in both directions; compare Llanos/Pucallpa lowlands with cordilleras/Yungas. Check cerrado/caatinga/humid-coast/araucarian contrasts, Pantanal/Chaco/Pampas/Monte/Patagonian transitions, eastern Payunia versus retained Andes and only the authored Staten forest fringe. Inspect Brazilian islands, South Sandwich, narrow coasts, heights and actual biomes without manufacturing terrain. Use fresh NPCs for new profiles/names; keep existing NPC snapshots and shared ledgers. Test eligible Student discovery once and Teacher exclusion, technical component identities and generic witnesses without resets. Spot-check existing juices, water, temperature, trades and earlier geography. Water potability remains governed by water policy, not geography tags.

No Minecraft gameplay or saved-terrain inspection was performed. Core, HUD/Xaero settings, water/temperature/fishing, eight juices, economy and all Era/progression/roles remain unchanged. No live-server deployment. Svalbard, Big Diomede, earlier over-budget regions and future Arctic scope remain separate work; completing these proposal sets does not certify all world terrain. Rollback restores the prior ZIP without clearing discovery or entities.

## Historical release — Central/Eastern North America, Mesoamerica & Andes, 0.5.9

Baseline **0.5.8**, HEAD `1848424b6f79ac09997205056d2e0ce618a27c03`, Minecraft Java 1.21.8 / pack format 81. All captured production geography identities match; no concurrent geography reconciliation is needed. Installed test **Core 0.12.0**, SHA-256 `cd6f282030c15b9a86191d715617b027337b918e3a06cb8da584cd6fb9215631`, matches the completed first-party release. Geography remains schema 1. Core, HUD/Xaero settings, saved discovery, existing NPC snapshots and all non-geography gameplay are unchanged, including eight schema-v2 juices, economy, water, temperature, fishing and progression.

Final **1,405 locals / 29 technical macros / 28 resources** (27 local files plus `global_macros.json`). Added **126 locals**, changed **zero deployed local records**, removed **zero IDs**. All **1,279 existing local objects and 23 existing local source files** are byte-for-byte preserved. Only four new local resources and the cumulative macro file change runtime geography. Authoring/review snapshots, deltas, scripts and reports are not loaded or packaged. The original handoff remains unchanged.

| New local resource / technical parent | Count |
| --- | ---: |
| `central_eastern_north_america_locals.json` | 42 |
| `mesoamerica_caribbean_locals.json` | 42 |
| `andes_pacific_west_locals.json` | 38 |
| `andes_pacific_west_offshore_locals.json` | 4 |

All three physical regions have **42 records**, below the 100-record ceiling including technical fragments/backgrounds: 122 named physical units and four generic bases in total. Named locals outrank their matching-footprint bases. Added macros: `central_eastern_north_america` priority **61**, `andes_pacific_west` **58**, offshore Andes **59**. Existing `mesoamerica_caribbean` changes only polygon and priority **70 → 60**; `south_america` changes only polygon and priority **80 → 57**. Their other fields and all 24 other existing macros remain unchanged. Keep `north_america`/`south_america` fallback IDs. Andes components share display text but retain separate discovery identities; no alias/ledger migration is introduced.

### Approved Core geometry accommodation

Core’s near-segment tolerance rejects supplied Mesoamerica edges 35/37 as self-intersecting even though GEOS finds a valid polygon. After initial deferral, the user explicitly authorized border changes needed for Core compatibility. In **both** `mesoamerica_caribbean` and `mesoamerica_caribbean_base`, moved zero-based vertex **36** from **[-6949.546666493, -1897.81333316]** to **[-6949.54666648, -1897.81333316]**. X changes by ~**1.30003e-8 blocks**; no other coordinate moves. Symmetric-difference area is **1.3312324859908111e-6 blocks²**, Hausdorff distance **9.192612497172841e-9 blocks**. This is a tiny approved geometry change, not a claim of mathematical equality. No block-scale border redesign or political-boundary substitution is needed. All other records match the supplied final data exactly.

### Structural evidence and limits

All **74 archive checksums** and production identities verified. The unchanged supplied `validate_handoff.py`/final-stage validator passed on original data and again on the actual integrated resources, with review/delta/proposal copies consistently reflecting only the approved correction. Original attached documents/ZIP are untouched. Results: **1,405 reachable records**, **64 final-stage controls**, **351 earlier named-local assertions**, **4,660 final-stage probes**, and **13,380 probes across all 126 additions/five macro changes**. These overlapping checks are not summed as unique locations. No polygon gaps in any of the three new physical-region footprints. Compared with the deployed macro union: **1,815,304.926471082 blocks² added, 0.0 lost**. Named-land proxy coverage: **99.999980% Central/Eastern, 99.993807% Mesoamerica, 99.963001% Andes**; generalized Natural Earth in X/Z, not Earth-surface area or actual saved-map land.

Hash-verified, unmodified first-party Core 0.12.0 pure parsers/store/resolver accept **29 macros / 1,405 locals / 28 resources, zero skipped**; **1,820 control/witness assertions**, **75,048 whole-pack edge/both-side samples**, **21,525 NPC compositions**. All 50 commodities/four families/three Era-0-only archetypes still validate; era resolution remains read-only. Item-reference callbacks use inspected resources, not a running registry. No installed mod code is executed, no Core is rebuilt, and no world/NPC is created. Offline acceptance does not establish Minecraft reload, HUD, Xaero display, stock, discovery or persistence behavior.

### Manual acceptance pending

Run `/reload`, `/hj npc status`, `/hj npc context`, `/hj geography status`; inspect parse/parent errors and actual HUD/profile labels. Use safe saved-terrain Y; X/Z controls and expected outcomes:

| Control | X, Z | Expected local / macro |
| --- | --- | --- |
| Everglades | -5516, -1754 | `everglades_big_cypress` / Central & Eastern North America |
| Florida Keys | -5583, -1677 | `florida_keys` / Central & Eastern North America |
| Nassau | -5280, -1710 | `meso_bahamas_turks_banks` / Mesoamerica & Caribbean |
| Cocos | -5943, -378 | `meso_cocos_island` / Mesoamerica & Caribbean |
| Quito | -5359, 12 | `andes_ecuador_volcanic_highlands` / Andes main |
| Titicaca | -4731, 1079 | `andes_titicaca_basin` / Andes main |
| Galapagos Santa Cruz | -6164, 44 | `andes_galapagos_volcanic_islands` / Andes offshore |
| Iquitos | -5001, 256 | no local / `south_america` fallback |

Also inspect plains/Appalachian/Great Lakes contrasts; northern Mexican and Florida–Bahamas seams; Yucatan dry karst versus humid slopes; coastal Peru/Atacama versus highlands/Yungas; Chilean fjords versus dry forelands. Check each generic-background witness and both Andes components with fresh Hunter/Fisher/Forager snapshots. Preserve old NPC snapshots and ledgers; an eligible participant-student discovers once and teachers remain excluded. Earlier no-local fixtures may gain new content; earlier named-local expectations stay valid. Inspect small islands, shorelines, narrow valleys, altitude and biomes without generating terrain or widening claims. Existing juices/water/temperature/trades need only the usual manual smoke test.

No Minecraft gameplay or saved-terrain inspection was performed. Remaining Svalbard, Big Diomede, older regional-budget, later Amazon/Orinoco/Guiana/Brazilian/eastern-Patagonian and Arctic work is outside this release. Restore the prior ZIP for rollback without clearing discovery or NPC data. The new region profile’s `lake` field does not change water quality. No live-server deployment is performed.

## Historical release — Arctic, Boreal & Western North America, 0.5.8

Actual baseline is **datapack 0.5.7**, Minecraft Java 1.21.8 / pack format 81. The handoff labels its capture 0.5.6 but cites `c379d39`, which is the 0.5.7 juice release; all captured geography blobs match current production. Reconciled against current HEAD `0c88a6ee764482fcc57c7cb136895839c306fcb1`; eight schema-v2 juices including Carrot and every non-geography gameplay resource are preserved. Installed test runtime is **Core 0.11.0**, SHA-256 `ee96bf39d8e675300e300b2478b9caee35ebe0a1045fbcc83c04082734908519`, matching the completed first-party release. Geography stays **schema 1**; no Core/mod/configuration is changed. Runtime observations beyond installed metadata are not claimed.

Final **1,279 locals / 26 technical macros / 24 geography resources** (23 local files and `global_macros.json`). **123 local additions, zero deployed-local updates/removals**: all 1,156 existing local JSON objects and all 18 existing local files are byte-for-byte preserved. The 13 Arctic/Boreal proposal refinements are already included among the new records; they are not changes to previously deployed content. Only the five new grouped local files and the macro file change runtime geography.

| New technical parent / local file stem | Locals |
| --- | ---: |
| `arctic_america_greenland` | 36 |
| `boreal_north_america` | 45 |
| `western_north_america` | 38 |
| `western_north_america_dateline_east` | 2 |
| `western_north_america_mackenzie` | 2 |

Each file is `<parent>_locals.json` under `data/human_journey/npc_geography/`. Arctic/Boreal/Western totals are **36/45/42**, each below the 100-record project ceiling, including technical fragments and five intentional low-priority generic base locals. Generic backgrounds match their parent footprint and yield to named landscapes. Western has 38 named physical areas; its three technical macros share a display label while retaining separate IDs/discovery identities. No cross-dateline polygon, alias table or discovery merge is introduced.

Added the five named macros; changed only the polygons of `northern_europe`, `northern_asia`, `mesoamerica_caribbean`. Their other fields and the remaining 18 existing macro records are identical. Iceland remains European, positive-longitude Aleutians use the Western dateline component, and northern Mexican drylands remain physically continuous with Western North America. The old `north_america` fallback stays for future Central/Eastern work. Existing NPC snapshots, shared ledger, eligibility and HUD/Xaero settings are untouched. Fresh NPCs capture new contexts after normal reload; restoring the prior ZIP is the content rollback, without clearing saves.

**Only compatibility correction:** the new `boreal_north_america` and `boreal_north_america_base` each contained a repeated consecutive vertex `[-10308.266667, -4324.693333]`. Removed the second occurrence at zero-based index 93 in both. Core rejects duplicates; polygon equality, zero Hausdorff distance and zero symmetric-difference area prove identical footprints. No remaining coordinate was rounded or moved. All other records match the approved payload; existing resource envelopes omit redundant empty arrays to preserve their original bytes.

**Validation evidence:** all 67 archive checksums and captured production blob identities verified. The supplied unchanged validator passes **4,424 fixture/regression assertions, 11,070 boundary probes**. Repeated against the actual integrated resources with matching normalized review snapshots: **4,424 / 11,050**, all 1,279 locals reachable. Existing unmodified first-party Core 0.11.0 pure parsers/store/resolver accept **26 macros, 1,279 locals, zero skipped, 24 resources**, all **4,424 assertions**, **67,116 whole-pack boundary samples**, **19,590 NPC compositions**, 50 commodities/four families/three Era-0-only roles. Source hashes match pinned repository; no installed JAR code or game is executed. These offline checks do not prove live reload/registry/UI behavior.

Whole-polygon coverage: compared with the **deployed 21-macro baseline**, area added is **2,169,157.8731391924 blocks²**, lost **0.0**. The supplied validator instead compares its later Arctic/Boreal proposal baseline: added **215,608.55578277927**, lost **0.0**. The three new physical-region footprints have zero uncovered polygon area. Named landscapes cover **99.626% / 99.657% / 99.229%** of the supplied generalized Natural Earth land proxy in map X/Z coordinates; generic bases cover remaining context. These percentages are neither Earth-surface area measurements nor Minecraft land verification.

**Pending user-world acceptance:** no gameplay or saved-terrain inspection was performed. Check `/reload`, `/hj npc status`, `/hj npc context`, `/hj geography status`; logs must show no rejected/skipped resources. Inspect HUD, existing ledger and fresh Hunter/Fisher/Forager snapshots at safe terrain Y. X/Z controls: Bethel **-11043,-4150** (Western Alaska Coastal Lowlands), Denali **-10309,-4306** (Alaska Range), Vancouver **-8405,-3364** (Georgia–Fraser), Seattle **-8351,-3249** (Puget–Willamette), Yellowstone **-7543,-3045** (Northern Rockies), Las Vegas **-7860,-2469** (Mojave), Los Angeles **-8072,-2324** (Southern California Coastal Basins). Also check Greenland–Iceland, Arctic–Boreal–Western seams, Old Crow/Yukon Flats, Mackenzie–Selwyn, both Aleutian dateline sides, named-over-base priority and a generic-background witness. Eligible participant-student discovers once; teacher exclusion and old NPC snapshots remain. Do not reset ledgers. Check existing juices/water/temperature/trades as routine regressions.

Known follow-ups remain **Svalbard's older gap, Big Diomede's old fallback assignment, earlier over-budget East/Northern Asia/Oceania, future Central/Eastern North America and later Arctic scope**. No tiny bounding-span flags are supplied for the new records, but islands/narrow strips/shorelines/biomes still need actual saved-map review. Missing chunks mean unknown terrain; report discrepancies rather than building terrain, widening polygons or removing IDs. Shared discovery across Western fragments is optional future Core/planner work, not a blocker. Review/audit inputs remain in the original handoff outside runtime resources; only approved grouped data is packaged.

## Historical release — East / Northern Asia & Oceania v1, 0.5.6

Installed test JAR and reviewed first-party source are **Core 0.9.0**, geography **schema 1**. JAR SHA-256 remains `6135de5fdaaf75624ab045dba7263a331790359eb80e42c60f08b0019e39b721`. Final production: **1,156 locals / 21 technical macros / 19 geography resources** (18 local files plus `global_macros.json`), representing **19 physical macro regions**. The approved handoff matches the deployed 0.5.5 baseline. Copy only `resources/*.json`; review snapshots, deltas, baselines, fixtures, sources, validators and follow-up notes are not loaded or packaged as runtime geography.

All 790 existing local IDs remain; **366 additions, 11 polygon updates, zero removals**, with 779 existing records identical as JSON objects. Existing labels, dimensions, priorities and complete profiles stay identical. Only `kuznetsk_basin`, `kuznetsk_alatau`, `western_sayan`, `tuva_basin` change parent from Central to Northern Asia. Other updated IDs: `northern_kazakh_steppe`, `southern_siberian_forest_steppe`, `turgai_plateau`, `altai_mountains`, `tuva_basin__east_asia1`, `western_mongolian_basins`, `uvs_nuur_basin`. Iranian Plateau keeps the already-deployed 14-vertex repair.

Five macro polygons change: `central_asia`, `northern_asia`, `east_asia`, `southeast_asia`, `oceania`; their other fields and the other 14 macros are unchanged. Added `northern_asia_dateline_west` (priority 41, display `Northern Asia`) and `oceania_dateline_west` (priority 51, display `Oceania`). These are separate polygons/IDs on the negative-longitude side, never edges connecting opposite map borders. Shared display labels do **not** merge discovery identities. Shared discovery is an optional future planner/Core decision, not a blocker or a datapack alias system.

New local resources: `northern_asia_dateline_west_locals.json`, `oceania_locals.json`, `oceania_dateline_west_locals.json`; existing grouped files remain authoritative without duplicate IDs. Full profiles replace macro profiles; they do not merge fields. Optional macro labels do not prefix NPC names. Existing NPC snapshots, participant/student/teacher rules, discovery ledger and HUD configuration are untouched. Fresh NPCs capture the new context after a successful normal reload. Rollback restores the previous ZIP without clearing saved discovery or NPC data.

### Exact compatibility normalization

Core rejects repeated vertices which the supplied GEOS validator accepts. Removed only one consecutive duplicate per polygon below; polygon equality, zero Hausdorff distance and zero symmetric-difference area prove unchanged footprints. No remaining coordinate was rounded, moved or regenerated; all non-polygon fields and every other payload record are exact.

| Local ID | Repeated X/Z (removed second occurrence, zero-based index) |
| --- | --- |
| `altai_mountains` | 6076.0, -3378.999998 (5) |
| `kulunda_plain__central_asia1` | 5529.999999, -3515.999998 (2) |
| `eastern_mongolian_steppe` | 7782.0, -3344.999998 (2) |
| `northeast_china_uplands` | 8601.999999, -2765.000002 (12) |
| `hokkaido_highlands` | 9857.999999, -2922.000002 (6) |
| `transbaikal_highlands__east_asia1` | 7919.0, -3351.999998 (2) |
| `daurian_steppe_basins__east_asia1` | 7919.0, -3351.999998 (2) |
| `guangxi_karst_uplands__southeast_asia1` | 7168.000001, -1570.000002 (1) |

### Evidence and pending acceptance

All 53 archive checksums and baseline Git identities verified. Supplied `validate.py` ran unchanged with jsonschema/GEOS and a Windows DLL-lookup wrapper: **269 physical controls, 101 macro controls, 1,156 interior witnesses, 1,321 unchanged regressions, 13 intentional changes, 55,584 local boundary samples**. Macro union added **24,728,622.368036833 blocks²**, numerical loss **0.00005954990349661237**, below the approved **0.001** tolerance. This is a numeric tolerance result, not a claim of exact zero loss.

Hash-verified, unmodified first-party Core 0.9.0 pure parser/store/resolver accepted final production offline: **21 macros, 1,156 locals, zero skipped, 19 resources, 2,860 control/witness/regression cases, 57,456 local+macro boundary samples, 17,670 compositions**. Existing 50 commodities, four families and three Era-0-only roles validate; Era 0/1 resolution stays read-only. Item-reference checks use inspected vanilla/TAN resources, not a running game registry. No installed mod was executed, modified or rebuilt. Offline parser acceptance is **not Minecraft reload/gameplay evidence**. Server/client installation versions beyond the inspected local test instance are not established.

No terrain inspection or gameplay test was performed for this release. All **42 supplied small-feature flags remain pending**: tiny polygons/atolls may lack usable terrain at this map scale; missing chunks mean unknown terrain, never absent islands. Do not enlarge claims, build land or remove IDs to force acceptance. Main Planner approval is needed for material terrain/geometry revisions.

Manual acceptance: `/reload`, `/hj npc status`, `/hj npc context`, `/hj geography status`; inspect logs, HUD, full profiles and fresh Hunter/Fisher/Forager names/snapshots. Check Chinese plains/mountains/dry basins and Hainan; Siberian/Central Asian and Far East/East Asian seams, Severnaya Zemlya and both dateline sides. Test northern Australia, Raja Ampat and northern Marianas; Timor/Kei/Halmahera remain Southeast Asia, Iwo Jima/Ogasawara remain East Asia. Nome/St. Lawrence/Aleutians/Revillagigedo must keep supplied negative-control outcomes. Compare Hilo/Kona/high volcanoes, Nadi/Suva, Port Moresby/Fly-Digul and Westland/Otago/Fiordland profiles. Test an eligible student discovering a new area once and teacher exclusion without clearing ledgers; keep old NPC snapshots. Spot-check Europe/Crete, Africa/Red Sea, Near East, South/Southeast Asia and existing economy/water/temperature/juice behavior. All remain user-world tests pending manual execution.

## Historical release — Asia Coverage v1, 0.5.5

Installed Core **0.9.0**, geography **schema 1**: **790 locals / 19 macros / 16 resources**. Deploy only the grouped `resources/*.json` from the approved Asia archive into `source/data/human_journey/npc_geography/`; fixtures, consolidated snapshots and validators are not runtime resources. Existing 550 IDs remain: 547 records unchanged, three polygon-only updates (`caspian_lowland__near_east_caucasus`, `iranian_plateau`, `kopet_dag`), 240 additions, zero removals. New files: `east_asia_locals.json`, `northern_asia_locals.json`, `southeast_asia_locals.json`; existing grouped files remain authoritative without duplicated macros.

Only six macro polygons change: `near_east_caucasus`, `central_asia`, `south_asia`, `east_asia`, `southeast_asia`, `oceania`. Their other fields and the other 13 macro records are unchanged. Whole-polygon checks prove zero global coverage lost and 49,938 blocks² gained around the Maldives. Earlier European/African coverage, Crete notch, Red Sea division and Upper Nile gap are retained. Coordinates are supplied final X/Z, not reconverted.

One necessary serialization correction: `iranian_plateau` contained consecutive identical vertices `[4095.999999, -2491.999998]` at indices 8/9. Core rejects duplicate vertices; only index 9 was removed. Polygon equality, zero Hausdorff distance and zero symmetric-difference area prove identical geometry. All other records match the supplied payload exactly.

Hainan resolves in East Asia. New Guinea, Raja Ampat, Aru, Palau and Guam use Oceania macro fallback; **no Oceanian locals** are added. Halmahera/Kei/Tanimbar/Timor/Batanes remain Southeast Asian; Upper Assam/Namcha Barwa/Cox Bazar/Aizawl remain South Asian. Local labels prefix new NPC names; macro-only contexts retain generic role names. Existing NPC snapshots and the shared discovery ledger are untouched. Reload applies resources to live context; no automatic migration/reset is introduced. Roll back by restoring the prior datapack ZIP; do not clear SavedData or respawn old NPCs to force discovery.

Validation: the supplied unchanged validator passes 176 physical controls, 40 macro controls, 790 reachable witnesses, 866 unchanged regressions and four intentional changes (1,876 total); 39,636 original local boundary samples. The actual first-party Core 0.9.0 pure parsers/resolver accept production offline: all 1,876 cases, 40,800 normalized local+macro edge/both-side samples, 12,150 NPC compositions, 50 commodities/four families/three Era-0 roles. Existing seven juice definitions and water policy also parse unchanged. No installed mod code was executed; Core was not rebuilt. These checks do not establish Minecraft reload acceptance or gameplay.

Read-only Earth 1500 stored-block evidence covers 216/216 physical/macro controls and 72 selected envelopes. All 34 new island fragments contain sampled non-fluid land, including Lakshadweep and Maldives fragments. A finer one-block check of the tiny `kabul_peshawar_valleys__central_asia2` fragment finds 157 land columns. No corresponding test-save chunks were available at these controls: test-world terrain remains unverified, not absent. Surface samples do not prove complete coastlines, hydrology or navigability; no terrain was generated or edited.

Manual acceptance: `/reload`, `/hj npc status`, `/hj npc context`, `/hj geography status`; inspect HUD and safe-Y X/Z controls: Ashgabat 3985,-2591 (Kopet Dag), Everest 5934,-1911 (Central Himalaya), Kathmandu 5825,-1892 (Nepal Middle Hills), Malé 5018,-285 and Addu 4994,43 (Maldivian Atolls), Hanoi 7226,-1436 (Red River Delta), Timor 8567,614 (Sumba–Timor Islands). Check seams/overlaps, Hainan and New Guinea macro fallback; Europe/Crete/Red Sea/Upper Nile regressions. Spawn fresh Hunter/Fisher/Forager to check context/profile/name; keep old snapshots. Participant-student discovery should occur once; teacher exclusion remains. Do not reset discovery. Water, temperature, juice/canteen behavior and all economy content remain unchanged and need only a normal manual smoke test.

## Historical release — Three Regions & Red Sea, 0.5.3

Installed and reviewed source **Core 0.8.0**, Minecraft 1.21.8 / Forge, geography **schema 1**. Current production has **550 locals / 19 macros / 13 geography resources**. The earlier Europe/Africa sections below describe their original releases; their file layouts and retained African Arabia parents are superseded by this section. No optional macro labels or era labels were added. Core supplies existing live HUD/default macro-label presentation; NPC names still use local prefixes captured at spawn.

The user-approved `HJ_Three_Regions_Red_Sea_v1.zip` is the exact production input: all 366 deployed IDs retained, **184 added**, **12 updated**, **zero removed**. Only `resources/*.json` is deployed. The consolidated payload, baselines, ledgers, scripts and fixtures are review inputs, never additional live resources. Twelve legacy local files were replaced by the twelve grouped files below; only documentation referenced the old filenames, with no code/config migration needed. `global_macros.json` remains the sole macro definition file.

| Local-only file under `data/human_journey/npc_geography/` | Records |
| --- | ---: |
| `arabian_peninsula_locals.json` | 43 |
| `central_asia_locals.json` | 8 |
| `east_africa_horn_locals.json` | 72 |
| `eastern_europe_locals.json` | 38 |
| `mediterranean_europe_locals.json` | 60 |
| `near_east_caucasus_locals.json` | 73 |
| `north_africa_locals.json` | 42 |
| `northern_europe_locals.json` | 38 |
| `south_asia_locals.json` | 2 |
| `southern_africa_locals.json` | 58 |
| `west_central_africa_locals.json` | 55 |
| `western_central_europe_locals.json` | 61 |

### Red Sea decision and stable-ID migration

Only the polygons of `arabian_peninsula`, `north_africa` and `east_africa_horn` change, using the supplied final X/Z vertices without reconversion. The seam is a simplified educational shore division, not a coastline survey or political/maritime boundary. Recovered old-Arabia coverage north of Z -1229 becomes North Africa and south becomes East Africa & Horn. Priorities remain North 50 / Horn 60 / Arabia 80; macro profiles and the other 16 records are identical. The global covered-area union, prior African areas, Crete notch and earlier western EA gap are preserved by whole-polygon checks.

| Existing ID | New parent / split |
| --- | --- |
| `eastern_desert_mountains_east1` | `north_africa` |
| `egyptian_red_sea_coast_east1` | `north_africa` |
| `eastern_sudan_plains_arabia1` | `east_africa_horn` |
| `ethiopian_highlands_arabia1` | `east_africa_horn` |
| `western_ethiopian_lowlands_arabia1` | `east_africa_horn` |
| `afar_depression_arabia1` | `east_africa_horn` |
| `african_red_sea_coast_arabia1` | `east_africa_horn`; added `african_red_sea_coast_arabia1__redsea_1` under `north_africa` |
| `red_sea_hills` | `east_africa_horn`; added `red_sea_hills__redsea_1` under `north_africa` |
| `eritrean_highlands` | `east_africa_horn` |
| `simien_mountains` | `east_africa_horn` |
| `lake_tana_arabia1` | `east_africa_horn` |

Stable suffixes such as `_arabia1` are retained despite new parents. The small unchanged offshore `gulf_aden_coast_arabia1` remains Arabian; Somali mainland Ras Asir resolves to Horn. Assab/Dahlak/Ras Asir are valid macro-only controls, with no fabricated local. These 11 updated records keep their supplied priority, label and profile; the two split additions preserve the intended precedence.

`greater_caucasus` is the twelfth update, keeping its deployed ID and label while adopting the approved polygon, priority and full profile: cold/cool; humid/moderate; forest/grassland/shrubland/barren; river/inland; mountain; mountain_access (no cave_access). This data describes regional context and does not create terrain/resources. `hujrah_plateau` was never deployed and was omitted by the final authoring payload as fully occluded; **`hujrah_plateau_near1`** represents Hujrah Plateau. The final total is 550, superseding the intermediate 549 proposal. The exact earlier rounding corrections in `eastern_sahara_horn1`, `northern_sahel_horn1` and `upper_nile_plains` are unchanged. There are no deviations from the supplied final production records.

### Core, persistence and validation

Installed test JAR: `human_journey_core-0.8.0.jar`, SHA-256 `cbe47eb6f84f6175d8757fe4e120b3758e9626402ddd3b2ed092b168f08aff08`; this matches the reviewed published engine. Schema blob `7ec47465bca618745658047967e681eab13ce870` and [Core geography contract](https://github.com/petryshamen/minecraft-education/blob/25c03fd0c6eba0846f4687642792b993e07d7a54/human_journey_core/GEOGRAPHY.md) blob `a51f69c2cce93fd8bcda01a7062804e8f0b4f00a` were verified. Geography keeps the exact existing resolver/complete-profile contract. HUD/shared discovery are existing Core 0.8.0 features, not implemented by this datapack; matching Core is needed on server/clients.

Participant HUD requires `hj_participant`. Movement discovers only for participant + student + **not teacher**; teacher exclusion wins conflicting tags. Discovery remains one shared Overworld `human_journey_geography` SavedData ledger of stable IDs. No NPC/player/ledger data is rewritten or reset. Historical discoveries, including an old Arabia discovery, remain legitimate history after reparenting. Existing NPC snapshots stay unchanged; newly spawned NPCs use the current context. The normal accepted reload lets Core re-evaluate live HUD context. Era resolver, roles, economy catalog/families/values, water/temperature/fishing, progression/WE CAN STAY/Agriculture, skins/dialogues/commands and datapack filters are unchanged.

The reviewed supplied `validate.py` ran unchanged with Python UTF-8 mode, jsonschema and GEOS C (Windows DLL lookup adapted by a scratch wrapper only). Result: **870 fixtures** (550 reachability + 302 regressions + 18 shore/island controls), **29,088 local boundary samples**, schema/vocabulary/whole-polygon containment, unique IDs/priorities, resource equivalence, retained IDs/profiles and macro coverage checks passed. Separately, unchanged current first-party Core 0.8.0 pure parsers/resolver prepared/accepted the final production resources offline: all 870 fixtures, **29,892 local+macro edge/both-side samples**, **8,550 composed NPC variants**, 50 commodities/four families/three Era-0-only roles. No installed mod JAR was executed and Core was not rebuilt or modified. Generic datapack validation additionally guards source references and progression-sensitive IDs. These are offline checks, not in-game reload or gameplay claims.

### Saved terrain evidence and limits

Read-only Earth 1500 block sections were available at all **320 named regression/shore controls**. Stored block states were decoded even when heightmaps were absent; no chunks were generated or terrain changed. Thirty-eight new island/coastal/wadi/Madagascar envelopes were sampled (16-block lattice for broad/narrow mainland contexts). Full column-center scans confirmed land in every new small-island envelope: Cyprus 3,963 columns; Socotra 1,240; Masirah 212; Bahrain 224; Farasan main 132 and technical fragment 35. A finer check of the small northern Madagascar dry-forest fragment found five land and nine water columns, avoiding a false absence from coarse sampling. Data was retained exactly; no island was dropped or moved.

Surface blocks are sampled physical evidence, not complete hydrology, navigability, seasonal flow or 100% land coverage. Wadi/valley/coastal contexts may include dry land or water. The configured test save differs from Earth 1500 at 12 sampled controls; the existing test-world versus reference-world limitation remains. No world was copied or repaired. Manual terrain/HUD/NPC checks should use safe elevations and account for that difference.

### Manual acceptance still required

`/reload`, `/hj npc status`, `/hj npc context`, `/hj geography status`; inspect actual loaded errors/HUD. X/Z only, choose a safe Y: Port Sudan **2541,-1339** → North Africa / African Red Sea Coast; Massawa **2693,-1066** → Horn / African Red Sea Coast; Assab **2918,-888** → Horn / no local; Jeddah **2674,-1470** → Arabian / Northern Arabian Red Sea Coast; Farasan **2860,-1140** and Socotra **3686,-853** → Arabian island locals. Test both sides and fractional Red Sea/North-Horn seams; also Cape/Namib/Kalahari/Drakensberg, Anatolia/Levant/Caucasus/Zagros, Najd/Rub al Khali/Hajar/Dhofar and London/Kyiv/Crete/Upper Nile regressions.

Spawn new H/F/G NPCs for current labels/profiles. Use an eligible participant-student for first discovery and participant-teacher for exclusion; both may see HUD. Already-discovered areas may not announce again. Do **not** reset shared discovery or refresh old NPCs merely to force a test. Gameplay/reload/HUD appearance and world-save behavior were not tested by this release.

---

## Earth map calibration

The user experimentally calibrated this Earth map against London, Quito, Singapore, New York, Kyiv, Baku, Mogadishu, Cape Town, Buenos Aires, Tokyo, Sydney, Honolulu, Reykjavík, Anchorage, Ushuaia, Oslo and Mexico City. Generate future locations from real longitude/latitude (decimal degrees; east/north positive):

```text
X = round(longitude × 1024 / 15)
Z = round(-latitude × 1024 / 15)
```

The supplied decimal approximation is **68.2666667 blocks per degree**; prefer the exact scale **1024/15** and round only the final X/Z to the nearest block. North is negative Z, south positive Z; west is negative X. This conversion does not determine elevation Y.

| Real coordinate | Minecraft coordinate |
| --- | --- |
| 180°W / 0° / 180°E longitude | X -12288 / 0 / 12288 |
| 90°N / Equator / 90°S latitude | Z -6144 / 0 / 6144 |

## Europe Coverage v2 — datapack 0.5.1

Engine at the Europe v2 release: **Human Journey Core 0.7.1**, unchanged geography schema 1. Resources remain `data/human_journey/npc_geography/*.json`; only `global_macros.json` defines the 19 macros. Six local-only files use the existing `id`, Overworld `dimension`, unique `priority`, `macro_region`, `display_label`, simple `polygon`, and complete six-array `profile`. No era labels, skins, dialogue or trade patches are added. Highest numeric priority wins; missing locals are valid. Core prefixes new NPCs with the local label only, never the macro name.

The task supplied 165 proposals, not a required record count. Merging 17 same-feature stitch proposals and retaining the distinct legacy Pripyat Marshes/Azov Coast gives **150 physical areas**, represented by **198 runtime locals** after all-global-macro clipping and removal of fully hidden/marine fragments. All **55 previous technical IDs** remain; 143 IDs are new. Northern Europe’s approved 27 features are all present, including southern fragments under neighboring macros. JSON resources are the authoritative complete ID/label/parent/profile inventory.

| Local resource | Actual macro parent | Records |
| --- | --- | ---: |
| `northern_europe.json` | `northern_europe` | 38 |
| `western_central_europe.json` | `western_central_europe` | 61 |
| `eastern_europe.json` | `eastern_europe` | 38 |
| `mediterranean_europe.json` | `mediterranean_europe` | 47 |
| `europe_near_east_caucasus.json` | `near_east_caucasus` | 6 |
| `europe_central_asia.json` | `central_asia` | 8 |

The 14 Near East/Central Asia records are only clipped European physical-feature extensions (Caucasus, Caspian, Volga/steppe, Urals); their existing macro boundaries/profiles stay unchanged. This is not a new Asian geography layer. Technical fragments use `__<macro>` plus an occasional numeric suffix, with the same physical label/profile. `eastern_europe_background` exists only where Eastern Europe actually wins. Priorities are unique across the entire set; backgrounds yield to meaningful physical features, with Swiss Plateau/Po Plain and coastal/island precedence checked explicitly.

### Stable IDs and merged shapes

Draft → retained ID: `pannonian_plain` → `pannonian_plain_west`; `north_european_plain` → `north_european_plain_west`; `dnipro_valley` → `dnieper_basin`; `dniester_valley` → `dniester_basin`; `lower_don_valley` → `don_basin`. The latter three now carry the approved corridor labels, while broader Dnipro upland/lowland remain separate. Existing `leaves` family rules still reference valid IDs and are byte-for-byte unchanged; new locals use those existing rules/fallbacks. No commodity values, eligibility, prices, stock or economy algorithm changed.

Merged stitch proposals: northern parts of Galician/Portuguese Uplands, Cantabrian Mountains, Pyrenees, Languedoc/Roussillon, Italian Peninsula, Tyrrhenian Hills, Apennines, Corsica, Dinaric Alps, Dalmatian Coast and Morava/Vardar; northern/eastern Balkan Interior and Balkan Mountains; western Transylvania; eastern Southern Carpathians. Each is then split only as required by actual macro winners. Pripyat Marshes remains distinct from broad Polissia, and Azov Coast from Pontic Steppe.

### Geometry and profile decisions

Northern polygons/priorities/profiles are completed here, not represented as previously supplied exact contours. Existing matching shapes were starting points. Norway’s fjords/interior/Oslofjord, Scotland’s three physical zones, Swedish uplands/lowlands/lakes, Finland/Bothnia and Baltic/Karelian zones use simplified physical envelopes. Central Swedish Lakes was narrowed to the Vänern/Vättern country so Central Sweden remains reachable; Irish land is excluded from Scotland’s envelopes. Broad natural backgrounds close meaningful mainland gaps without inventing arbitrary nearest-region labels. Unrepresented fine Baltic/Aegean islet slivers and Corsica’s unsupported northern sliver are omitted, not painted onto mainland. Archipelago water between islands is permitted; reference mainland is excluded.

Every local fully replaces the macro profile: temperature/moisture/vegetation/water/relief/special are explicit, using existing vocabulary. Existing matching profiles were reused as a basis. High mountains are cool/cold (including a corrected Baetic mountain profile), Atlantic Iberia is humid rather than dry Meseta, and broad islands use supported natural mosaics. Pontic Steppe retains water `["inland", "river"]`; no special feature is `[]`.

Clipping considers all 19 macros, including higher-priority Near East/Central Asia. Lower-owned polygons keep a **0.01-block geometric clearance** from higher-owned inclusive boundaries; this is a technical fractional-position tolerance, not a one-block map-scale shift. Exact boundary points and both sides are checked through Core’s continuous X/Z resolver. Polygon intersections may be fractional. No MultiPolygon/holes are passed to Core; fragmented records remain simple and under 256 vertices.

**Crete is the only macro edit.** A connected-component scan of existing one-block OCEAN_FLOOR heightmaps identified the main saved Crete landmass, excluding Gavdos/Antikythera. A small coastline buffer defines `crete` (bounds X 1605–1797, Z -2437–-2382); the Mediterranean perimeter gains only a surrounding notch. Its entire old southern rectangle is not moved. No `crete_south` or North Africa local is created; the African coast’s macro results remain unchanged.

### Evidence and limits

The configured Human Journey Test save has no European chunks. Read-only terrain evidence therefore comes from the existing **Earth 1500** save, not from generated chunks or gameplay: 47,595 existing chunks, 4-block lattice over X -1904…4512 / Z -5120…-2304. 761,520 lattice samples are known and 367,696 unknown. OCEAN_FLOOR above sea-level top is a solid-land proxy, not a perfect shoreline/ice/beach classifier. Small ambiguous fragments were checked at one-block resolution. 191/198 reachability witnesses have this terrain evidence; seven are reference-only: the western Meseta boundary fragment, Caspian/Near East fragment, Northern Forests and the two Urals/foothills pairs. Missing or inconclusive map evidence is not proof those places exist in the current Test save.

Of 262,242 known above-sea samples inside the four macro winners, 251,402 are covered (95.87%). The remaining 10,840 include 5,997 African-coast, 3,173 Anatolian and 1,406 Greenland samples inside the intentionally coarse existing macro rectangles; these must not be relabeled European. The other 264 are small-island/coastal/physical-envelope gaps (including Gotland, Shetland and Man); `none` remains valid there. This is a sampled coverage audit, **not a claim of 100% European land coverage**. No terrain, chunks, map transform or source task file was changed. Named Project Resources unavailable in this session were not invented.

Offline validation used the unchanged first-party Core 0.7.1 pure schema/resolver sources in a standalone scratch harness, without executing the installed mod JAR or building/modifying Core: 198 reachable locals, 17,512 boundary samples, 53 control points, 3,270 archetype/context/season compositions; 50 commodities, four families and three Era-0-only roles. Item references were checked against installed vanilla/TAN item resources. Full polygon containment against the actual macro winner and island-versus-reference-mainland negatives also passed. These checks do not prove in-game reload/UI behavior.

Existing NPCs retain Core’s spawn-time snapshot; use newly spawned NPCs for checks. Era is read-only: `hj_civ / #era1 = 0` → `era_0`, `1` → `era_1`; Era 1 still has no economic roles. Geography does not write progression or touch the separate water/salt classifier. Teacher/Student see the same geographic context; existing technology enforcement remains unchanged.

### Representative coordinates for manual checks

Use a safe known elevation; the transform gives no Y. `/reload`, then `/hj npc status` and `/hj npc context` must be checked manually for resource acceptance, errors and names.

| Place | X, Z | Expected local/label |
| --- | --- | --- |
| Bergen | 363, -4123 | Norwegian Fjords |
| Oslo | 734, -4090 | Oslofjord |
| Finnish Lakeland | 1761, -4260 | Finnish Lakeland |
| Glasgow | -290, -3813 | Central Scotland |
| Southern Scotland | -239, -3779 | Southern Scotland |
| Scania | 901, -3809 | Scania |
| Stockholm | 1234, -4050 | Central Sweden |
| Karelia | 2345, -4218 | Karelia |
| Kola | 2389, -4642 | Kola Peninsula |
| London | 0, -3515 | Thames Basin |
| Zurich | 583, -3234 | Swiss Plateau |
| Kyiv | 2088, -3437 | Dnipro Valley |
| Lisbon | -624, -2643 | Tagus |
| Bologna | 774, -3038 | Po Plain |
| Sarajevo | 1257, -2993 | Dinaric Alps |
| Athens | 1620, -2593 | Mainland Greece |
| Corfu | 1360, -2705 | Ionian Islands |
| Lesbos | 1812, -2676 | Aegean Islands |
| Crete north | 1718, -2410 | Crete |
| Crete south | 1689, -2385 | Crete |

### Sources and assumptions

- User’s Europe Coverage v2 task supplies approved feature names and southern/eastern/western draft envelopes; the experimentally verified transform above is unchanged. Vertices are educational simplifications, not surveyed boundaries.
- [Natural Earth 1:10m land, v5.1.1](https://www.naturalearthdata.com/downloads/10m-physical-vectors/10m-land/) supplies the reference coastline/mainland exclusion; it is not evidence of Minecraft terrain. Saved Earth 1500 heightmaps provide the separate map evidence.
- [BGS Midland Valley](https://webapps.bgs.ac.uk/memoirs/docs/B07005.html) and [Southern Scotland](https://webapps.bgs.ac.uk/memoirs/docs/B07006.html), [NGU bedrock overview](https://www.ngu.no/om-geologi/om-berggrunn), [University of Oslo regional geology](https://www.mn.uio.no/geo/english/services/knowledge/geology-oslo-area/index.html), [SGU geology of Sweden](https://www.sgu.se/en/geology-of-sweden/) and [Finnish national landscapes](https://www.ymparisto.fi/en/nature-waters-and-sea/landscape/national-landscapes) guide the northern physical distinctions/profiles; they do not prescribe every polygon vertex.
- [IGN relief units](https://educativo.ign.es/atlas-didactico/relieve-bach/las_grandes_unidades_del_relieve_peninsular.html) and [LNEG Portugal geomorphology](https://www.lneg.pt/wp-content/uploads/2025/04/26_Lopes-et-al.pdf) support humid Atlantic versus interior Iberia and mountain distinctions. Other supplied Europe contours remain simplified task inputs, reconciled with existing geographic profiles and saved terrain.

## Historical compatibility and future work

Europe Local Areas v1 shipped 55 IDs under Core 0.6.1’s former 64-local limit. Its whole-block boundary insets and older point expectations are superseded by v2 fractional clipping; IDs are retained. Core 0.7.1 supports 4,096 locals, 512 macros, 1,024 resources and 1,048,576 compositions; this release uses 198 / 19 / 7 / 3,270 respectively. No engine change is required.

Future local layers outside Europe, macro boundary redesign (e.g. Anatolia/Caucasus), regional skins/trades and era-sensitive labels remain separate work. No African/Asian geography expansion is implied by the minimum cross-boundary physical fragments. The existing [economy policy](human_journey_economy.md) and Core mechanics remain authoritative.

## Historical Africa Coverage v1 — datapack 0.5.2

Added the accepted **168-record consolidated** North Africa / West & Central Africa / East Africa & Horn payload. Earlier 45-/94-record proposals are not loaded alongside it. All 198 European locals remain byte-for-byte unchanged. Runtime totals: **366 locals, 19 macros, 13 geography resources, 5,790 composed variants**, within unchanged Core 0.7.1 limits. There are no new skins, dialogue, trade overrides, commodity/family rules or progression writes; existing family rules/defaults remain valid. New NPCs capture local label/profile at spawn; existing NPC snapshots are not refreshed.

| Local-only file under `npc_geography/` | Actual macro parent | Records |
| --- | --- | ---: |
| `north_africa.json` | `north_africa` | 35 |
| `west_central_africa.json` | `west_central_africa` | 51 |
| `east_africa_horn.json` | `east_africa_horn` | 57 |
| `africa_mediterranean_europe.json` | `mediterranean_europe` | 7 |
| `africa_arabian_peninsula.json` | `arabian_peninsula` | 12 |
| `africa_southern_africa.json` | `southern_africa` | 6 |

Neighboring-macro fragments retain their supplied technical parent; this does not redesign Mediterranean/Red Sea/Southern Africa macro boundaries or implement the rest of Southern Africa. IDs, labels, priorities and all six profile arrays come from the user-approved Africa Coverage v1 handoff. Local profiles replace the whole macro profile. Dry/arid Turkana, wetland-versus-climate Sudd, Somali interior without blanket rivers, distinct upper/lower Blue Nile and Miombo woodland semantics are retained. These environmental profiles do not change water quality classification.

**Macro change:** only `east_africa_horn.polygon` changes. The old EA area is fully preserved and the complete triangle `[[2048,-1024],[2260.9688644688645,-1024],[2048,-683]]` is added (36,311.191392 blocks²). `upper_nile_plains` covers the entire triangle. EA priority 60 wins shared edges over North 50 / West-Central 40. The other 18 macro records, including Crete’s notch, are unchanged. No new era/scoreboard state is introduced.

**Minimum corrections:** supplied rounded corner coordinates put tiny portions of `eastern_sahara_horn1`, `northern_sahel_horn1` and `upper_nile_plains` outside their actual macro winner. Exact intersection removes 0.000055568 / 0.000008126 / 0.000002833 blocks² respectively, retaining their main IDs and all non-geometric fields. These are sub-milliblock rounding corrections, not a one-block displacement or a general polygon redesign. The supplied 0.0001-block clearances otherwise remain intact; actual Core inclusive/fractional-position checks passed.

Neither `central_african_savanna_east1` nor `congo_basin_forests_east1` existed in the current source, and no references were found, so no deletion or migration was necessary. The main Central African Savanna and Congo Basin Forests are included. The supplied final Senegal/Niger and Nile continuation polygons are retained.

**Terrain evidence:** a read-only 32-block lattice over X -1664…3552 / Z -2560…1024 inspected **18,532 existing Earth 1500 columns**: 11,131 have nonfluid top surfaces. 14,653 sampled chunks lacked heightmaps but contained stored block sections (`liquid_carvers` status); those blocks were decoded directly instead of being mistaken for missing terrain. 157/168 records have a nonfluid lattice sample; lakes, narrow river/coastal fragments and small islands need finer interpretation. All 155 task control positions had stored Earth terrain. This is sampled stored-terrain evidence, not full land coverage or a promise about later chunk generation/hydrology. No chunks were generated, terrain changed or gameplay run.

Small-island checks scanned every block-column center inside all eight supplied island fragment envelopes. Earth 1500 contains land in all: São Tomé/Príncipe 335 columns, Bioko 693, Zanzibar 517, Pemba 312, and four Comoro fragments 367 / 143 / 115 / 66. Thus all 168 supplied records are retained; none was removed as unrepresented. Archipelago sea between islands is intentional. Finer scans also found mapped water in the narrow Senegal/Niger, Blue Nile, Awash, Omo, Shabelle and Rufiji envelopes missed by the coarse lattice. The 10.6-block² Gulf of Aden/Arabia fragment is nearshore water (nearest saved land about eight blocks away), so it remains coastal context. Valley/lake envelopes include catchment/shore land: some nominal lake/river control coordinates are dry, and the small southern Lualaba fragment is land-only; these profiles are regional context, not water-block masks. Water/ice/aquatic-plant top blocks were separated from nonfluid surfaces; vegetation/waterlogged blocks mean this is not a complete navigability or biome classifier.

**Test-save limitation:** the configured `Human Journey Test` save differs from Earth 1500 at 11 sampled controls: Abidjan, Cotonou, Accra, Kumasi, Bamenda, Mount Cameroon, Port Harcourt, Libreville, São Tomé, Príncipe and Malabo. For example, the test save has water where the Earth reference has island/highland land. Geography was reconciled against the existing Earth map, not transplanted onto unrelated test terrain. Deployment still targets the configured test save; no world was replaced. Manual physical-terrain tests should account for this difference.

**Validation:** matching unchanged first-party Core 0.7.1 pure parsers/resolver prepared/accepted all resources offline: 366 reachable local witnesses, 28,236 vertex/edge/both-side samples, all 155 task controls and 20 existing European note controls, 5,790 H/F/G context/season compositions, 50 unchanged commodities and four unchanged families. Whole-polygon macro-winner containment, whole-wedge coverage, unique IDs/priorities, full built-in-vocabulary profiles and reference preservation also passed. The installed Core JAR was not executed/rebuilt/modified. In-game `/reload`, `/hj npc status`, context/labels and both-role behavior remain manual checks.

Useful X/Z manual controls (take a safe Y from the actual map): Dakar -1191,-1003; Khartoum 2223,-1065; gap core 2082,-819; Juba 2158,-331; Addis Ababa 2645,-616; Mogadishu 3092,-140; Kampala 2224,-24; Lake Victoria 2253,102; Kilimanjaro 2550,210; Dar es Salaam 2676,464. Test new Hunter/Fisher/Forager NPCs, and retain Bergen/London/Kyiv plus both Crete regressions. Teacher and Student should resolve identical geography while existing technology gates remain in force.
