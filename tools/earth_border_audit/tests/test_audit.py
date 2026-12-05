"""Independent synthetic Anvil writer; the writer never calls the audit parser/codec."""
import gzip
import hashlib
import importlib.util
import io
import json
import os
from pathlib import Path
import struct
import subprocess
import sys
import tempfile
import unittest
from unittest.mock import patch
import zlib

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT))
import earth_border_audit as audit


def string(s):
    b = s.encode()
    return struct.pack(">H", len(b)) + b


def named(kind, name, payload):
    return bytes([kind]) + string(name) + payload


def integer(name, n):
    return named(3, name, struct.pack(">i", n))


def chunk_nbt(x, z, status="minecraft:full", legacy=False, extra=b"", version=4440):
    body = named(8, "Status", string(status)) + integer("xPos", x) + integer("zPos", z)
    body += named(9, "Sections" if legacy else "sections", b"\x0a\x00\x00\x00\x00") + extra
    if legacy:
        body = named(10, "Level", body + b"\0")
    return b"\x0a\0\0" + integer("DataVersion", version) + body + b"\0"


def world(path):
    path.mkdir()
    (path / "region").mkdir()
    data = b"\x0a\0\0" + named(10, "Data", integer("DataVersion", 4440) + named(8, "LevelName", string("Synthetic Private Name")) + b"\0") + b"\0"
    (path / "level.dat").write_bytes(gzip.compress(data))
    return path


def region(path, records):
    """records[(cx,cz)] = raw NBT, or (compression, precompressed payload, external)."""
    if not records:
        raise ValueError("provide a region coordinate via a record")
    coords = next(iter(records))
    rx, rz = coords[0] // 32, coords[1] // 32
    header, parts, off = bytearray(8192), [], 2
    for (x, z), content in records.items():
        assert (x // 32, z // 32) == (rx, rz)
        if isinstance(content, tuple):
            compression, payload, external = content
        else:
            compression, payload, external = 2, zlib.compress(content), False
        if external:
            (path / "region" / f"c.{x}.{z}.mcc").write_bytes(payload)
            payload = b""
        body = struct.pack(">I", len(payload) + 1) + bytes([compression | (128 if external else 0)]) + payload
        sectors = (len(body) + 4095) // 4096
        slot = x % 32 + (z % 32) * 32
        struct.pack_into(">I", header, slot * 4, (off << 8) | sectors)
        parts.append(body + b"\0" * (sectors * 4096 - len(body)))
        off += sectors
    p = path / "region" / f"r.{rx}.{rz}.mca"
    p.write_bytes(header + b"".join(parts))
    return p


def complete_strips(path, lo=-4, hi=5, status="minecraft:full"):
    groups = {}
    for z in range(lo, hi):
        for x in audit.Plan().xs():
            groups.setdefault((x // 32, z // 32), {})[(x, z)] = chunk_nbt(x, z, status)
    for records in groups.values():
        region(path, records)


def hashes(path):
    return {p.relative_to(path).as_posix(): hashlib.sha256(p.read_bytes()).hexdigest()
            for p in path.rglob("*") if p.is_file()}


def independent_fixture_metadata(raw):
    """Small full-materialising golden-reader for writer validation, independent of streaming audit NBT."""
    f = io.BytesIO(raw)
    def text():
        return f.read(struct.unpack(">H", f.read(2))[0]).decode()
    def payload(t):
        if t == 3:
            return struct.unpack(">i", f.read(4))[0]
        if t == 8:
            return text()
        if t == 9:
            sub, count = struct.unpack(">Bi", f.read(5))
            return [payload(sub) for _ in range(count)]
        if t == 10:
            obj = {}
            while True:
                sub = f.read(1)[0]
                if not sub:
                    return obj
                key = text()
                obj[key] = payload(sub)
        raise AssertionError(t)
    assert f.read(1) == b"\x0a"
    text()
    result = payload(10)
    assert f.read() == b""
    return result


class AuditTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory(prefix="hj-audit-")
        self.addCleanup(self.temp.cleanup)
        self.root = Path(self.temp.name).resolve()
        self.world = world(self.root / "world")

    def args(self, *more):
        return audit.parser().parse_args(["--world", str(self.world), "--output", str(self.root / "report"),
                                         "--offline-copy", "--z-min-chunk", "0", "--z-max-chunk", "1", *more])

    def one(self, raw=None, x=-768, z=0, compression=None):
        region(self.world, {(x, z): raw if compression is None else compression} if raw is not None or compression else {(x, z): chunk_nbt(x, z)})
        meter = {"bytes_read": 0, "bytes_decompressed": 0}
        store = audit.Store(self.world, meter, lambda: False)
        try:
            return store.chunk(x, z, "minecraft:initialize_light")
        finally:
            store.close()

    def test_full_is_not_runtime_ready(self):
        r = self.one()
        self.assertEqual(r["category"], "SAVED_STATUS_SUFFICIENT")
        self.assertEqual(r["runtime_ready"], "unknown")
        self.assertTrue(r["nbt_valid"])

    def test_carvers_initialize_light_regression(self):
        r = self.one(chunk_nbt(-768, 0, "minecraft:carvers"))
        self.assertEqual(r["category"], "INCOMPLETE")
        self.assertIn("stored=minecraft:carvers; required=minecraft:initialize_light", r["reason"])
        self.assertTrue(r["record_present"])

    def test_all_native_statuses(self):
        for i, status in enumerate(audit.STATUSES):
            self.assertEqual(audit.satisfies("minecraft:" + status, "minecraft:initialize_light"), i >= 8)

    def test_legacy_alias_retains_original(self):
        r = self.one(chunk_nbt(-768, 0, "liquid_carvers", legacy=True, version=2860))
        self.assertEqual(r["persisted_status"], "liquid_carvers")
        self.assertEqual(r["interpreted_status"], "minecraft:carvers")
        self.assertTrue(r["legacy_layout"])
        self.assertEqual(r["category"], "INCOMPLETE")

    def test_unknown_status(self):
        self.assertEqual(self.one(chunk_nbt(-768, 0, "future:unknown"))["category"], "UNKNOWN_STATUS")

    def test_future_data_version(self):
        self.assertEqual(self.one(chunk_nbt(-768, 0, version=9999))["category"], "UNSUPPORTED_DATA_VERSION")

    def test_missing_slot_in_present_file(self):
        region(self.world, {(-767, 0): chunk_nbt(-767, 0)})
        r = self.one(x=-768)
        # one() writes a full record; independently request the absent neighbouring slot.
        store = audit.Store(self.world, {"bytes_read": 0, "bytes_decompressed": 0}, lambda: False)
        try:
            r = store.chunk(-766, 0, "minecraft:full")
            self.assertEqual(r["category"], "MISSING_CHUNK")
            self.assertTrue(r["region_present"])
            self.assertFalse(r["record_present"])
        finally:
            store.close()

    def test_missing_region(self):
        s = audit.Store(self.world, {"bytes_read": 0}, lambda: False)
        r = s.chunk(767, 0, "minecraft:full")
        self.assertEqual(r["category"], "MISSING_REGION")
        self.assertFalse(r["region_present"])

    def test_invalid_nbt(self):
        self.assertEqual(self.one(b"\x00")["category"], "INVALID_NBT")

    def test_invalid_compression(self):
        self.assertEqual(self.one(compression=(2, b"not zlib", False))["category"], "CORRUPT_COMPRESSION")

    def test_compression_checksum(self):
        b = bytearray(zlib.compress(chunk_nbt(-768, 0)))
        b[-1] ^= 255
        self.assertEqual(self.one(compression=(2, bytes(b), False))["category"], "CORRUPT_COMPRESSION")

    def test_gzip(self):
        self.assertEqual(self.one(compression=(1, gzip.compress(chunk_nbt(-768, 0)), False))["category"], "SAVED_STATUS_SUFFICIENT")

    def test_uncompressed(self):
        self.assertEqual(self.one(compression=(3, chunk_nbt(-768, 0), False))["category"], "SAVED_STATUS_SUFFICIENT")

    def test_unsupported_lz4_distinct(self):
        self.assertEqual(self.one(compression=(4, b"not decoded", False))["category"], "UNSUPPORTED_COMPRESSION")

    def test_external_mcc(self):
        self.assertEqual(self.one(compression=(2, zlib.compress(chunk_nbt(-768, 0)), True))["category"], "SAVED_STATUS_SUFFICIENT")

    def test_missing_external(self):
        region(self.world, {(-768, 0): (2, b"", True)})
        (self.world / "region" / "c.-768.0.mcc").unlink()
        s = audit.Store(self.world, {"bytes_read": 0}, lambda: False)
        try:
            self.assertEqual(s.chunk(-768, 0, "minecraft:full")["category"], "MISSING_EXTERNAL")
        finally:
            s.close()

    def test_negative_coordinates(self):
        r = self.one(chunk_nbt(-768, -1), -768, -1)
        self.assertEqual(r["region"], [-24, -1])
        self.assertEqual(r["category"], "SAVED_STATUS_SUFFICIENT")

    def test_coordinate_mismatch(self):
        self.assertEqual(self.one(chunk_nbt(767, 0))["category"], "COORDINATE_MISMATCH")

    def test_zero_length_region_is_present_but_empty(self):
        (self.world / "region" / "r.-24.0.mca").touch()
        store = audit.Store(self.world, {"bytes_read": 0}, lambda: False)
        try:
            r = store.chunk(-768, 0, "minecraft:full")
            self.assertEqual(r["category"], "EMPTY_REGION_FILE")
            self.assertTrue(r["region_present"])
            self.assertFalse(r["record_present"])
        finally:
            store.close()

    def test_short_header(self):
        p = self.world / "region" / "r.-24.0.mca"
        p.write_bytes(b"\0" * 4096)
        s = audit.Store(self.world, {"bytes_read": 0}, lambda: False)
        try:
            self.assertEqual(s.chunk(-768, 0, "minecraft:full")["category"], "CORRUPT_REGION_HEADER")
        finally:
            s.close()

    def test_corrupt_allocation(self):
        p = region(self.world, {(-768, 0): chunk_nbt(-768, 0)})
        with p.open("r+b") as f:
            f.write(struct.pack(">I", (9999 << 8) | 1))
        s = audit.Store(self.world, {"bytes_read": 0}, lambda: False)
        try:
            self.assertEqual(s.chunk(-768, 0, "minecraft:full")["category"], "CORRUPT_ALLOCATION")
        finally:
            s.close()

    def test_overlapping_allocations(self):
        p = region(self.world, {(-768, 0): chunk_nbt(-768, 0)})
        with p.open("r+b") as f:
            first = f.read(4)
            f.write(first)
        s = audit.Store(self.world, {"bytes_read": 0}, lambda: False)
        try:
            self.assertEqual(s.chunk(-768, 0, "minecraft:full")["category"], "CORRUPT_ALLOCATION")
        finally:
            s.close()

    def test_negative_array_rejected(self):
        extra = named(7, "array", struct.pack(">i", -1))
        self.assertEqual(self.one(chunk_nbt(-768, 0, extra=extra))["category"], "INVALID_NBT")

    def test_decoded_byte_limit_is_not_corruption(self):
        with patch.object(audit, "MAX_NBT", 64):
            self.assertEqual(self.one()["category"], "RESOURCE_LIMIT")

    def test_tag_budget_is_not_corruption(self):
        with patch.object(audit, "MAX_TAGS", 2):
            self.assertEqual(self.one()["category"], "RESOURCE_LIMIT")

    def test_null_status_is_metadata_error(self):
        raw = b"\x0a\0\0" + integer("Status", 0) + b"\0"
        self.assertEqual(self.one(raw)["category"], "INVALID_METADATA")

    def test_missing_status_is_distinct(self):
        raw = b"\x0a\0\0" + integer("xPos", -768) + integer("zPos", 0) + b"\0"
        self.assertEqual(self.one(raw)["category"], "MISSING_STATUS")

    def test_nested_status_does_not_override_root(self):
        extra = named(9, "objects", b"\x0a\0\0\0\x01" + named(8, "Status", string("evil:value")) + b"\0")
        self.assertEqual(self.one(chunk_nbt(-768, 0, extra=extra))["persisted_status"], "minecraft:full")

    def test_duplicate_status_rejected(self):
        extra = named(8, "Status", string("minecraft:carvers"))
        self.assertEqual(self.one(chunk_nbt(-768, 0, extra=extra))["category"], "INVALID_METADATA")

    def test_trailing_nbt_rejected(self):
        self.assertEqual(self.one(chunk_nbt(-768, 0) + b"junk")["category"], "INVALID_NBT")

    def test_trailing_compressed_stream_rejected(self):
        self.assertEqual(self.one(compression=(2, zlib.compress(chunk_nbt(-768, 0)) + zlib.compress(b"more"), False))["category"], "CORRUPT_COMPRESSION")

    def test_independent_golden_decode(self):
        for legacy in (False, True):
            raw = chunk_nbt(-768, -276, "minecraft:carvers", legacy)
            independent = independent_fixture_metadata(raw)
            d = independent["Level"] if legacy else independent
            self.assertEqual((d["xPos"], d["zPos"], d["Status"]), (-768, -276, "minecraft:carvers"))
            row = self.one(raw, -768, -276)
            self.assertEqual(row["persisted_status"], d["Status"])

    def test_literal_golden_without_writer_encoding(self):
        raw = bytes.fromhex("0a000003000b4461746156657273696f6e00001158"
                            "080006537461747573000e6d696e6563726166743a66756c6c"
                            "03000478506f73fffffd000300047a506f7300000000"
                            "09000873656374696f6e730a0000000000")
        self.assertEqual(independent_fixture_metadata(raw)["Status"], "minecraft:full")
        self.assertEqual(self.one(raw)["category"], "SAVED_STATUS_SUFFICIENT")

    def test_wrong_status_tag_type_cannot_leak_nan_to_json(self):
        raw = b"\x0a\0\0" + named(6, "Status", struct.pack(">d", float("nan"))) + integer("xPos", -768) + integer("zPos", 0) + b"\0"
        row = self.one(raw)
        self.assertEqual(row["category"], "INVALID_METADATA")
        json.dumps(row, allow_nan=False)

    def test_absent_region_is_negative_cached(self):
        original = Path.open
        calls = []
        def count(path, mode="r", *a, **kw):
            if path.name == "r.-24.0.mca":
                calls.append(mode)
            return original(path, mode, *a, **kw)
        store = audit.Store(self.world, {"bytes_read": 0}, lambda: False)
        try:
            with patch.object(Path, "open", count):
                for x in (-768, -767, -766):
                    self.assertEqual(store.chunk(x, 0, "minecraft:full")["category"], "MISSING_REGION")
            self.assertEqual(calls, ["rb"])
        finally:
            store.close()

    def test_plan_bounds_and_required_halos(self):
        p = audit.Plan()
        p.validate()
        for side in ("west", "east"):
            d = p.dependencies(side, 0)
            self.assertTrue(set(d.values()) == {"minecraft:full", "minecraft:initialize_light"})
            self.assertTrue(all(-768 <= x < 768 and -384 <= z < 384 for x, z in d))
            self.assertTrue({x for x, _ in d} <= set(p.xs()))

    def test_too_narrow_strip_rejected(self):
        with self.assertRaises(audit.AuditError):
            audit.Plan(strip=1).validate()

    def test_complete_route_and_outputs(self):
        complete_strips(self.world)
        r = audit.run(self.args())
        self.assertTrue(r["coverage_complete"])
        self.assertEqual(r["paired_availability"]["both_saved_requirements_satisfied"], 1)
        self.assertEqual(r["examined"]["strip_chunk_slots"], 144)
        self.assertTrue((self.root / "report" / "summary.txt").is_file())

    def test_mixed_paired_failure(self):
        complete_strips(self.world)
        # Rewrite one western region with a CARVERS record; omitted slots are deliberately absent.
        region(self.world, {(-768, 0): chunk_nbt(-768, 0, "minecraft:carvers")})
        r = audit.run(self.args())
        self.assertEqual(r["paired_availability"]["east_saved_sufficient"], 1)
        self.assertEqual(r["paired_availability"]["west_blocked"], 1)
        routes = json.loads((self.root / "report" / "routes.jsonl").read_text().splitlines()[0])
        self.assertTrue(any(x["stored"] == "minecraft:carvers" for x in routes["failures"]))

    def test_input_hashes_unchanged(self):
        complete_strips(self.world)
        before = hashes(self.world)
        r = audit.run(self.args("--verify-inputs"))
        self.assertEqual(before, hashes(self.world))
        self.assertTrue(r["read_only"]["no_change_observed"])

    def test_world_open_modes_read_only(self):
        complete_strips(self.world)
        original = Path.open
        seen = []
        def guarded(p, mode="r", *a, **kw):
            if p == self.world or self.world in p.parents:
                seen.append(mode)
                self.assertEqual(mode, "rb")
            return original(p, mode, *a, **kw)
        with patch.object(Path, "open", guarded):
            audit.run(self.args())
        self.assertTrue(seen)

    def test_output_in_world_rejected(self):
        args = self.args()
        args.output = str(self.world / "reports")
        with self.assertRaises(audit.AuditError):
            audit.run(args)

    def test_offline_ack_required(self):
        args = self.args()
        args.offline_copy = False
        with self.assertRaises(audit.AuditError):
            audit.run(args)

    def test_subset_needs_explicit_range(self):
        args = self.args("--subset")
        args.z_min_chunk = None
        with self.assertRaises(audit.AuditError):
            audit.run(args)

    def test_existing_output_not_overwritten(self):
        (self.root / "report").mkdir()
        with self.assertRaises(FileExistsError):
            audit.run(self.args())

    def test_invalid_world_rejected(self):
        (self.world / "level.dat").write_bytes(b"bad")
        with self.assertRaises(audit.AuditError):
            audit.run(self.args())

    def test_cancel_writes_partial_report(self):
        r = audit.run(self.args("--max-chunks", "5"))
        self.assertEqual(r["state"], "cancelled")
        self.assertFalse(r["coverage_complete"])
        self.assertEqual(r["examined"]["strip_chunk_slots"], 5)
        self.assertEqual(json.loads((self.root / "report" / "summary.json").read_text())["state"], "cancelled")

    def test_cancel_file(self):
        p = self.root / "cancel"
        p.touch()
        r = audit.run(self.args("--cancel-file", str(p)))
        self.assertEqual(r["state"], "cancelled")

    def test_mutation_detected(self):
        complete_strips(self.world)
        done = []
        def mutate(_):
            if not done:
                done.append(True)
                with (self.world / "region" / "r.-24.0.mca").open("ab") as f:
                    f.write(b"\0" * 4096)
        r = audit.run(self.args(), mutate)
        self.assertEqual(r["state"], "incomplete")
        self.assertIn("r.-24.0.mca", r["read_only"]["changed_files"])

    def test_new_region_detected(self):
        complete_strips(self.world)
        done = []
        def mutate(_):
            if not done:
                done.append(True)
                region(self.world, {(0, 100): chunk_nbt(0, 100)})
        r = audit.run(self.args(), mutate)
        self.assertIn("region inventory changed", r["read_only"]["changed_files"])

    def test_inaccessible_region_distinct(self):
        p = region(self.world, {(-768, 0): chunk_nbt(-768, 0)})
        original = Path.open
        def denied(path, mode="r", *a, **kw):
            if path == p and mode == "rb":
                raise PermissionError("synthetic denial")
            return original(path, mode, *a, **kw)
        with patch.object(Path, "open", denied):
            r = audit.run(self.args())
        self.assertGreater(r["counts_by_category"]["INACCESSIBLE_REGION"], 0)
        self.assertFalse(r["coverage_complete"])

    def test_large_scan_rolling_memory(self):
        r = audit.run(self.args("--z-min-chunk", "-384", "--z-max-chunk", "384"))
        self.assertEqual(r["examined"]["strip_chunk_slots"], 12288)
        self.assertLessEqual(r["resources"]["max_ring_chunk_results"], 16 * 9)
        self.assertLess(r["resources"]["python_tracemalloc_peak_bytes"], 12 * 1024 * 1024)

    def test_large_block_array_streamed(self):
        extra = named(7, "big", struct.pack(">i", 12 * 1024 * 1024) + b"\0" * (12 * 1024 * 1024))
        region(self.world, {(-768, 0): chunk_nbt(-768, 0, extra=extra)})
        del extra
        r = audit.run(self.args())
        self.assertGreater(r["resources"]["bytes_decompressed"], 12 * 1024 * 1024)
        self.assertLess(r["resources"]["python_tracemalloc_peak_bytes"], 6 * 1024 * 1024)

    def test_cli_success(self):
        complete_strips(self.world)
        argv = [sys.executable, "-X", "utf8", str(ROOT / "earth_border_audit.py"), "--world", str(self.world),
                "--output", str(self.root / "report"), "--offline-copy", "--z-min-chunk", "0", "--z-max-chunk", "1"]
        r = subprocess.run(argv, capture_output=True, text=True, timeout=45)
        self.assertEqual(r.returncode, 0, r.stderr)
        self.assertIn("COMPLETE", r.stdout)

    @unittest.skipUnless(os.name == "nt", "Windows launcher")
    def test_windows_launcher(self):
        complete_strips(self.world)
        cmd = ["powershell", "-NoProfile", "-ExecutionPolicy", "Bypass", "-File", str(ROOT / "Run-Audit.ps1"),
               "--world", str(self.world), "--output", str(self.root / "report"), "--offline-copy",
               "--z-min-chunk", "0", "--z-max-chunk", "1"]
        r = subprocess.run(cmd, capture_output=True, text=True, timeout=60)
        self.assertEqual(r.returncode, 0, r.stderr)
        self.assertIn("COMPLETE", r.stdout)

    def test_report_has_no_private_name_or_path(self):
        complete_strips(self.world)
        audit.run(self.args())
        text = (self.root / "report" / "summary.json").read_text()
        self.assertNotIn(str(self.world), text)
        self.assertNotIn("Synthetic Private Name", text)


if __name__ == "__main__":
    unittest.main()
