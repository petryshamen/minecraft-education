"""Package only after focused unit, native server and connected traversal gates pass."""
from pathlib import Path
import hashlib,json,os,zipfile,xml.etree.ElementTree as ET
root=Path.cwd();out=root/'build/release';out.mkdir(parents=True,exist_ok=True);version='0.25.0'
def archive(path,entries):
    with zipfile.ZipFile(path,'x',zipfile.ZIP_DEFLATED,compresslevel=9) as z:
        for name,data in sorted(entries):
            info=zipfile.ZipInfo(name,(2026,1,1,0,0,0));info.compress_type=zipfile.ZIP_DEFLATED;z.writestr(info,data)
runtime=root/'build/libs'/f'human_journey_core-{version}.jar'
with zipfile.ZipFile(runtime) as z:
    assert json.loads(z.read('pack.mcmeta'))['pack']['pack_format']==64
    assert f'version="{version}"' in z.read('META-INF/mods.toml').decode() or f'version = "{version}"' in z.read('META-INF/mods.toml').decode()
    assert not any(any(s in n for s in ['EarthPaletteProbe','SafetyServerValidation','PreviewPerformanceSmoke','PreviewClientSmoke','TraversalClientSmoke']) for n in z.namelist())
    config=json.loads(z.read('human_journey_core.traversal.mixins.json'));assert config.get('client') and not config.get('mixins')
counts=dict(tests=0,failures=0,errors=0,skipped=0);suites=[]
for p in (root/'build/test-results/test').glob('TEST-*.xml'):
    suite=ET.parse(p).getroot();suites.append(suite.get('name'))
    assert any('.wrap.'+s+'.' in suite.get('name') for s in ['traversal','completion','preview'])
    for k in counts:counts[k]+=int(suite.get(k,0))
assert counts['tests']>=190 and counts['failures']==counts['errors']==counts['skipped']==0,counts
client=json.loads((root/'build/traversal-client-smoke/TRAVERSAL_CLIENT_OK.json').read_text())
cleanup=json.loads((root/'build/traversal-client-smoke/TRAVERSAL_SERVER_CLEANUP_OK.json').read_text())
native=json.loads((root/'build/safety-server/PREVIEW_SERVER_OK.json').read_text())
assert len(client['trials'])==6 and all(r['max_frame_x_step']<=3 and r['minimum_nonempty_visible_sections']>0 for r in client['trials'])
assert client['timeout_rollback'] and client['missing_destination_hold'] and client['death_respawn_cleanup']
assert not client['loading_screen_during_crossings'] and not client['world_and_player_recreated_on_crossing']
assert cleanup['owned_tickets']==0 and not cleanup['busy']
assert native['terrain_generation_steps']==0 and native['owned_tickets_after_cleanup']==0
assert len([s for s in native['checks'] if 'collision' in s])>=4
import importlib.util
spec=importlib.util.spec_from_file_location('lab',root.parent/'tools/earth_completion_lab/lab.py');lab=importlib.util.module_from_spec(spec);spec.loader.exec_module(lab)
saved=lab.read_nbt(root/'build/traversal-client-smoke/TRAVERSAL_CANONICAL_PLAYER.dat')
expected=json.loads((root/'build/traversal-client-smoke/TRAVERSAL_CANONICAL_PLAYER_EXPECTED.json').read_text())
pos=saved['Pos'];assert -12288<=pos[0]<12288 and expected['client_chart_at_save']==1
assert all(abs(pos[i]-expected[k])<1e-8 for i,k in enumerate(['x','y','z']))
saved_summary=dict(pos=pos,client_chart_at_save=1,canonical=True)
preview=json.loads((root/'build/preview-client-smoke/PREVIEW_CLIENT_STARTUP_OK.json').read_text())
assert all(preview.get(k) for k in ['stationary_stability','ack_recovery','atomic_refresh','retreat_reapproach','native_light_unchanged_after_cleanup','datapack_disable_cleanup'])
report=dict(saved_player=saved_summary,preview_without_traversal=preview,version=version,commit=os.environ['GITHUB_SHA'],focused=counts,suites=suites,native_server=native,connected_client=client,cleanup=cleanup,
    runtime_build=True,root_pack_mcmeta=64,test_world='disposable synthetic native Forge fixture only',manual_visual_acceptance=False,
    actual_earth_gameplay_tested=False,production_world_modified=False,installed_to_mods=False)
(out/'verification.json').write_text(json.dumps(report,indent=2),encoding='utf-8')
source=out/f'HumanJourneyCore-{version}-source.zip'
exclude={'build','releases','.gradle','.gradle-user-home','.gradle-project-cache','.tmp','.java-user-home','.hj','logs','__pycache__'}
files=[('human_journey_core/'+p.relative_to(root).as_posix(),p.read_bytes()) for p in root.rglob('*') if p.is_file() and not any(a in exclude for a in p.relative_to(root).parts)]
files.append(('.github/workflows/human-journey-core.yml',(root.parent/'.github/workflows/human-journey-core.yml').read_bytes()))
# Existing fixture helpers need the repository's read-only NBT lab module.
for p in (root.parent/'tools/earth_completion_lab').rglob('*'):
    if p.is_file() and not any(a in {'__pycache__','build','releases'} for a in p.relative_to(root.parent).parts):
        files.append((p.relative_to(root.parent).as_posix(),p.read_bytes()))
archive(source,files)
example=root/'example-experimental-traversal-datapack';pack=out/f'HumanJourneyCore-{version}-experimental-traversal.zip'
archive(pack,[(p.relative_to(example).as_posix(),p.read_bytes()) for p in example.rglob('*') if p.is_file()])
bundle=out/f'HumanJourneyCore-{version}-build.zip'
entries=[(p.name,p.read_bytes()) for p in [runtime,source,pack,out/'verification.json',root/'docs/SEAM-TRAVERSAL.md',root/'CHANGELOG.md']]
checks=''.join(f'{hashlib.sha256(data).hexdigest()}  {name}\n' for name,data in entries)
archive(bundle,entries+[('SHA256SUMS.txt',checks.encode())])
(out/'SHA256SUMS.txt').write_text(checks+f'{hashlib.sha256(bundle.read_bytes()).hexdigest()}  {bundle.name}\n',encoding='utf-8')
print(json.dumps(report));print((out/'SHA256SUMS.txt').read_text())
