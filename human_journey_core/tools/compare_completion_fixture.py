"""Semantic comparison using the existing lab decoder; generated CI world only."""
from pathlib import Path
import importlib.util,json
module=Path('../tools/earth_completion_lab/lab.py').resolve()
spec=importlib.util.spec_from_file_location('hj_completion_lab',module)
lab=importlib.util.module_from_spec(spec);spec.loader.exec_module(lab)
root=Path('build/safety-server');world=root/'isolated-completion-fixture'
assert (root/'COMPLETION_SERVER_OK.json').is_file()
rows={}
for before in sorted((root/'completion-before').glob('*.nbt')):
 x,z=map(int,before.stem.split('_'))
 rows[before.stem]=lab.diff(lab.read_nbt(before),lab.record(world,x,z)['nbt'])
assert len(rows)==25
changes=sum(r['block_changes'] for r in rows.values())
biomes=sum(r['biome_cell_changes'] for r in rows.values())
report=root/'COMPLETION_SERVER_OK.json';result=json.loads(report.read_text())
result.update(changed_block_positions=changes,changed_biome_cells=biomes,compared_chunks=len(rows),block_comparison_pending=False,comparison_source='persisted native NBT; stable block names/properties, not transient residency or numeric IDs',block_deltas={k:r['block_changes'] for k,r in rows.items()})
report.write_text(json.dumps(result,indent=2))
print(json.dumps({'COMPLETION_SEMANTIC_COMPARISON':{'chunks':len(rows),'blocks':changes,'biomes':biomes}}))
assert changes==0 and biomes==0, 'Native experimental completion changed fixture terrain; inspect report'
