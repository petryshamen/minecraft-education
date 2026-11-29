# Human Journey Core 0.18.2 — World Wrap Stage 1 chunk-loading repair

**Automated validation passed; not production or integrated-client gameplay accepted.** No automatic installation, production-world change or crossing enablement.

## 1. Cause and attribution

The installed 0.18.1 SHA-256 exactly matched the previously delivered JAR. Read-only inspection of the matching Earth 1500 world found the crash-B chunk (-682,-269) and all 24 sampled neighbours stored as `liquid_carvers`, DataVersion 2860, with 24 terrain sections. Level metadata was DataVersion 4440; it does not imply every chunk was upgraded. Both original standalone server crash reports were inspected in addition to supplied Crash.txt.

Core 0.18.1's global existing-FULL-only proof rejected those valid imported chunks after their native data upgrade still left a non-FULL status. Returning/clearing failed required chunk futures violates vanilla's expectation that a required FULL query eventually returns a usable chunk. This directly explains ordinary fluid-on-eyes failure at crash B. The same invalid loading contract affects Dynamic Lights' ordinary block-state read in crash A; its inspected removeLight implementation calls Level.getBlockState normally. No Dynamic Lights patch is necessary. The transformer audit alone was not evidence of causation; the concrete rejection plus on-disk status establish Core's contribution. The exact coordinates/reason of every old denied request cannot be reconstructed from the old aggregate logs.

The old negative proof cache was invalidated on failure while native tickets persisted. Repeated status requests and future cancellation amplified the same failures; the global I/O budgets could also reject work. Thus 411975/166887 were not counts of unique prohibited generation attempts. The prior synthetic FULL-only flat fixture missed the legacy-import case; this release tests it explicitly.

## 2. Files and hooks

Changed existing runtime classes: wrap/WrapBootstrap, wrap/WrapConfig, wrap/mixin/EarthLevelMixin, wrap/mixin/EarthMapMixin, wrap/safety/EarthProtection, wrap/safety/ExistingDestination, wrap/safety/SafetyPolicy, wrap/safety/SafetyRuntime.

Removed EarthHolderMixin and EarthTaskMixin, their registrations, and the now-unused EarthHolder bridge/rejection helper. No global normal-world FULL proof or holder-future cancellation remains. EarthMapMixin intercepts only the EMPTY provider outside the Earth extent, observes normal disk outcomes without replacing native futures, and refuses outside saves. EarthLevelMixin now only refuses outside writes; its block/fluid read masks are retired. The artificial 16-block inner read/movement band is removed; normal whole-group one-block/footprint clearance remains. New ExtentDiagnostics bounds samples to 32 and separates native loading/completion, padding, outside writes/saves, failed native reads and destination-proof failures. Config controls and `/hj wrap status` remain; `/hj wrap diagnostics` adds details, permission 2.

## 3. Loading versus protection contract

Canonical Overworld chunks: X[-768,768), Z[-384,384), equivalent blocks X[-12288,12288), Z[-6144,6144). Inside these bounds, vanilla loading, data fixes and status completion/generation are unchanged. **Genuinely missing in-bounds chunks may generate through vanilla.** This correction is extent protection, not immutable-disk-only protection. Existing imported terrain is not erased/replaced by Core; native completion remains necessary. A requirement to forbid even native in-bounds completion requires a separate verified complete-map conversion, not failed required futures.

Outside bounds, native EmptyLevelChunk plus read-only ImposterProtoChunk supplies volatile padding at the normal EMPTY provider step. The native holder/light/full/unload lifecycle completes successfully. No Core padding cache, new terrain generator, disk overwrite, or saved padding. Outside writes/saves are denied. Existing outside terrain is hidden while protection is active and remains on disk. Storage may create empty files; allocated chunk records and an existing outside chunk's NBT are tested, rather than misleading file-size/count comparisons. No blanket exception suppression or fake in-bounds air.

FULL-only proofs remain solely for optional wrap destination transactions; they do not gate ordinary world loading. Both feature switches remain opt-in/default off. Protection alone does not request or activate crossing. No Xaero visual wrapping or later World Wrap stage is introduced.

## 4. Executed validation

Validated source `fc6fcbe0dd311622bad7c52d14e9a186f992f900`; [successful Actions run 46212820657](https://github.com/petryshamen/minecraft-education/actions/runs/46212820657). Baseline inspected `d5bc841c4da8156ae3818f574aa54ca600c12208`; concurrent Geography/datapack 0.5.31 commit 255dbc4becca0a37afccba8f475143c34d74d41f preserved.

- **670 JUnit tests, 0 failures; 18 existing headless Forge checks.** Existing unrelated test files remain unchanged; obsolete Stage1 assertions were corrected and diagnostic accounting/bounds tested.
- **21 distinct real dedicated-server assertions on each of 2 protected restarts (42 executions).** The first run upgrades a synthetic DataVersion 2860/liquid_carvers fixture and retains gold-block/water markers. The second confirms saved FULL completion after restart. Both run native cold FULL loading, actual chunk unloading/reloading, 128 repeated required outside queries, native block/fluid reads near/beyond both boundaries, real pinned Dynamic Lights removeLight, ServerPlayer.doTick/fluid-on-eyes and native position teleports between legacy/boundary/interior locations. Required disk reads go through real asynchronous Minecraft storage; no forced latency/failure injection was performed.
- **Zero new outside chunk records, unchanged pre-existing outside saved chunk, zero failed native reads in both runs.** First: 1803 native loads, 529 in-bounds completion/generation steps, 540 padding allocations. Restart: 137 native loads, 0 generation steps, 19 padding allocations. These are observations for the flat fixture, not gameplay performance promises. Nether/End real-level scope exclusions, protectiondisabled preparation and wrapping false/protectiontrue are checked.
- Actual public [Dynamic Lights 1.21.8.1 artifact](https://www.curseforge.com/minecraft/mc-mods/dynamic-lights/files/6933705), SHA-256 `d644a39e08498ad9812befa545bb8ae4c57b14c60e0ac1f77a37d4b7fc0033cd`, was downloaded by CI and hash-verified against the inspected installation. Reflection invokes its real removeLight method; no copied/decompiled implementation is shipped. This is not visual torch illumination or full integrated-client testing.
- **430 previous runtime classes byte-identical.** Only wrap-related code changed; all existing gameplay data/assets and unrelated mixin configs are unchanged. Java 21, root pack.mcmeta 64, version 0.18.2, source/JAR parity and no bundled third-party libraries verified. The DEV server harness is excluded from runtime JAR.

## 5. Risks and boundaries

Real integrated singleplayer/network teleports, full current client mod-stack interactions, visual Dynamic Lights, sustained movement/view-distance performance and the actual Earth map's first-visit upgrade cost still require manual acceptance. Synthetic data reproduces the legacy status/version contract, not the complete real terrain file. Genuine corrupted data/I/O failure retains native handling; no arbitrary error is hidden. Outside padding may appear blank on a client map. No outside terrain/cache cleanup is performed. No guarantee is made for arbitrary mods that bypass native chunk storage/movement. No production-safe or gameplay-verified claim.

## 6. Safe test-world update / checklist

1. Close Minecraft, back up a disposable Earth copy. Set world_wrap.enabled=false and initially earth_protection.enabled=false in that world's `serverconfig/human_journey_core-world-wrap.toml`. Manually replace the old Core with 0.18.2, avoiding duplicate Core JARs. No progression/datapack migration or world reset.
2. Confirm ordinary interior movement and loading with protection off. Restart with protection on only; leave wrapping false. `/hj wrap status` must show protection ready and wrapping inactive.
3. Revisit crash-B position (-10901.5,71.5,-4303.5). Carry/move a torch; repeatedly teleport/travel between distant existing regions and both Earth edges. Return inland, allow unloading and revisit. No stuck chunks, fluid tick crash or light-removal crash.
4. Inspect `/hj wrap diagnostics`: native loads/completion are not denials; no failed native reads in normal operation. Confirm no new allocated outside chunk records against a before snapshot. Empty files and previously saved outside/Xaero terrain are not evidence of new generation.
5. Save, quit and restart, repeat. Verify water/temperature, geography/discovery, NPC/economy, advancements/Era and unchanged Xaero overlays; check Nether/End. Keep crossing off. If anything fails, retain fresh latest.log, original crash report and both diagnostic outputs. No production adoption until manual acceptance.

Full configuration/architecture guide: CHUNK-LOADING-REPAIR.md in complete source. No production world, installed configuration, installed mod or main datapack was changed by this work.

## Artifacts

- human_journey_core-0.18.2.jar — SHA-256 `e6f254366514d0c0bc2b22944970b452bc446d77898bb6e038b854b8ff04e59a`
- HumanJourneyCore-0.18.2-source.zip — SHA-256 `09100fdc85c63a2d9709282a23033266fc1e05db7884a68c68a1a10aaf05c4d4`
