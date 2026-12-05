"""Generate reproducible synthetic measurements/examples outside a disposable input world."""
import json
from pathlib import Path
import sys
import tempfile

ROOT = Path(__file__).resolve().parents[1]
sys.path[:0] = [str(ROOT), str(ROOT / "tests")]
import earth_border_audit as audit
from test_audit import complete_strips, world


def main():
    destination = Path(sys.argv[1]).resolve()
    destination.mkdir(parents=True, exist_ok=False)
    data = {}
    with tempfile.TemporaryDirectory() as td:
        w = world(Path(td) / "world")
        complete_strips(w)
        for case, bounds in (("small_full", (0, 1)), ("full_latitude_sparse", (-384, 384))):
            args = audit.parser().parse_args(["--world", str(w), "--output", str(destination / case), "--offline-copy", "--z-min-chunk", str(bounds[0]), "--z-max-chunk", str(bounds[1])])
            report = audit.run(args)
            assert report["coverage_complete"]
            assert report["resources"]["max_ring_chunk_results"] <= 144
            assert report["resources"]["python_tracemalloc_peak_bytes"] < 12 * 1024 * 1024
            data[case] = {"examined": report["examined"], "resources": report["resources"], "paired_availability": report["paired_availability"]}
    (destination / "measurements.json").write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")
    print(json.dumps(data))


if __name__ == "__main__":
    main()
