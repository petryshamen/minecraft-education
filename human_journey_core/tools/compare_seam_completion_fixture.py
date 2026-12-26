"""Focused semantic/canonical-storage checks on generated CI records only."""
from pathlib import Path
import importlib.util,json,struct
root=Path('build/safety-server');world=root/'isolated-completion-fixture'
spec=importlib.util.spec_from_file_location('lab',Path('../tools/earth_completion_lab/lab.py').resolve());lab=importlib.util.module_from_spec(spec);spec.loader.exec_module(lab)
report=root/'SEAM_COMPLETION_SERVER_OK.json';assert report.exists();result=json.loads(report.read_text())
result['mutation_west']=json.loads((root/'SEAM_MUTATION_WEST_OK.json').read_text())
result['mutation_east']=json.loads((root/'SEAM_MUTATION_EAST_OK.json').read_text())
rows=json.loads((root/'SEAM_COMPARE_POSITIONS.json').read_text());assert len(rows)==2484
blocks=biomes=0;changed_containers=0
for x,z in rows:
 before=lab.read_nbt(root/'seam-before'/f'{x}_{z}.nbt');after=lab.record(world,x,z)['nbt']
 assert (after['xPos'],after['zPos'])==(x,z)
 a={s['Y']:(s.get('block_states'),s.get('biomes')) for s in before['sections']}
 b={s['Y']:(s.get('block_states'),s.get('biomes')) for s in after['sections']}
 if a!=b:
  delta=lab.diff(before,after);blocks+=delta['block_changes'];biomes+=delta['biome_cell_changes'];changed_containers+=1
for x,z in [(-768,100),(767,-100)]:assert lab.record(world,x,z)['nbt']['Status']=='minecraft:full'
# Native protected padding may create an empty region file without any chunk record.
# Enumerate persisted slots; keep non-empty malformed headers a hard failure.
saved=set();empty_regions=0
for region in (world/'region').glob('r.*.*.mca'):
 if region.stat().st_size==0:empty_regions+=1;continue
 assert region.stat().st_size>=8192,region.name
 _,rx,rz,_=region.name.split('.');rx=int(rx);rz=int(rz)
 with region.open('rb') as stream:header=stream.read(4096)
 for slot in range(1024):
  if int.from_bytes(header[slot*4:slot*4+4],'big'):saved.add((rx*32+slot%32,rz*32+slot//32))
outside=[p for p in saved if not (-768<=p[0]<768 and -384<=p[1]<384)]
assert not outside,outside
for x,z,kind in json.loads((root/'SEAM_FAILURE_POSITIONS.json').read_text()):
 p=world/'region'/f'r.{x//32}.{z//32}.mca'
 with p.open('rb') as stream:
  stream.seek((x%32+(z%32)*32)*4);location=int.from_bytes(stream.read(4),'big')
  if kind=='missing':assert location==0
  else:
   assert location;stream.seek((location>>8)*4096);length=int.from_bytes(stream.read(4),'big');assert stream.read(length)==bytes([2])+b'bad'
assert blocks==biomes==0,(blocks,biomes)
result.update(semantics_pending=False,compared_chunks=len(rows),changed_block_positions=blocks,changed_biome_cells=biomes,repacked_records=changed_containers,outside_saved_records=len(outside),canonical_positions_preserved=True,empty_region_files_without_records=empty_regions)
report.write_text(json.dumps(result,indent=2));print(json.dumps({'SEAM_SEMANTICS':{k:result[k] for k in ('compared_chunks','changed_block_positions','changed_biome_cells','outside_saved_records')}}))
