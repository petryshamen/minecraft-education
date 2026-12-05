#!/usr/bin/env python3
"""Human Journey offline Anvil metadata audit. Standard library; never opens world files for writing."""
from __future__ import annotations

import argparse
from collections import Counter, OrderedDict
from dataclasses import dataclass
from datetime import datetime, timezone
import hashlib
import json
import math
import os
from pathlib import Path
import re
import struct
import sys
import time
import tracemalloc
import zlib

VERSION = "1.0.0"
CORE = "0.18.4"
SCHEMA = 1
STATUSES = ("empty", "structure_starts", "structure_references", "biomes", "noise",
            "surface", "carvers", "features", "initialize_light", "light", "spawn", "full")
ORDER = {"minecraft:" + s: i for i, s in enumerate(STATUSES)}
MAX_NBT = 64 * 1024 * 1024
MAX_COMPRESSED = 32 * 1024 * 1024
BUFFER = 65536
MAX_TAGS = 250000
RUNTIME_UNKNOWN = ["native DataFixer result", "entity-storage loading", "chunk tickets",
                   "entity/simulation ticking", "collision and water support", "client chunk receipt",
                   "vehicle/passenger synchronisation", "GPU rendering", "intended Earth terrain authenticity"]


class AuditError(Exception):
    def __init__(self, category, message):
        self.category = category
        super().__init__(message)


class Cancelled(Exception):
    pass


def no_links(path: Path):
    """Refuse symlinks/junctions/reparse points, including existing ancestors."""
    for p in (path, *path.parents):
        if p.exists() or p.is_symlink():
            st = p.lstat()
            if p.is_symlink() or getattr(st, "st_file_attributes", 0) & 0x400:
                raise AuditError("AMBIGUOUS_PATH", "Symlink/reparse paths are not supported; use a local hydrated copy")


def fingerprint(path):
    st = path.stat()
    return (st.st_size, st.st_mtime_ns, st.st_ino, st.st_dev)


class Reader:
    """Incremental decompressor; skipped block arrays are never materialised."""
    def __init__(self, f, size, compression, meter, cancel=lambda: False):
        if compression not in (1, 2, 3):
            raise AuditError("UNSUPPORTED_COMPRESSION", f"compression={compression}; native LZ4 (4) is not decoded")
        self.f, self.remaining, self.compression = f, size, compression
        self.meter, self.cancel = meter, cancel
        self.decoder = None if compression == 3 else zlib.decompressobj(31 if compression == 1 else 15)
        self.pending = b""
        self.buf = bytearray()
        self.decoded = 0
        self.ended = False

    def _fill(self):
        if self.cancel():
            raise Cancelled()
        if self.ended:
            return False
        if self.decoder is None:
            raw = self.f.read(min(BUFFER, self.remaining))
            self.meter["bytes_read"] += len(raw)
            self.remaining -= len(raw)
            if not raw:
                if self.remaining:
                    raise AuditError("CORRUPT_RECORD", "truncated raw payload")
                self.ended = True
                return False
            data = raw
            self.ended = self.remaining == 0
        else:
            raw = self.pending
            self.pending = b""
            if not raw and self.remaining:
                raw = self.f.read(min(BUFFER, self.remaining))
                self.meter["bytes_read"] += len(raw)
                self.remaining -= len(raw)
                if not raw:
                    raise AuditError("CORRUPT_COMPRESSION", "truncated compressed payload")
            try:
                data = self.decoder.decompress(raw, BUFFER)
            except zlib.error as e:
                raise AuditError("CORRUPT_COMPRESSION", "invalid compression/checksum") from e
            self.pending = self.decoder.unconsumed_tail
            if self.decoder.eof:
                if self.decoder.unused_data or self.pending or self.remaining:
                    raise AuditError("CORRUPT_COMPRESSION", "trailing compressed data or multiple streams")
                self.ended = True
            elif not data and not self.pending and not self.remaining:
                raise AuditError("CORRUPT_COMPRESSION", "compressed stream did not terminate")
        self.decoded += len(data)
        self.meter["bytes_decompressed"] += len(data)
        if self.decoded > MAX_NBT:
            raise AuditError("RESOURCE_LIMIT", "NBT exceeds 64 MiB")
        self.buf.extend(data)
        return bool(data) or not self.ended

    def read(self, n):
        while len(self.buf) < n:
            if not self._fill():
                raise AuditError("INVALID_NBT", "unexpected end of NBT")
        data = bytes(self.buf[:n])
        del self.buf[:n]
        return data

    def skip(self, n):
        if n < 0 or n > MAX_NBT:
            raise AuditError("RESOURCE_LIMIT", "invalid/oversized array")
        while n:
            step = min(n, BUFFER)
            self.read(step)
            n -= step

    def finish(self):
        if self.buf:
            raise AuditError("INVALID_NBT", "trailing NBT bytes")
        while not self.ended:
            self._fill()
            if self.buf:
                raise AuditError("INVALID_NBT", "trailing NBT bytes")


class NBT:
    def __init__(self, reader):
        self.r, self.count, self.values, self.types = reader, 0, {}, {}

    def string(self):
        n = struct.unpack(">H", self.r.read(2))[0]
        raw = self.r.read(n)
        try:
            # Java modified UTF-8 uses C0 80 for NUL and CESU-8 surrogate code units.
            return raw.replace(b"\xc0\x80", b"\0").decode("utf-8", "surrogatepass")
        except UnicodeError as e:
            raise AuditError("INVALID_NBT", "invalid modified UTF-8") from e

    def payload(self, kind, path, depth):
        self.count += 1
        if depth > 64 or self.count > MAX_TAGS:
            raise AuditError("RESOURCE_LIMIT", "NBT depth/tag budget exceeded")
        wanted = path in {("Status",), ("DataVersion",), ("xPos",), ("zPos",),
                          ("Level", "Status"), ("Level", "xPos"), ("Level", "zPos"),
                          ("Data", "DataVersion"), ("Data", "LevelName")}
        container = path in {("sections",), ("Level", "Sections"), ("Data",), ("Level",)}
        if wanted or container:
            if path in self.types:
                raise AuditError("INVALID_METADATA", "duplicate metadata key")
            self.types[path] = kind
        if kind in (1, 2, 3, 4, 5, 6):
            sizes = {1: 1, 2: 2, 3: 4, 4: 8, 5: 4, 6: 8}
            data = self.r.read(sizes[kind])
            if wanted:
                self.values[path] = struct.unpack({1: ">b", 2: ">h", 3: ">i", 4: ">q", 5: ">f", 6: ">d"}[kind], data)[0]
        elif kind == 8:
            value = self.string()
            if wanted:
                self.values[path] = value
        elif kind in (7, 11, 12):
            n = struct.unpack(">i", self.r.read(4))[0]
            if n < 0:
                raise AuditError("INVALID_NBT", "negative array length")
            self.r.skip(n * {7: 1, 11: 4, 12: 8}[kind])
        elif kind == 9:
            sub = self.r.read(1)[0]
            n = struct.unpack(">i", self.r.read(4))[0]
            if n < 0 or sub > 12 or (sub == 0 and n):
                raise AuditError("INVALID_NBT", "invalid list type/length")
            if n > MAX_TAGS:
                raise AuditError("RESOURCE_LIMIT", "list element budget exceeded")
            if sub in (1, 2, 3, 4, 5, 6):
                self.r.skip(n * {1: 1, 2: 2, 3: 4, 4: 8, 5: 4, 6: 8}[sub])
            else:
                for _ in range(n):
                    self.payload(sub, path + ("[]",), depth + 1)
        elif kind == 10:
            while True:
                sub = self.r.read(1)[0]
                if sub == 0:
                    break
                if sub > 12:
                    raise AuditError("INVALID_NBT", "unknown tag type")
                name = self.string()
                if len(name) > 1024:
                    raise AuditError("RESOURCE_LIMIT", "tag name exceeds metadata-reader budget")
                # Only root / legacy Level / level.dat Data paths need retention.
                child = path + (name,)
                self.payload(sub, child, depth + 1)
        else:
            raise AuditError("INVALID_NBT", "invalid tag payload")

    def parse(self):
        if self.r.read(1) != b"\x0a":
            raise AuditError("INVALID_NBT", "root is not a compound")
        self.string()
        self.payload(10, (), 0)
        self.r.finish()
        return self


def status_info(raw):
    if not isinstance(raw, str):
        return None, "missing_or_wrong_type"
    name = raw if ":" in raw else "minecraft:" + raw
    if name in ORDER:
        return name, "exact" if raw == name else "namespace_normalized"
    if name == "minecraft:liquid_carvers":
        return "minecraft:carvers", "legacy_alias_not_DataFixer_execution"
    return None, "unknown_status"


def satisfies(raw, required):
    normal, _ = status_info(raw)
    return None if normal is None else ORDER[normal] >= ORDER[required]


@dataclass(frozen=True)
class Plan:
    min_x: int = -768
    max_x: int = 768
    min_z: int = -384
    max_z: int = 384
    strip: int = 8
    inset: int = 32
    span: int = 1
    required: str = "minecraft:initialize_light"

    def xs(self):
        return (*range(self.min_x, self.min_x + self.strip), *range(self.max_x - self.strip, self.max_x))

    def dependencies(self, side, z):
        centre = (self.min_x * 16 + self.inset) // 16 if side == "west" else (self.max_x * 16 - self.inset) // 16
        full = set()
        for cx in range(centre - self.span, centre + self.span + 1):
            for cz in range(z - self.span, z + self.span + 1):
                for x in range(cx - 2, cx + 3):
                    for zz in range(cz - 2, cz + 3):
                        if self.min_x <= x < self.max_x and self.min_z <= zz < self.max_z:
                            full.add((x, zz))
        result = {p: "minecraft:full" for p in full}
        for x, zz in full:
            for xx in range(x - 1, x + 2):
                for zzz in range(zz - 1, zz + 2):
                    if self.min_x <= xx < self.max_x and self.min_z <= zzz < self.max_z:
                        result.setdefault((xx, zzz), "minecraft:initialize_light")
        return result

    def validate(self):
        if not 1 <= self.strip <= 128 or self.strip * 2 > self.max_x - self.min_x:
            raise AuditError("INVALID_ARGUMENT", "strip must be 1..128 chunks with non-overlapping strips")
        if not 1 <= self.inset <= 1024 or not 0 <= self.span <= 2:
            raise AuditError("INVALID_ARGUMENT", "inset=1..1024, entity span=0..2")
        for side in ("west", "east"):
            if not {x for x, _ in self.dependencies(side, 0)} <= set(self.xs()):
                raise AuditError("STRIP_TOO_NARROW", "strip omits dependencies; increase --strip-chunks")


class Store:
    def __init__(self, world, meter, cancel, hashes=False):
        self.world, self.region, self.meter, self.cancel = world, world / "region", meter, cancel
        self.hashes, self.files, self.handles = hashes, {}, OrderedDict()
        self.regions_seen, self.records_present = set(), 0
        self.changed, self.inventory_issues = [], []
        self.inventory_files = self.header_slots = 0
        self.missing_files, self.inventory_names = set(), set()
        self.plan = None
        self.inventory_complete = False
        self.progress = None

    def read(self, f, n):
        data = f.read(n)
        self.meter["bytes_read"] += len(data)
        return data

    def digest(self, path):
        h = hashlib.sha256()
        with path.open("rb") as f:
            while True:
                if self.cancel():
                    raise Cancelled()
                b = self.read(f, BUFFER)
                if not b:
                    break
                h.update(b)
        return h.hexdigest()

    def remember(self, path, header=None):
        if path not in self.files:
            no_links(path)
            self.files[path] = {"stat": fingerprint(path), "header": hashlib.sha256(header).hexdigest() if header is not None else None,
                                "hash": self.digest(path) if self.hashes else None}

    def inventory(self, plan):
        lo, hi = None, None
        self.plan = plan
        with os.scandir(self.region) as entries:
            for entry in entries:
                if self.cancel():
                    raise Cancelled()
                m = re.fullmatch(r"r\.(-?\d+)\.(-?\d+)\.mca", entry.name)
                if not m:
                    if entry.name.endswith(".mcr"):
                        if len(self.inventory_issues) < 1000:
                            self.inventory_issues.append({"file": entry.name, "reason": "UNSUPPORTED_MCR_STORAGE"})
                    continue
                rx, rz = map(int, m.groups())
                if rx * 32 >= plan.max_x or (rx + 1) * 32 <= plan.min_x or rz * 32 >= plan.max_z or (rz + 1) * 32 <= plan.min_z:
                    continue
                p = self.region / entry.name
                self.inventory_names.add(entry.name)
                self.inventory_files += 1
                if self.progress and self.inventory_files % 128 == 0:
                    self.progress({"phase": "inventory", "region_headers": self.inventory_files, "bytes_read": self.meter["bytes_read"]})
                if self.inventory_files > 8192:
                    raise AuditError("RESOURCE_LIMIT", "region inventory limit exceeded")
                try:
                    no_links(p)
                    with p.open("rb") as f:
                        header = self.read(f, 8192)
                    self.remember(p, header)
                    if not header and p.stat().st_size == 0:
                        continue
                    if len(header) != 8192:
                        raise AuditError("CORRUPT_REGION_HEADER", "header shorter than 8192 bytes")
                    self.header_slots += 1024
                    for i in range(1024):
                        x, z = rx * 32 + i % 32, rz * 32 + i // 32
                        if plan.min_x <= x < plan.max_x and plan.min_z <= z < plan.max_z and struct.unpack_from(">I", header, 4 * i)[0]:
                            lo, hi = z if lo is None else min(lo, z), z + 1 if hi is None else max(hi, z + 1)
                except (AuditError, OSError) as e:
                    self.inventory_issues.append({"file": entry.name, "reason": e.category if isinstance(e, AuditError) else "INACCESSIBLE_REGION"})
        # Any unreadable inventory makes available extent uncertain: never narrow it silently.
        self.inventory_complete = True
        return (plan.min_z, plan.max_z) if self.inventory_issues or lo is None else (lo, hi)

    def cache(self, key, value):
        self.handles[key] = value
        if len(self.handles) > 8:
            old = self.handles.popitem(last=False)[1]
            if not isinstance(old, AuditError):
                old[0].close()

    def region_handle(self, rx, rz):
        key = (rx, rz)
        if key in self.handles:
            value = self.handles.pop(key)
            self.handles[key] = value
            if isinstance(value, AuditError):
                raise AuditError(value.category, str(value))
            return value
        p = self.region / f"r.{rx}.{rz}.mca"
        no_links(p)
        try:
            f = p.open("rb")
        except FileNotFoundError as e:
            self.missing_files.add(p)
            error = AuditError("MISSING_REGION", "region file absent")
            self.cache(key, error)
            raise error from e
        except OSError as e:
            error = AuditError("INACCESSIBLE_REGION", "region cannot be read")
            self.cache(key, error)
            raise error from e
        self.regions_seen.add(key)
        try:
            head = self.read(f, 8192)
            self.remember(p, head)
            if not head and p.stat().st_size == 0:
                raise AuditError("EMPTY_REGION_FILE", "present zero-byte region; no saved records")
            if len(head) != 8192:
                raise AuditError("CORRUPT_REGION_HEADER", "short region header")
            size = p.stat().st_size
            intervals = []
            overlaps = set()
            for i in range(1024):
                loc = struct.unpack_from(">I", head, i * 4)[0]
                off, n = loc >> 8, loc & 255
                if off >= 2 and n:
                    intervals.append((off, off + n, i))
            end, previous = -1, None
            for start, stop, i in sorted(intervals):
                if start < end:
                    overlaps.update((previous, i))
                if stop > end:
                    end, previous = stop, i
            value = (f, head, size, overlaps)
        except BaseException as error:
            f.close()
            if isinstance(error, AuditError):
                self.cache(key, AuditError(error.category, str(error)))
            raise
        self.cache(key, value)
        return value

    def chunk(self, x, z, requested):
        row = {"x": x, "z": z, "region": [x // 32, z // 32], "region_present": None,
               "record_present": None, "nbt_valid": None, "persisted_status": None,
               "requested_status": requested, "saved_status_satisfies_requested": None,
               "runtime_ready": "unknown"}
        try:
            f, head, size, overlap = self.region_handle(x // 32, z // 32)
            row["region_present"] = True
            i = x % 32 + (z % 32) * 32
            loc = struct.unpack_from(">I", head, 4 * i)[0]
            if loc == 0:
                row["record_present"] = False
                raise AuditError("MISSING_CHUNK", "location table slot absent")
            row["record_present"] = True
            self.records_present += 1
            off, n = loc >> 8, loc & 255
            if off < 2 or n == 0 or (off + n) * 4096 > size or i in overlap:
                raise AuditError("CORRUPT_ALLOCATION", "invalid, truncated or overlapping sector allocation")
            f.seek(off * 4096)
            pre = self.read(f, 5)
            if len(pre) != 5:
                raise AuditError("CORRUPT_RECORD", "short record prefix")
            length, mode = struct.unpack(">IB", pre)
            if length < 1 or length + 4 > n * 4096:
                raise AuditError("CORRUPT_RECORD", "record length outside allocation")
            external = bool(mode & 128)
            compression = mode & 127
            row["compression"] = compression
            row["external"] = external
            if external:
                if length != 1:
                    raise AuditError("CORRUPT_RECORD", "external stub has inline payload")
                p = self.region / f"c.{x}.{z}.mcc"
                try:
                    no_links(p)
                    self.remember(p)
                    if p.stat().st_size > MAX_COMPRESSED:
                        raise AuditError("RESOURCE_LIMIT", "external payload exceeds 32 MiB")
                    with p.open("rb") as ef:
                        parsed = NBT(Reader(ef, p.stat().st_size, compression, self.meter, self.cancel)).parse()
                except FileNotFoundError as e:
                    self.missing_files.add(p)
                    raise AuditError("MISSING_EXTERNAL", "external chunk payload absent") from e
                except OSError as e:
                    raise AuditError("INACCESSIBLE_EXTERNAL", "external chunk payload unreadable") from e
            else:
                parsed = NBT(Reader(f, length - 1, compression, self.meter, self.cancel)).parse()
            row["nbt_valid"] = True
            legacy = ("Level", "Status") in parsed.types
            prefix = ("Level",) if legacy else ()
            if ("Status",) in parsed.types and ("Level", "Status") in parsed.types:
                raise AuditError("INVALID_METADATA", "ambiguous root and legacy statuses")
            value = parsed.values.get(prefix + ("Status",))
            raw = value if isinstance(value, str) else None
            row["status_tag_type"] = parsed.types.get(prefix + ("Status",))
            if row["status_tag_type"] is not None and row["status_tag_type"] != 8:
                raise AuditError("INVALID_METADATA", "Status must be a string tag")
            row["persisted_status"] = raw
            value = parsed.values.get(("DataVersion",))
            row["data_version"] = value if type(value) is int else None
            row["legacy_layout"] = legacy
            coords = (parsed.values.get(prefix + ("xPos",)), parsed.values.get(prefix + ("zPos",)))
            if coords != (x, z) or any(parsed.types.get(prefix + (key,)) != 3 for key in ("xPos", "zPos")):
                raise AuditError("COORDINATE_MISMATCH", "saved chunk coordinates absent or different")
            section = ("Level", "Sections") if legacy else ("sections",)
            row["sections_list_present"] = parsed.types.get(section) == 9
            normal, mapping = status_info(raw)
            row["interpreted_status"], row["status_interpretation"] = normal, mapping
            if normal is None:
                raise AuditError("UNKNOWN_STATUS" if raw is not None else "MISSING_STATUS", "unrecognised/absent persisted status")
            if not row["sections_list_present"]:
                raise AuditError("INVALID_METADATA", "missing sections list; not runtime-proof compatible")
            row["saved_status_satisfies_requested"] = satisfies(raw, requested)
            if row["data_version"] is not None and row["data_version"] > 4440:
                raise AuditError("UNSUPPORTED_DATA_VERSION", "newer than pinned Minecraft 1.21.8 DataVersion 4440")
            row["category"] = "SAVED_STATUS_SUFFICIENT" if row["saved_status_satisfies_requested"] else "INCOMPLETE"
            row["reason"] = "saved status only; runtime conditions unknown" if row["saved_status_satisfies_requested"] else f"stored={raw}; required={requested}"
        except AuditError as e:
            row["category"], row["reason"] = e.category, str(e)
            if e.category == "EMPTY_REGION_FILE":
                row["region_present"], row["record_present"] = True, False
            elif e.category == "MISSING_REGION":
                row["region_present"], row["record_present"] = False, False
            elif e.category not in ("INACCESSIBLE_REGION", "AMBIGUOUS_PATH"):
                row["region_present"] = True
            if e.category in ("INVALID_NBT", "CORRUPT_COMPRESSION"):
                row["nbt_valid"] = False
        except OSError:
            row["category"], row["reason"] = "INACCESSIBLE_RECORD", "record I/O failed"
        return row

    def close(self):
        for value in self.handles.values():
            if not isinstance(value, AuditError):
                value[0].close()
        self.handles.clear()

    def verify(self):
        for p in self.missing_files:
            if p.exists():
                self.changed.append(p.name)
        if self.plan and self.inventory_complete:
            current = set()
            with os.scandir(self.region) as entries:
                for entry in entries:
                    m = re.fullmatch(r"r\.(-?\d+)\.(-?\d+)\.mca", entry.name)
                    if m:
                        rx, rz = map(int, m.groups())
                        if rx*32 < self.plan.max_x and (rx+1)*32 > self.plan.min_x and rz*32 < self.plan.max_z and (rz+1)*32 > self.plan.min_z:
                            current.add(entry.name)
            if current != self.inventory_names:
                self.changed.append("region inventory changed")
        for p, before in self.files.items():
            try:
                no_links(p)
                changed = fingerprint(p) != before["stat"]
                if before["header"] is not None:
                    with p.open("rb") as f:
                        changed |= hashlib.sha256(self.read(f, 8192)).hexdigest() != before["header"]
                if self.hashes:
                    changed |= self.digest(p) != before["hash"]
                if changed:
                    self.changed.append(p.name)
            except (OSError, AuditError):
                self.changed.append(p.name)


def write_jsonl(f, data):
    f.write(json.dumps(data, ensure_ascii=True, separators=(",", ":"), allow_nan=False) + "\n")


def run(args, progress=None, cancelled=lambda: False):
    started = time.monotonic()
    world_raw = Path(args.world).expanduser().absolute()
    no_links(world_raw)
    world = world_raw.resolve(strict=True)
    out_raw = Path(args.output).expanduser().absolute()
    no_links(out_raw)
    out = out_raw.resolve()
    if out == world or world in out.parents:
        raise AuditError("UNSAFE_OUTPUT", "output must be outside the world directory")
    if not args.offline_copy:
        raise AuditError("OFFLINE_ACK_REQUIRED", "use --offline-copy only for a stopped-world backup/snapshot")
    if not world.is_dir() or not (world / "level.dat").is_file() or not (world / "region").is_dir():
        raise AuditError("INVALID_WORLD", "select a world root containing level.dat and Overworld region/")
    if args.subset and (args.z_min_chunk is None or args.z_max_chunk is None):
        raise AuditError("SUBSET_RANGE_REQUIRED", "subset audits require explicit --z-min-chunk and --z-max-chunk")
    plan = Plan(strip=args.strip_chunks, inset=args.arrival_inset_blocks, span=args.entity_span_chunks,
                required="minecraft:" + args.require_status.removeprefix("minecraft:"))
    plan.validate()
    meter = Counter(bytes_read=0, bytes_decompressed=0)
    cancel = lambda: cancelled() or bool(args.cancel_file and Path(args.cancel_file).exists())
    store = Store(world, meter, lambda: False, args.verify_inputs)
    level = world / "level.dat"
    store.remember(level)
    if level.stat().st_size > MAX_COMPRESSED:
        raise AuditError("RESOURCE_LIMIT", "level.dat exceeds metadata budget")
    with level.open("rb") as f:
        parsed = NBT(Reader(f, level.stat().st_size, 1, meter)).parse()
    if parsed.types.get(("Data",)) != 10 or parsed.types.get(("Data", "DataVersion")) != 3:
        raise AuditError("INVALID_WORLD", "level.dat lacks Data compound/integer DataVersion; unsupported legacy world metadata")
    world_id = store.digest(level)[:16]
    out.mkdir(parents=True, exist_ok=False)
    store.cancel = cancel
    store.progress = progress
    own_trace = not tracemalloc.is_tracing()
    if own_trace:
        tracemalloc.start()
    counts, exact, versions, failures, problems, routes = Counter(), Counter(), Counter(), Counter(), [], Counter()
    range_info, ring = None, {}
    checked, complete, cancelled_flag, error = 0, False, False, None
    last_progress = 0.0
    samples = []
    route_count = 0
    max_ring = 0
    try:
        with (out / "chunks.jsonl").open("x", encoding="utf-8") as chunks, (out / "problems.jsonl").open("x", encoding="utf-8") as pf, (out / "routes.jsonl").open("x", encoding="utf-8") as rf:
            available = store.inventory(plan)
            lo = available[0] if args.z_min_chunk is None else args.z_min_chunk
            hi = available[1] if args.z_max_chunk is None else args.z_max_chunk
            if not plan.min_z <= lo < hi <= plan.max_z:
                raise AuditError("INVALID_RANGE", "chunk Z range must be nonempty and inside [-384,384)")
            halo = plan.span + 3
            scan_lo, scan_hi = max(plan.min_z, lo - halo), min(plan.max_z, hi + halo)
            range_info = {"requested_chunk_z": [lo, hi], "scanned_chunk_z": [scan_lo, scan_hi],
                          "observed_available_chunk_z": list(available), "upper_bounds_exclusive": True}
            xs = plan.xs()
            for z in range(scan_lo, scan_hi):
                row = {}
                ring[z] = row
                for x in xs:
                    if cancel() or args.max_chunks is not None and checked >= args.max_chunks:
                        raise Cancelled()
                    item = store.chunk(x, z, plan.required)
                    row[x] = item
                    write_jsonl(chunks, item)
                    checked += 1
                    max_ring = max(max_ring, sum(len(r) for r in ring.values()))
                    if item["record_present"]:
                        versions[str(item.get("data_version", "unknown"))] += 1
                    counts[item["category"]] += 1
                    if item["persisted_status"] is not None:
                        exact[str(item["persisted_status"])] += 1
                    if item["category"] != "SAVED_STATUS_SUFFICIENT":
                        write_jsonl(pf, item)
                        if len(problems) < 100:
                            problems.append(item)
                    if len(samples) < 8:
                        samples.append({k: item[k] for k in ("x", "z", "category", "persisted_status")})
                # The last Z halo is present before evaluating a route; retain only a nine-row window.
                final_z = min(hi - 1, z - halo)
                if z == scan_hi - 1:
                    final_z = hi - 1
                next_z = lo + route_count
                while next_z <= final_z:
                    availability = {}
                    failed = []
                    for side in ("west", "east"):
                        required = plan.dependencies(side, next_z)
                        bad = []
                        for (xx, zz), need in sorted(required.items()):
                            item = ring.get(zz, {}).get(xx)
                            ok = item is not None and item["category"] in ("SAVED_STATUS_SUFFICIENT", "INCOMPLETE") and satisfies(item["persisted_status"], need) is True
                            if not ok:
                                bad.append({"x": xx, "z": zz, "required": need,
                                            "stored": item["persisted_status"] if item else None,
                                            "reason": item["category"] if item else "NOT_AUDITED"})
                                failures[need] += 1
                        availability[side] = not bad
                        failed.extend(bad)
                    both = availability["west"] and availability["east"]
                    routes["both_saved_requirements_satisfied" if both else "blocked"] += 1
                    routes["west_saved_sufficient" if availability["west"] else "west_blocked"] += 1
                    routes["east_saved_sufficient" if availability["east"] else "east_blocked"] += 1
                    write_jsonl(rf, {"centre_chunk_z": next_z, "west_saved_sufficient": availability["west"],
                                    "east_saved_sufficient": availability["east"], "runtime_ready": "unknown",
                                    "failure_count": len(failed), "failures": failed})
                    route_count += 1
                    next_z += 1
                keep = lo + route_count - halo
                for old in [zz for zz in ring if zz < keep]:
                    del ring[old]
                max_ring = max(max_ring, sum(len(r) for r in ring.values()))
                now = time.monotonic()
                if progress and now - last_progress >= 0.5:
                    progress({"phase": "scan", "chunks": checked, "regions": len(store.regions_seen), "z": z, "categories": dict(counts)})
                    last_progress = now
            complete = route_count == hi - lo and not store.inventory_issues
    except (Cancelled, KeyboardInterrupt):
        cancelled_flag = True
    except (AuditError, OSError) as e:
        error = {"category": e.category if isinstance(e, AuditError) else "OUTPUT_OR_IO_ERROR", "reason": str(e) if isinstance(e, AuditError) else "I/O failed; report is incomplete"}
    finally:
        store.close()
        verification_complete = store.inventory_complete
        try:
            store.verify()
        except (Cancelled, KeyboardInterrupt):
            verification_complete = False
            cancelled_flag = True
            complete = False
        if store.changed:
            complete = False
        peak = tracemalloc.get_traced_memory()[1]
        if own_trace:
            tracemalloc.stop()
    report = {
        "audit_schema_version": SCHEMA, "tool": {"name": "HJ Earth Border Audit", "version": VERSION, "core_reference": CORE},
        "timestamp_utc": datetime.now(timezone.utc).isoformat(),
        "world": {"snapshot_fingerprint": world_id, "identity_kind": "truncated SHA-256 of level.dat; not a stable world UUID", "storage": "Overworld region/", "level_data_version": parsed.values.get(("Data", "DataVersion")), "subset_declared": args.subset},
        "state": "cancelled" if cancelled_flag else "error" if error else "complete" if complete else "incomplete",
        "coverage_complete": complete, "range": range_info,
        "boundaries_blocks": {"x": [-12288, 12288], "z": [-6144, 6144], "upper_exclusive": True},
        "strip": {"width_chunks_each_side": plan.strip, "width_blocks_each_side": plan.strip * 16,
                  "arrival_inset_blocks": plan.inset, "entity_span_chunks": plan.span,
                  "simulation_full_halo": 2, "native_loading_halo": 1,
                  "reason": "Core 0.18.4 conservative union of possible entity centres + native FULL simulation halo + INITIALIZE_LIGHT loading dependency; outside canonical cells excluded by protection", "not_an_exact_runtime_group_proof": True},
        "requested_status": plan.required,
        "examined": {"inventory_region_files": store.inventory_files, "inventory_header_slots": store.header_slots,
                     "strip_region_files_opened": len(store.regions_seen), "strip_chunk_slots": checked,
                     "present_chunk_records": store.records_present},
        "counts_by_category": dict(sorted(counts.items())), "counts_by_exact_persisted_status": dict(sorted(exact.items())),
        "counts_by_chunk_data_version": dict(sorted(versions.items())),
        "status_coverage": {"unknown_metadata_slots": sum(n for k,n in counts.items() if k not in {"SAVED_STATUS_SUFFICIENT", "INCOMPLETE", "MISSING_REGION", "MISSING_CHUNK", "EMPTY_REGION_FILE"}), "scan_complete_does_not_imply_all_statuses_known": True},
        "paired_availability": {"route_rows_examined": route_count, **dict(routes), "guarantees_runtime_arrival": False},
        "dependency_status_failures": dict(failures), "problem_examples": problems, "problem_examples_limit": 100,
        "all_problem_records": "problems.jsonl", "all_chunks": "chunks.jsonl", "all_paired_routes": "routes.jsonl",
        "inventory_issues": store.inventory_issues, "error": error,
        "uncertain_conditions": RUNTIME_UNKNOWN + ["world is offline: user assertion, not a process-lock proof", "DataFixer aliases are conservative interpretations; original status is retained", "unprovided subset files may exist in the original world" if args.subset else "no claim about geography beyond the observed on-disk extent"],
        "read_only": {"world_opens": "rb only", "source_write_operations": 0, "source_files_observed": len(store.files),
                      "verification_complete": verification_complete,
                      "verification": "full SHA-256 + stat + header" if args.verify_inputs else "stat + header; not a full content hash",
                      "changed_files": store.changed, "no_change_observed": not store.changed, "live_snapshot_consistency_guaranteed": False},
        "resources": {**dict(meter), "duration_seconds": round(time.monotonic() - started, 4),
                      "python_tracemalloc_peak_bytes": peak, "max_ring_chunk_results": max_ring,
                      "open_region_handle_limit": 8, "nbt_uncompressed_limit_bytes": MAX_NBT,
                      "stream_buffer_bytes": BUFFER, "tag_limit": MAX_TAGS},
        "example_samples": samples,
    }
    (out / "summary.json").write_text(json.dumps(report, indent=2, ensure_ascii=True, allow_nan=False) + "\n", encoding="utf-8")
    text = [f"HJ Earth Border Audit {VERSION} (Core {CORE}) — {report['state'].upper()}",
            f"Snapshot: {world_id}; paths/player data/seed omitted.",
            f"Range: {range_info}; strip {plan.strip} chunks/coast; requested {plan.required}.",
            f"Examined {checked} strip slots / {store.records_present} records / {len(store.regions_seen)} region files.",
            "Exact persisted statuses: " + json.dumps(dict(exact), sort_keys=True),
            "Categories: " + json.dumps(dict(counts), sort_keys=True), "Paired routes: " + json.dumps(dict(routes), sort_keys=True),
            f"Read {meter['bytes_read']} bytes; decompressed {meter['bytes_decompressed']} bytes; {report['resources']['duration_seconds']} s; Python allocation peak {peak} bytes.",
            f"Read-only rb opens; source changes observed: {len(store.changed)}; verification: {report['read_only']['verification']}.",
            "FULL is persisted status, NOT proof of entity ticking, collision, client receipt or rendering.",
            "CARVERS precedes FEATURES and INITIALIZE_LIGHT; this tool NEVER completes or changes it.",
            "Cancellation/errors/inventory uncertainty make coverage incomplete. See JSON/JSONL for exact coordinates."]
    (out / "summary.txt").write_text("\n".join(text) + "\n", encoding="utf-8")
    return report


def parser():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument("--world", required=True, help="offline world root with level.dat and region/")
    p.add_argument("--output", required=True, help="NEW report directory, outside the world")
    p.add_argument("--offline-copy", action="store_true", help="assert this is a stopped-world copy or immutable snapshot")
    p.add_argument("--subset", action="store_true", help="files are only a subset; requires explicit Z bounds")
    p.add_argument("--z-min-chunk", type=int)
    p.add_argument("--z-max-chunk", type=int, help="exclusive upper bound")
    p.add_argument("--strip-chunks", type=int, default=8)
    p.add_argument("--arrival-inset-blocks", type=int, default=32)
    p.add_argument("--entity-span-chunks", type=int, default=1, help="conservative possible centre offset, 0..2")
    p.add_argument("--require-status", choices=STATUSES, default="initialize_light")
    p.add_argument("--verify-inputs", action="store_true", help="also hash observed source files before/after (extra I/O)")
    p.add_argument("--cancel-file", help="stop cleanly if this file exists")
    p.add_argument("--max-chunks", type=int, help="intentional small sample budget; reports incomplete/cancelled")
    return p


def main(argv=None):
    args = parser().parse_args(argv)
    if args.max_chunks is not None and args.max_chunks < 1:
        parser().error("--max-chunks must be positive")
    try:
        report = run(args, lambda d: print("Progress " + json.dumps(d, sort_keys=True), file=sys.stderr))
    except (AuditError, OSError, KeyboardInterrupt, Cancelled) as e:
        print(f"Audit not started/completed: {getattr(e, 'category', type(e).__name__)}: {str(e) if isinstance(e, AuditError) else 'check offline path/output permissions'}", file=sys.stderr)
        return 130 if isinstance(e, (KeyboardInterrupt, Cancelled)) else 2
    print(f"{report['state'].upper()}: {report['examined']['strip_chunk_slots']} slots; reports written outside world.")
    if report["state"] == "cancelled":
        return 130
    if not report["coverage_complete"]:
        return 2
    bad = set(report["counts_by_category"]) - {"SAVED_STATUS_SUFFICIENT"}
    return 1 if bad or report["paired_availability"].get("blocked", 0) else 0


if __name__ == "__main__":
    sys.exit(main())
