"""Disposable CI native FULL fixture only. Does not read any user save."""
from pathlib import Path
import shutil,struct,zlib,math,importlib.util
base=Path('build').resolve();source=base/'safety-server/isolated-earth-fixture';run=base/'traversal-client-smoke';world=run/'saves/traversal-fixture'
assert (base/'safety-server/PREVIEW_SERVER_OK.json').is_file()
assert source.is_relative_to(base) and world.is_relative_to(base) and not world.exists()
shutil.copytree(source,world)
pack=world/'datapacks/traversal-test'
for p in Path('example-experimental-traversal-datapack').rglob('*'):
 if p.is_file():
  dest=pack/p.relative_to('example-experimental-traversal-datapack');dest.parent.mkdir(parents=True,exist_ok=True);dest.write_bytes(p.read_bytes())
(world/'HJ_TRAVERSAL_FIXTURE.txt').write_text('disposable native CI traversal fixture')
(run/'options.txt').write_text('renderDistance:4\nsimulationDistance:5\nmaxFps:30\nenableVsync:false\nonboardAccessibility:false\npauseOnLostFocus:false\n')
# An actually absent west destination at Z=512, with a readable FULL east source.
spec=importlib.util.spec_from_file_location('lab',Path('../tools/earth_completion_lab/lab.py').resolve());lab=importlib.util.module_from_spec(spec);spec.loader.exec_module(lab)
record=lab.record(world,767,6);assert record['nbt']['Status']=='minecraft:full'
raw=lab.inflate(record['raw'][5:],record['raw'][4])
def coord(data,name,value):
 marker=bytes([3])+struct.pack('>H',len(name))+name.encode();assert data.count(marker)==1;i=data.index(marker)+len(marker);return data[:i]+struct.pack('>i',value)+data[i+4:]
regions={}
for x in range(755,768):
 for z in range(27,38):
  p=world/'region'/f'r.{x//32}.{z//32}.mca'
  if p not in regions:
   old=p.read_bytes() if p.exists() else bytes(8192);items={}
   for i in range(1024):
    location=int.from_bytes(old[4*i:4*i+4],'big');start=location>>8;count=location&255
    if start:items[i]=old[start*4096:(start+count)*4096]
   regions[p]=items
  encoded=zlib.compress(coord(coord(raw,'xPos',x),'zPos',z));body=struct.pack('>I',len(encoded)+1)+bytes([2])+encoded;regions[p][x%32+32*(z%32)]=body+bytes(math.ceil(len(body)/4096)*4096-len(body))
for p,items in regions.items():
 data=bytearray(8192)
 for slot,body in sorted(items.items()):data[slot*4:slot*4+4]=((len(data)//4096<<8)|(len(body)//4096)).to_bytes(4,'big');data.extend(body)
 p.write_bytes(data)
west=world/'region/r.-24.1.mca'
assert not west.exists() or int.from_bytes(west.read_bytes()[:4],'big')==0
print('Native traversal fixture: existing FULL land, test water filled through native APIs, genuinely missing west Z=32')
