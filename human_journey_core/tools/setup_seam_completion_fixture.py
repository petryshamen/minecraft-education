"""Synthetic CI fixture only; clone native CARVERS payloads, never a user world."""
from pathlib import Path
import importlib.util,json,struct,zlib,math
root=Path('build/safety-server');assert (root/'SEAM_COMPLETION_PREPARED.txt').exists()
world=root/'isolated-completion-fixture';assert (world/'level.dat').exists()
spec=importlib.util.spec_from_file_location('lab',Path('../tools/earth_completion_lab/lab.py').resolve());lab=importlib.util.module_from_spec(spec);spec.loader.exec_module(lab)
out=root/'seam-before';out.mkdir(exist_ok=True)
regions={};rows=[];failures=[]
def add(x,z,raw):
 p=world/'region'/f'r.{x//32}.{z//32}.mca'
 if p not in regions:assert not p.exists();regions[p]=bytearray(8192)
 buf=regions[p];body=struct.pack('>i',len(raw)+1)+bytes([2])+raw;sector=len(buf)//4096;count=math.ceil(len(body)/4096)
 assert count<256
 slot=x%32+32*(z%32);assert not int.from_bytes(buf[slot*4:slot*4+4],'big')
 buf[slot*4:slot*4+4]=((sector<<8)|count).to_bytes(4,'big');buf.extend(body+bytes(count*4096-len(body)))
def coordinate(raw,name,value):
 marker=bytes([3])+struct.pack('>H',len(name))+name.encode();assert raw.count(marker)==1
 i=raw.index(marker)+len(marker);return raw[:i]+struct.pack('>i',value)+raw[i+4:]
for target_x,target_z,kind in [(-768,100,'success'),(767,-100,'success'),(-768,200,'missing'),(767,-200,'corrupt'),(-768,240,'guarded_failure'),(767,-240,'guarded_failure')]:
 for dx in range(-11,12):
  for dz in (range(-15,16) if kind=="success" else range(-11,12)):
   x=(target_x+dx+768)%1536-768;z=target_z+dz
   source=lab.record(world,600+dx,200+dz);tag=source['nbt']
   assert tag['Status']=='minecraft:carvers',tag['Status']
   assert all(not tag.get(key) for key in ('block_entities','block_ticks','fluid_ticks'))
   assert all(not value for value in tag.get('structures',{}).values())
   raw=lab.inflate(source['raw'][5:],source['raw'][4]);raw=coordinate(coordinate(raw,'xPos',x),'zPos',z)
   checked=lab.NBT(raw).root();assert (checked['xPos'],checked['zPos'])==(x,z)
   if kind=='missing' and dx==-11 and dz==-11:failures.append([x,z,'missing']);continue
   if kind=='corrupt' and dx==-11 and dz==-11:add(x,z,b'bad');failures.append([x,z,'corrupt']);continue
   add(x,z,zlib.compress(raw))
   if kind in ('success','guarded_failure'):
    (out/f'{x}_{z}.nbt').write_bytes(raw);rows.append([x,z])
for p,body in regions.items():p.write_bytes(body)
(root/'SEAM_COMPARE_POSITIONS.json').write_text(json.dumps(rows));(root/'SEAM_FAILURE_POSITIONS.json').write_text(json.dumps(failures))
pack=world/'datapacks/completion-test'
for p in Path('example-experimental-completion-datapack').rglob('*'):
 if p.is_file():
  dst=pack/p.relative_to('example-experimental-completion-datapack');dst.parent.mkdir(parents=True,exist_ok=True);dst.write_bytes(p.read_bytes())
print(json.dumps({'seam_targets':[[-768,100],[767,-100]],'comparison_records':len(rows),'native_status':'CARVERS','downgraded_full':False,'new_synthetic_regions':len(regions)}))
