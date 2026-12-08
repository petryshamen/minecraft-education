#!/usr/bin/env python3
"""Check one seam-view footprint using existing HJ Earth Border Audit JSONL; never reads a world."""
import argparse,collections,hashlib,json
from pathlib import Path
ORDER={s:i for i,s in enumerate(("empty","structure_starts","structure_references","biomes","noise","surface","carvers","features","initialize_light","light","spawn","full"))}
def requirements(side,cz,radius):
    if side not in ("east","west") or radius not in range(2,9) or cz not in range(-384,384): raise ValueError("invalid side, radius or canonical Z")
    xs=range(-768,-768+radius+1) if side=="east" else range(768-radius-1,768)
    targets={(x,z) for x in xs for z in range(max(-384,cz-radius-1),min(384,cz+radius+2))}
    need={p:"full" for p in targets}
    for x,z in targets:
        for xx in range(max(-768,x-1),min(768,x+2)):
            for zz in range(max(-384,z-1),min(384,z+2)):need.setdefault((xx,zz),"initialize_light")
    return targets,need
def check(audit,cz,radius=4,sides=("east","west")):
    audit=Path(audit);summary=json.loads((audit/"summary.json").read_text(encoding="utf-8"))
    ro=summary.get("read_only",{})
    if not ro.get("verification_complete") or ro.get("changed_files"):raise ValueError("input audit has unverified or changing source data")
    plans={side:requirements(side,cz,radius) for side in sides};needed=set().union(*(set(req) for _,req in plans.values()))
    records={};digest=hashlib.sha256()
    with (audit/"chunks.jsonl").open("rb") as f:
        for line in f:
            digest.update(line);record=json.loads(line);key=(record["x"],record["z"])
            if key in needed:
                if key in records:raise ValueError("duplicate audited coordinate")
                records[key]=record
    results={}
    for side,(targets,need) in plans.items():
        failures=[];counts=collections.Counter()
        for key,required in sorted(need.items()):
            rec=records.get(key);status=rec.get("interpreted_status",rec.get("persisted_status")) if rec else None
            counts[rec.get("persisted_status","unknown") if rec else "not_audited"]+=1
            normalized=status.removeprefix("minecraft:") if isinstance(status,str) and status.startswith("minecraft:") else None
            if not rec or rec.get("nbt_valid") is not True or not rec.get("record_present") or ORDER.get(normalized,-1)<ORDER[required]:
                failures.append({"x":key[0],"z":key[1],"required":"minecraft:"+required,"stored":rec.get("persisted_status") if rec else None,"reason":rec.get("category","INVALID_RECORD") if rec else "NOT_AUDITED"})
        results[side]={"saved_requirements_satisfied":not failures,"target_columns":len(targets),"dependency_union_columns":len(need),"required_counts":dict(collections.Counter(need.values())),"persisted_counts":dict(counts),"x_range_inclusive":[min(x for x,z in need),max(x for x,z in need)],"z_range_inclusive":[min(z for x,z in need),max(z for x,z in need)],"failures":failures}
    return {"schema_version":1,"core_reference":"0.20.2","centre_chunk_z":cz,"player_z":cz*16+8,"view_distance_chunks":radius,"test_x":{"east":12280,"west":-12280},"saved_requirements_satisfied":all(r["saved_requirements_satisfied"] for r in results.values()),"sides":results,"evidence":{"audit_timestamp_utc":summary.get("timestamp_utc"),"snapshot_fingerprint":summary.get("world",{}).get("snapshot_fingerprint"),"chunk_metadata_sha256":digest.hexdigest(),"source":"existing offline audit metadata; no world read or modified","retained_chunk_records":len(records)},"runtime_readiness":"unknown: native loading, isLightCorrect, nonempty terrain, server delivery and actual pixels still require runtime/manual checks"}
def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument("--audit-dir",required=True);p.add_argument("--centre-chunk-z",type=int,required=True);p.add_argument("--radius",type=int,choices=range(2,9),default=4);p.add_argument("--side",choices=("both","east","west"),default="both")
    a=p.parse_args()
    try:r=check(a.audit_dir,a.centre_chunk_z,a.radius,("east","west") if a.side=="both" else (a.side,))
    except (ValueError,OSError,KeyError,json.JSONDecodeError) as e:p.exit(2,str(e)+"\n")
    print(json.dumps(r,indent=2));return 0 if r["saved_requirements_satisfied"] else 1
if __name__=="__main__":raise SystemExit(main())
