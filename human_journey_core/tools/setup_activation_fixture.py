"""Existing disposable CI fixture setup only; no identity enrollment."""
import sys,pathlib,json
root=pathlib.Path(sys.argv[1]).resolve()
if root.parts[-2:]!=('build','safety-server') or not (root/'ACTIVATION_PREPARED.txt').is_file(): raise SystemExit('isolated fixture only')
world=root/'isolated-earth-fixture'
pack=world/'datapacks'/'wrap-activation';(pack/'data/human_journey/core').mkdir(parents=True,exist_ok=True)
(pack/'pack.mcmeta').write_text(json.dumps({'pack':{'pack_format':81,'description':'Isolated HJ activation fixture'}}),encoding='utf-8')
manifest={"schema_version":2,"enabled":True,"mode":"PHYSICAL","dimensions":["minecraft:overworld"],"x_bounds":[-12288,12288],"z_bounds":[-6144,6144],"arrival_inset_blocks":32}
(pack/'data/human_journey/core/world_wrap.json').write_text(json.dumps(manifest),encoding='utf-8')
