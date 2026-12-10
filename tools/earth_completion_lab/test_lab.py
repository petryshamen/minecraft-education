import importlib.util,importlib.machinery,pathlib,tempfile,unittest,struct,zlib,json,hashlib
HERE=pathlib.Path(__file__).parent
loader=importlib.machinery.SourceFileLoader("lab",str(HERE/("lab.py" if (HERE/"lab.py").exists() else "lab.txt")))
spec=importlib.util.spec_from_loader(loader.name,loader);lab=importlib.util.module_from_spec(spec);loader.exec_module(lab)
def st(s):
 b=s.encode();return struct.pack(">H",len(b))+b
def inttag(name,value):return b"\x03"+st(name)+struct.pack(">i",value)
def strtag(name,value):return b"\x08"+st(name)+st(value)
def chunk(x,z,status="minecraft:carvers"):
 return b"\x0a\x00\x00"+inttag("xPos",x)+inttag("zPos",z)+inttag("DataVersion",4440)+strtag("Status",status)+b"\x00"
def put(world,x,z,payload=None,compression=2):
 p=world/"region"/f"r.{x//32}.{z//32}.mca";p.parent.mkdir(parents=True,exist_ok=True)
 payload=chunk(x,z) if payload is None else payload
 body=bytes([compression])+(zlib.compress(payload) if compression==2 else payload)
 h=bytearray(8192);i=x%32+z%32*32;h[i*4:i*4+4]=(2<<8|1).to_bytes(4,"big")
 p.write_bytes(h+len(body).to_bytes(4,"big")+body+bytes(4096-4-len(body)));return p
def base():
 return {"xPos":-1,"zPos":2,"Status":"minecraft:carvers","sections":[{"Y":0,"block_states":{"palette":[{"Name":"minecraft:stone"}]},"biomes":{"palette":["minecraft:plains"]}}]}
class LabTests(unittest.TestCase):
 def setUp(self):self.tmp=tempfile.TemporaryDirectory(dir=HERE);self.root=pathlib.Path(self.tmp.name);self.world=self.root/"source";self.world.mkdir();(self.world/"level.dat").write_bytes(b"fixture")
 def tearDown(self):self.tmp.cleanup()
 def test_negative_coordinates(self):
  put(self.world,-769,-33);self.assertEqual(lab.record(self.world,-769,-33)["nbt"]["xPos"],-769)
 def test_missing_region(self):
  with self.assertRaisesRegex(ValueError,"MISSING_REGION"):lab.record(self.world,0,0)
 def test_missing_record(self):
  put(self.world,0,0)
  with self.assertRaisesRegex(ValueError,"MISSING_RECORD"):lab.record(self.world,1,0)
 def test_corrupt_compression(self):
  p=put(self.world,0,0);v=bytearray(p.read_bytes());v[8197]=0;p.write_bytes(v)
  with self.assertRaises(Exception):lab.record(self.world,0,0)
 def test_invalid_nbt(self):
  put(self.world,0,0,b"bad",3)
  with self.assertRaises(ValueError):lab.record(self.world,0,0)
 def test_coordinate_mismatch(self):
  put(self.world,0,0,chunk(1,0))
  with self.assertRaisesRegex(ValueError,"coordinate mismatch"):lab.record(self.world,0,0)
 def test_decompression_bounded(self):
  old=lab.MAX_NBT
  try:
   lab.MAX_NBT=64
   with self.assertRaises(ValueError):lab.inflate(zlib.compress(b"x"*100),2)
  finally:lab.MAX_NBT=old
 def test_legacy_status(self):
  self.assertEqual(lab.status("liquid_carvers"),"carvers");self.assertEqual(lab.status("minecraft:full"),"full")
 def test_palette_order_not_terrain_change(self):
  a=base();b=base()
  a["sections"][0]["block_states"]={"palette":[{"Name":"minecraft:stone"},{"Name":"minecraft:dirt"}],"data":[0]*256}
  b["sections"][0]["block_states"]={"palette":[{"Name":"minecraft:dirt"},{"Name":"minecraft:stone"}],"data":[0x1111111111111111]*256}
  self.assertEqual(lab.diff(a,b)["block_changes"],0)
 def test_semantic_blocks_and_positions(self):
  a=base();b=base();b["sections"][0]["block_states"]["palette"]=[{"Name":"minecraft:dirt"}]
  d=lab.diff(a,b);self.assertEqual(d["block_changes"],4096)
  self.assertEqual(d["block_examples"][0]["x"],-16);self.assertEqual(d["block_examples"][0]["z"],32)
 def test_biomes_entities_structures_lighting(self):
  a=base();b=base();b["sections"][0]["biomes"]["palette"]=["minecraft:forest"]
  b["sections"][0]["SkyLight"]=b"\xff"*2048;b["block_entities"]=[{"id":"minecraft:chest","x":1}];b["structures"]={"starts":{}}
  d=lab.diff(a,b);self.assertEqual(d["biome_cell_changes"],64);self.assertIn("block_entities",d["metadata_changes"]);self.assertIn("structures",d["metadata_changes"]);self.assertEqual(len(d["lighting_changes"]),1)
 def test_packed_values_independent_encoder(self):
  palette=[str(i) for i in range(17)];bits=5;per=12;values=[i%17 for i in range(64)]
  data=[]
  for offset in range(0,64,per):
   # Independent binary concatenation: each group is written from high to low.
   s="".join(format(v,"05b") for v in reversed(values[offset:offset+per]))
   data.append(int(s,2))
  self.assertEqual(lab.palette_values({"palette":palette,"data":data},64,1),[str(x) for x in values])
 def test_illegal_palette_index(self):
  with self.assertRaises(ValueError):lab.palette_values({"palette":["a","b"],"data":[3]},1,2)
 def test_clone_and_source_unchanged(self):
  p=put(self.world,0,0);before=lab.digest(p);deps=self.root/"deps.json";deps.write_text('{"full":{"accumulated":["minecraft:spawn"]}}')
  out=self.root/"earth-completion-lab"/"clone"
  result=lab.prepare(self.world,[(0,0)],deps,out)
  self.assertTrue(result["input_unchanged"]);self.assertEqual(before,lab.digest(p));self.assertEqual(lab.record(out/"world",0,0)["sha256"],lab.record(self.world,0,0)["sha256"])
  self.assertTrue(all(lab.verify(self.world,out).values()))
 def test_missing_dependency_creates_no_clone(self):
  put(self.world,0,0);deps=self.root/"deps.json";deps.write_text('{"full":{"accumulated":["minecraft:spawn","minecraft:carvers"]}}')
  out=self.root/"earth-completion-lab"/"clone"
  with self.assertRaises(ValueError):lab.prepare(self.world,[(0,0)],deps,out)
  self.assertFalse(out.exists())
 def test_outside_dependency_rejected(self):
  deps=self.root/"deps.json";deps.write_text('{"full":{"accumulated":["minecraft:spawn","minecraft:carvers"]}}')
  with self.assertRaisesRegex(ValueError,"outside canonical"):lab.prepare(self.world,[(-768,0)],deps,self.root/"earth-completion-lab"/"clone")
 def test_early_generation_rejected(self):
  put(self.world,0,0,chunk(0,0,"minecraft:noise"));deps=self.root/"deps.json";deps.write_text('{"full":{"accumulated":["minecraft:spawn"]}}')
  with self.assertRaisesRegex(ValueError,"EARLY_STATUS"):lab.prepare(self.world,[(0,0)],deps,self.root/"earth-completion-lab"/"clone")
 def test_region_inventory_independent_of_nbt(self):
  put(self.world,-1,-33)
  self.assertEqual(lab.region_positions(self.world),{(-1,-33)})
 def test_source_change_detected(self):
  p=put(self.world,0,0);deps=self.root/"deps.json";deps.write_text('{"full":{"accumulated":["minecraft:spawn"]}}')
  out=self.root/"earth-completion-lab"/"clone";lab.prepare(self.world,[(0,0)],deps,out)
  with p.open("ab") as stream:stream.write(b"changed synthetic source")
  self.assertFalse(all(lab.verify(self.world,out).values()))
 def test_unknown_compression_rejected(self):
  with self.assertRaisesRegex(ValueError,"unsupported compression"):lab.inflate(b"x",4)
if __name__=="__main__":unittest.main(verbosity=2)
