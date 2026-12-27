"""Expand ONLY the disposable native FULL fixture for distance 4/6/8 measurements."""
from pathlib import Path
import importlib.util,struct,zlib,math,sys
server='--server' in sys.argv
root=Path('build/safety-server/isolated-earth-fixture' if server else 'build/preview-client-smoke/saves/preview-fixture').resolve()
assert root.is_relative_to(Path('build/safety-server' if server else 'build/preview-client-smoke').resolve())
assert (Path('build/safety-server')/('PREVIEW_PREPARED.txt' if server else 'PREVIEW_SERVER_OK.json')).is_file()
spec=importlib.util.spec_from_file_location('lab',Path('../tools/earth_completion_lab/lab.py').resolve());lab=importlib.util.module_from_spec(spec);spec.loader.exec_module(lab)
record=lab.record(root,-768,6);assert record['nbt']['Status']=='minecraft:full'
raw=lab.inflate(record['raw'][5:],record['raw'][4])
def coordinate(data,name,n):
 m=bytes([3])+struct.pack('>H',len(name))+name.encode();assert data.count(m)==1
 i=data.index(m)+len(m);return data[:i]+struct.pack('>i',n)+data[i+4:]
regions={}
for x in list(range(-768,-755))+list(range(755,768)):
 for z in range(-12,25):
  p=root/'region'/f'r.{x//32}.{z//32}.mca'
  if p not in regions:
   old=p.read_bytes() if p.exists() else bytes(8192);entries={}
   for j in range(1024):
    loc=int.from_bytes(old[j*4:j*4+4],'big');off=loc>>8;n=loc&255
    if off:entries[j]=old[off*4096:(off+n)*4096]
   regions[p]=entries
  data=zlib.compress(coordinate(coordinate(raw,'xPos',x),'zPos',z));body=struct.pack('>I',len(data)+1)+bytes([2])+data
  regions[p][x%32+32*(z%32)]=body+bytes(math.ceil(len(body)/4096)*4096-len(body))
for p,entries in regions.items():
 buf=bytearray(8192)
 for slot,body in sorted(entries.items()):
  buf[slot*4:slot*4+4]=((len(buf)//4096<<8)|(len(body)//4096)).to_bytes(4,'big');buf.extend(body)
 p.write_bytes(buf)
print('FULL synthetic fixture: 962 canonical columns; no user world accessed')
