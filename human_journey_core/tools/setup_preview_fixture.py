"""ONLY creates controlled CI fixtures under build/safety-server. Never use a real world."""
from pathlib import Path
import json,struct,zlib,sys
root=Path(sys.argv[1]).resolve()
if root.parts[-2:]!=('build','safety-server') or not (root/'PREVIEW_PREPARED.txt').is_file(): raise SystemExit('isolated preview fixture only')
world=root/'isolated-earth-fixture'
pack=world/'datapacks/preview-test';(pack/'data/human_journey/core').mkdir(parents=True,exist_ok=True)
(pack/'pack.mcmeta').write_text(json.dumps({'pack':{'pack_format':81,'description':'Isolated preview fixture'}}),encoding='utf-8')
manifest={'schema_version':2,'enabled':True,'mode':'PHYSICAL','dimensions':['minecraft:overworld'],'x_bounds':[-12288,12288],'z_bounds':[-6144,6144],'arrival_inset_blocks':32}
(pack/'data/human_journey/core/world_wrap.json').write_text(json.dumps(manifest),encoding='utf-8')
(pack/'data/human_journey/core/wrap_preview.json').write_text(json.dumps({'schema_version':1,'enabled':True,'development_test_world':True}),encoding='utf-8')
def utf(v): b=v.encode();return struct.pack('>H',len(b))+b
def integer(k,v): return bytes([3])+utf(k)+struct.pack('>i',v)
def fixture(x,z,corrupt=False):
    path=world/'region'/f'r.{x//32}.{z//32}.mca'
    if path.exists(): raise SystemExit('refusing to replace fixture region')
    nbt=bytes([10])+utf('')+integer('DataVersion',4440)+integer('xPos',x)+integer('zPos',z)+bytes([8])+utf('Status')+utf('minecraft:carvers')+bytes([9])+utf('sections')+bytes([10])+struct.pack('>i',0)+bytes([0])
    data=b'bad zlib' if corrupt else zlib.compress(nbt)
    header=bytearray(8192);struct.pack_into('>I',header,((x%32)+32*(z%32))*4,(2<<8)|1)
    body=struct.pack('>I',len(data)+1)+bytes([2])+data
    path.write_bytes(header+body+bytes(4096-len(body)))
fixture(600,200)
fixture(-600,200,True)
print('Synthetic FULL/partial/missing/corrupt preview fixture prepared')
