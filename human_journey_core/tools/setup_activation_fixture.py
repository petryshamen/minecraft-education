"""Disposable CI fixture only. Never pass a real world."""
import sys,pathlib,json
from earth_identity import create
root=pathlib.Path(sys.argv[1]).resolve()
if root.parts[-2:]!=('build','safety-server') or not (root/'ACTIVATION_PREPARED.txt').is_file(): raise SystemExit('isolated fixture only')
world=root/'isolated-earth-fixture'
config=root/'config';config.mkdir(exist_ok=True)
trust=create(world,'fixture:earth','1'*64)
(config/'human_journey_core-earth-trust.json').write_text(json.dumps(trust),encoding='utf-8')
pack=world/'datapacks'/'wrap-activation';(pack/'data/human_journey/core').mkdir(parents=True,exist_ok=True)
(pack/'pack.mcmeta').write_text(json.dumps({'pack':{'pack_format':81,'description':'Isolated HJ activation fixture'}}),encoding='utf-8')
manifest={'schema_version':1,'enabled':True,'mode':'PHYSICAL','id':'fixture:earth','dimensions':['minecraft:overworld'],'x_bounds':[-12288,12288],'z_bounds':[-6144,6144],'identity':{'method':'operator-terrain-pins-v1','provenance_sha256':'1'*64},'arrival_inset_blocks':32}
(pack/'data/human_journey/core/world_wrap.json').write_text(json.dumps(manifest),encoding='utf-8')
