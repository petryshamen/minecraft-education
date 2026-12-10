import hashlib,json,pathlib,zipfile
root=pathlib.Path(__file__).parent
build=root/"build";out=build/"release";out.mkdir(parents=True,exist_ok=True)
unit=json.loads((build/"UNIT-TESTS.json").read_text())
assert unit["success"] and unit["tests"]>=20
summaries={}
for name in ["NATIVE-CI-COMPARISON.json","NO-DECORATION-CI-COMPARISON.json"]:
    d=json.loads((build/name).read_text())["result"]
    assert d["native_result"]["success"] and d["compared_records"]==529
    assert not d["unexpected_region_records"] and not d["after_without_baseline"]
    summaries[name]={k:v for k,v in d.items() if k!="chunks"}
assert summaries["NATIVE-CI-COMPARISON.json"]["block_changes"]>0
assert summaries["NO-DECORATION-CI-COMPARISON.json"]["block_changes"]==0
source=json.loads((build/"SOURCE-VERIFICATION.json").read_text())["result"]
assert source and all(source.values())
summary={"tool":"1.0.0","minecraft":"1.21.8","forge":"58.1.18","unit":unit,"native":summaries,"synthetic_source_unchanged":True,"real_earth_completion_executed":False,"production_approved":False}
(build/"VALIDATION.json").write_text(json.dumps(summary,indent=2))
jar=build/"libs/hj_earth_completion_lab-1.0.0.jar";assert jar.is_file()
archive=out/"HJ-Earth-Completion-Lab-1.0.0.zip"
with zipfile.ZipFile(archive,"w",zipfile.ZIP_DEFLATED) as z:
    for p in sorted(root.rglob("*")):
        if not p.is_file() or any(x in p.relative_to(root).parts for x in ("build",".gradle","releases","__pycache__")):continue
        if p.suffix not in (".java",".json",".py",".md",".gradle",".toml",".properties",".mcmeta"):continue
        z.write(p,p.relative_to(root).as_posix())
    z.write(jar,"EXPERIMENT-ONLY/"+jar.name)
    for name in ["NATIVE-CI-COMPARISON.json","NO-DECORATION-CI-COMPARISON.json","SOURCE-VERIFICATION.json","UNIT-TESTS.json","VALIDATION.json"]:
        z.write(build/name,"validation/"+name)
    z.write(build/"native-evidence/NATIVE-DEPENDENCIES.json","NATIVE-DEPENDENCIES.json")
checks={p.name:hashlib.sha256(p.read_bytes()).hexdigest() for p in (archive,jar)}
(out/"SHA256SUMS.txt").write_text("".join(f"{v}  {k}\n" for k,v in checks.items()))
print(json.dumps({"checksums":checks,"production_approved":False},indent=2))
