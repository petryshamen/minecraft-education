"""Focused semantic/canonical-storage checks on generated CI records only."""
from pathlib import Path
import importlib.util,json
root=Path('build/safety-server');world=root/'isolated-completion-fixture'
spec=importlib.util.spec_from_file_location('lab',Path('../tools/earth_completion_lab/lab.py').resolve());lab=importlib.util.module_from_spec(spec);spec.loader.exec_module(lab)
report=root/'SEAM_COMPLETION_SERVER_OK.json';assert report.exists();result=json.loads(report.read_text())
rows=json.loads((root/'SEAM_COMPARE_POSITIONS.json').read_text());assert len(rows)==1058
blocks=biomes=0;changed_containers=0
for x,z in rows:
 before=lab.read_nbt(root/'seam-before'/f'{x}_{z}.nbt');after=lab.record(world,x,z)['nbt']
 assert (after['xPos'],after['zPos'])==(x,z)
 a={s['Y']:(s.get('block_states'),s.get('biomes')) for s in before['sections']}
 b={s['Y']:(s.get('block_states'),s.get('biomes')) for s in after['sections']}
 if a!=b:
  delta=lab.diff(before,after);blocks+=delta['block_changes'];biomes+=delta['biome_cell_changes'];changed_containers+=1
for x,z in [(-768,100),(767,-100)]:assert lab.record(world,x,z)['nbt']['Status']=='minecraft:full'
outside=[p for p in lab.region_positions(world) if not (-768<=p[0]<768 and -384<=p[1]<384)]
assert not outside,outside
assert blocks==biomes==0,(blocks,biomes)
result.update(semantics_pending=False,compared_chunks=len(rows),changed_block_positions=blocks,changed_biome_cells=biomes,repacked_records=changed_containers,outside_saved_records=len(outside),canonical_positions_preserved=True)
report.write_text(json.dumps(result,indent=2));print(json.dumps({'SEAM_SEMANTICS':{k:result[k] for k in ('compared_chunks','changed_block_positions','changed_biome_cells','outside_saved_records')}}))
