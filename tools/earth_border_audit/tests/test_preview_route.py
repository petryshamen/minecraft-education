import importlib.util,json,os,tempfile,unittest
from pathlib import Path
spec=importlib.util.spec_from_file_location("preview_route",Path(__file__).resolve().parents[1]/"preview_route.py");m=importlib.util.module_from_spec(spec);spec.loader.exec_module(m)
class PreviewRouteTest(unittest.TestCase):
 def fixture(self,path):
  (path/"summary.json").write_text(json.dumps({"read_only":{"verification_complete":True,"changed_files":[]},"world":{"snapshot_fingerprint":"synthetic"}}))
  needed=set().union(*(set(m.requirements(s,-124,4)[1]) for s in ("east","west")))
  return [dict(x=x,z=z,nbt_valid=True,record_present=True,persisted_status="minecraft:full",interpreted_status="minecraft:full",category="SAVED_STATUS_SUFFICIENT") for x,z in needed]
 def run_check(self,mutate=lambda rows:None):
  with tempfile.TemporaryDirectory() as t:
   p=Path(t);rows=self.fixture(p);mutate(rows);(p/"chunks.jsonl").write_text("".join(json.dumps(r)+"\n" for r in rows));return m.check(p,-124)
 def test_complete_both_sides(self):
  r=self.run_check();self.assertTrue(r["saved_requirements_satisfied"]);self.assertEqual(r["player_z"],-1976)
  for s in r["sides"].values():self.assertEqual(s["target_columns"],55);self.assertEqual(s["dependency_union_columns"],78)
 def test_carvers_is_not_full(self):
  def change(rows):
   row=next(r for r in rows if r["x"]==-768 and r["z"]==-124);row.update(persisted_status="minecraft:carvers",interpreted_status="minecraft:carvers")
  self.assertFalse(self.run_check(change)["saved_requirements_satisfied"])
 def test_missing_metadata_rejects(self):self.assertFalse(self.run_check(lambda rows:rows.pop())["saved_requirements_satisfied"])
 def test_invalid_nbt_rejects(self):self.assertFalse(self.run_check(lambda rows:rows[0].update(nbt_valid=False))["saved_requirements_satisfied"])
 def test_low_dependency_rejects(self):
  def change(rows):
   row=next(r for r in rows if r["x"]==-763 and r["z"]==-130);row.update(persisted_status="minecraft:carvers",interpreted_status="minecraft:carvers")
  self.assertFalse(self.run_check(change)["saved_requirements_satisfied"])
 def test_native_loading_contract(self):
  file=os.environ.get("HJ_NATIVE_PREVIEW_REQUIREMENTS")
  if not file:self.skipTest("native Forge test export not supplied")
  native=json.loads(Path(file).read_text())
  for s in ("east","west"):
   expected={(r["x"],r["z"]):r["required"].removeprefix("minecraft:") for r in native[s]}
   self.assertEqual(m.requirements(s,-124,4)[1],expected)
if __name__=="__main__":unittest.main()
