# HJ Earth Border Audit 1.0.0

Standalone offline tooling for **Core 0.18.4 / Minecraft 1.21.8 / Forge 58.1.18**. This is a tooling release, not a new Core JAR. Current physical wrap, Earth Protection, client rendering, datapacks and saves are unchanged. No Minecraft launch, third-party Python package, Java build or internet connection is needed to run the tool. Python 3.11+ is required.

## Windows: run on a stopped-world copy

Extract this ZIP outside the world. Close Minecraft/the server and use a backup or immutable snapshot. `--offline-copy` is your explicit assertion; the tool cannot prove another process is not writing the save. It detects observed file changes, but a live directory is never certified consistent.

Open PowerShell in the extracted tool folder. A small sample around the reported northern route:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\Run-Audit.ps1 --world "D:\Earth-backup" --output "D:\HJ-audits\sample-01" --offline-copy --z-min-chunk -276 --z-max-chunk -275
```

Then the full available imported Z extent:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\Run-Audit.ps1 --world "D:\Earth-backup" --output "D:\HJ-audits\border-01" --offline-copy
```

The execution-policy option applies only to this invocation; no system setting is changed. The launcher prefers the existing Codex Python runtime, then a non-Store `python`, then `py -3`. If Windows redirects `python` to the Store or selects an older version, use Python 3.11+ explicitly:

```powershell
& "C:\Path\To\Python\python.exe" -X utf8 -B .\earth_border_audit.py --world "D:\Earth-backup" --output "D:\HJ-audits\border-02" --offline-copy
```

The selected root must contain readable `level.dat` (Data compound/integer DataVersion) and `region/`. Do not pass the `region/` directory itself or a ZIP. Outputs must use a **new directory outside the world**. Existing output directories are refused. Symlinks, junctions and other reparse paths are refused; use a fully hydrated local copy. Very old pre-DataVersion world metadata is unsupported, not migrated.

For the entire canonical latitude range even if the imported extent is narrower:

```powershell
.\Run-Audit.ps1 --world "D:\Earth-backup" --output "D:\HJ-audits\all-latitudes" --offline-copy --z-min-chunk -384 --z-max-chunk 384
```

Z bounds are **chunk coordinates, upper-exclusive**. Blocks = chunks × 16. X remains the current canonical `[-12288,12288)`, chunk X `[-768,768)`. Z protection is `[-6144,6144)`, chunk Z `[-384,384)`; no north/south wrap is implied.

## Partial local copies

The entire world need not be present. Copy `level.dat` plus selected Overworld `.mca` files into the same `region/` layout. Also copy any referenced `c.X.Z.mcc` external payloads. Use `--subset` **and explicit Z bounds**. Missing files are reported as unavailable in the supplied subset; the tool cannot claim they are absent in the original world. No DIM-1/DIM1/entities/poi/playerdata files are required for this metadata audit. Their readiness is not audited.

## Footprint and requirements

Default: **8 chunks / 128 blocks inward from each coast**, arrival inset 32 blocks, possible entity-centre offsets ±1 chunk. The conservative pair planner reproduces the Core 0.18.4 structure: FULL halo radius 2 for simulation, plus the pinned native loading radius 1 requiring INITIALIZE_LIGHT. The union includes possible passenger-centre offsets. It is deliberately broader than a single known entity's exact runtime footprint. Exterior canonical cells are excluded according to Earth Protection; there is no fictitious outside terrain.

The route's Z dependency halo is read automatically (default ±4 chunks), clipped to canonical bounds. `--strip-chunks` can expand the scanned strip up to 128. A strip too narrow for the configured profile is rejected. `--arrival-inset-blocks` and `--entity-span-chunks` adjust the conservative profile; they do not change Minecraft configuration. The JSON records them. An actual runtime group may need fewer/different cells and still needs native validation.

`--require-status initialize_light` is the default **per-record reporting threshold**. Use `--require-status full` for stricter strip inventory. Pair checks independently require FULL in their simulation halo and INITIALIZE_LIGHT in their outer dependency ring. Widening the strip does not turn this into a future render-distance preparation proof; that will need a separately versioned profile.

## Results and exit codes

| File | Meaning |
|---|---|
| `summary.json` | Versioned compact aggregate, exact persisted status counts, examples, resource/snapshot checks. |
| `summary.txt` | Short shareable summary; no world path, seed, player names or full block arrays. |
| `chunks.jsonl` | One bounded metadata object per scanned slot, including missing/invalid slots. |
| `problems.jsonl` | Complete list of non-sufficient records; summary examples are capped at 100. |
| `routes.jsonl` | One east/west dependency assessment per requested chunk-Z row; exact failures and requirements. |

`COMPLETE` means the **audit** traversed its requested coverage. It never means the world was completed, all records were valid, or a player can arrive. Corrupt/unsupported records retain unknown fields and explicitly block pair checks. Inventory errors, observed source mutation, cancellation or an interrupted scan make coverage incomplete.

Exit **0**: scan complete and no saved-data blockers. **1**: scan complete, blockers found (normal for this Earth import). **2**: setup/refusal/error/incomplete coverage. **130**: cancelled. Both 0 and 1 can produce a fully executed diagnostic report.

`region_present`, `record_present`, `nbt_valid`, original `persisted_status`, interpretation, and `saved_status_satisfies_requested` are separate; null means unknown. FULL remains only a saved generation-stage claim. Runtime DataFixer output, entity storage, tickets, simulation, arrival support/collision, client receipt, rider attachment and rendering are **unknown offline**.

The tool preserves `liquid_carvers` verbatim and offers a clearly labelled conservative interpretation as CARVERS. It does not execute DataFixer or alter DataVersion. Native schema 3450 maps `minecraft:liquid_carvers` to `minecraft:carvers`; namespace normalisation is also reported. Other unknown historical statuses remain unknown. Future DataVersion >4440 is unsupported.

## Limits, safety and cancellation

All world files are opened `rb`; reports alone are writable. No repair, generation, migration or destructive operation exists. Decompression is incremental; arrays are skipped in 64 KiB blocks rather than decoded into block/biome objects. The whole stream is still decompressed and structurally parsed to validate NBT and compression checksums—there is no promise to avoid decompressing bytes needed to reach metadata/check the stream.

Eight region handles/cache entries, a rolling dependency-row window, 64 MiB decoded NBT per record, 32 MiB external compressed payloads, depth 64 and 250,000 tag/list budgets bound work. Negative region lookups are cached. Large/malformed inputs are reported as resource-limit/unsupported records. Region overlap, allocation length, coordinates, types and compression are checked. Supported compression: gzip, zlib, raw; **native LZ4 type 4 is explicitly unsupported**. Valid external `.mcc` payloads are supported. Empty zero-byte region files are distinguished from missing files and truncated nonempty headers.

Progress is written to stderr during inventory and scanning. Ctrl+C or `--cancel-file "D:\HJ-audits\stop.txt"` produces a partial report once valid-world setup completes. Create that file to cancel; the utility only reads it. `--max-chunks 256` is another bounded sample mechanism and intentionally returns a cancelled/incomplete report. Never interpret a cancelled report as a whole-border audit.

Default consistency checks compare observed file identities, sizes, modification times and region headers before/after, including appearance of previously missing regions/external files. This is **not full content-hash certification**. `--verify-inputs` also SHA-256 hashes observed source files before/after; it can read all canonical region files twice and has substantial extra I/O. Source reads may update OS access timestamps; the tool cannot suppress filesystem bookkeeping. Unrelated external writes can only be detected, not prevented.

Resources include bytes read/decompressed, wall duration, Python-traced allocation peak and rolling-cache high-water count. The Python peak is not total OS process RSS or an estimate of Minecraft memory. No chunks are kept decoded. Use `summary.json`/`summary.txt` for sharing; leave full JSONL details local unless needed.

## Validation and architecture

```powershell
python -X utf8 -B -m unittest discover -s tests -v
```

Synthetic fixtures, an independent small golden decoder and a literal NBT golden record validate parser results. Tests include SHA-256 unchanged-input checks, rb-only open-mode interception, cancellation, deliberate external mutation, corrupt records, external chunks, negatives and large ranges/arrays. `SCHEMA.md` describes the contract; JSON Schema files are included. `SEAMLESS-ARCHITECTURE.md` contains the pinned source review, comparisons, preparation safeguards and future approval gates. Seamless gameplay is **not implemented** in this release.
