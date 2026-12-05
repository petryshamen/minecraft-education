"""CI-only independent NBT/schema checks. Never run on a production world.

Development dependencies: nbtlib==2.0.4, jsonschema==4.23.0.
The auditor itself has no package dependencies.
"""
import io
import json
from pathlib import Path
import sys
import tempfile
import nbtlib
from jsonschema import Draft202012Validator
from referencing import Registry, Resource

ROOT = Path(__file__).resolve().parents[1]
sys.path[:0] = [str(ROOT), str(ROOT / "tests")]
import earth_border_audit as audit
from test_audit import chunk_nbt, complete_strips, world, region


def main():
    schema = json.loads((ROOT / "summary.schema.json").read_text())
    chunk_schema = json.loads((ROOT / "chunk.schema.json").read_text())
    base = "https://humanjourney.invalid/offline-audit/"
    schema["$id"], chunk_schema["$id"] = base + "summary.schema.json", base + "chunk.schema.json"
    registry = Registry().with_resources([(chunk_schema["$id"], Resource.from_contents(chunk_schema))])
    validator = Draft202012Validator(schema, registry=registry)
    Draft202012Validator.check_schema(schema)
    Draft202012Validator.check_schema(chunk_schema)
    cases = 0
    for legacy in (False, True):
        for status in ("minecraft:full", "minecraft:carvers", "liquid_carvers", "minecraft:initialize_light"):
            raw = chunk_nbt(-768, -276, status, legacy)
            external = nbtlib.File.parse(io.BytesIO(raw))
            payload = external["Level"] if legacy else external
            assert str(payload["Status"]) == status
            assert int(payload["xPos"]) == -768 and int(payload["zPos"]) == -276
            with tempfile.TemporaryDirectory() as td:
                w = world(Path(td) / "world")
                region(w, {(-768, -276): raw})
                store = audit.Store(w, {"bytes_read": 0, "bytes_decompressed": 0}, lambda: False)
                try:
                    row = store.chunk(-768, -276, "minecraft:initialize_light")
                finally:
                    store.close()
                assert row["persisted_status"] == str(payload["Status"])
                Draft202012Validator(chunk_schema).validate(row)
            cases += 1
    with tempfile.TemporaryDirectory() as td:
        root = Path(td)
        w = world(root / "world")
        complete_strips(w)
        args = audit.parser().parse_args(["--world", str(w), "--output", str(root / "report"), "--offline-copy", "--z-min-chunk", "0", "--z-max-chunk", "1"])
        report = audit.run(args)
        validator.validate(report)
        for line in (root / "report" / "chunks.jsonl").read_text().splitlines():
            Draft202012Validator(chunk_schema).validate(json.loads(line))
        assert report["coverage_complete"] and report["paired_availability"]["both_saved_requirements_satisfied"] == 1
    print(json.dumps({"independent_nbt_cases": cases, "json_schemas_valid": True, "generated_report_and_144_records_valid": True}))


if __name__ == "__main__":
    main()
