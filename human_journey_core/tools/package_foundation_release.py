"""Package validated CI output. No world or installed mod access."""
from pathlib import Path
import hashlib,json,os,zipfile,xml.etree.ElementTree as ET
root=Path.cwd()
out=root/'build/release';out.mkdir(parents=True,exist_ok=True)
version='0.21.0'
def archive(path,entries):
    with zipfile.ZipFile(path,'x',zipfile.ZIP_DEFLATED,compresslevel=9) as z:
        for name,data in sorted(entries):
            info=zipfile.ZipInfo(name,(2026,1,1,0,0,0));info.compress_type=zipfile.ZIP_DEFLATED;z.writestr(info,data)
def digest(p): return hashlib.sha256(p.read_bytes()).hexdigest()
runtime=root/'build/libs'/f'human_journey_core-{version}.jar'
with zipfile.ZipFile(runtime) as z:
    assert json.loads(z.read('pack.mcmeta'))['pack']['pack_format']==64
    assert not any('SafetyServerValidation' in n for n in z.namelist())
    assert any(n.endswith('/virtual/CoordinateSpace.class') for n in z.namelist())
counts=dict(tests=0,failures=0,errors=0,skipped=0)
for p in (root/'build/test-results/test').glob('TEST-*.xml'):
    suite=ET.parse(p).getroot()
    for k in counts: counts[k]+=int(suite.get(k,0))
assert counts['tests']>700 and counts['failures']==counts['errors']==0,counts
integration={}
for name in ('EARTH_SAFETY_SERVER_OK.json','FIRST_REPAIR_OK.json','WRAP_TRANSFER_OK.json','FIRST_WRAP_TRANSFER_OK.json','WRAP_ACTIVATION_OK.json','WRAP_ACTIVATION_RESTART_OK.json'):
    p=root/'build/safety-server'/name
    if p.exists(): integration[name]=json.loads(p.read_text())
preview_server=json.loads((root/'build/safety-server/PREVIEW_SERVER_OK.json').read_text())
preview_client=json.loads((root/'build/preview-client-smoke/PREVIEW_CLIENT_STARTUP_OK.json').read_text())
assert preview_server['terrain_generation_steps']==0 and preview_server['owned_tickets_after_cleanup']==0
for field in ('stationary_stability','ack_recovery','atomic_refresh','retreat_reapproach','heartbeat_late_retained','unchanged_reload_retained'): assert preview_client[field]==True,field
assert preview_client['client_mixin_targets']==4 and preview_client['world_started']==True and preview_client['connected_native_mesh_check']==True and preview_client['tested_directions']==2 and preview_client['datapack_only']==True and preview_client['datapack_disable_cleanup']==True and preview_client['canonical_render_readiness']==True and preview_client['failed_alias_native_packets']==True and preview_client['native_light_unchanged_after_cleanup']==True
completion=json.loads((root/'build/safety-server/COMPLETION_SERVER_OK.json').read_text())
assert completion['changed_block_positions']==0 and completion['compared_chunks']==25
release=dict(completion=completion,preview_server=preview_server,preview_client_startup=preview_client,version=version,commit=os.environ['GITHUB_SHA'],unit=counts,integration=integration,seamless_gameplay=False,production_world_modified=False,integration_status='executed' if integration else 'legacy extended integration not requested; focused preview server/client checks executed')
(out/'verification.json').write_text(json.dumps(release,indent=2),encoding='utf-8')
source=out/f'HumanJourneyCore-{version}-source.zip'
exclude={'build','releases','.gradle','.gradle-user-home','.gradle-project-cache','.tmp','.java-user-home','.hj','logs','__pycache__'}
files=[(str(Path('human_journey_core')/p.relative_to(root)).replace('\\','/'),p.read_bytes()) for p in root.rglob('*') if p.is_file() and not any(part in exclude for part in p.relative_to(root).parts)]
files.append(('.github/workflows/human-journey-core.yml',(root.parent/'.github/workflows/human-journey-core.yml').read_bytes()))
archive(source,files)
example=root/'example-world-wrap-datapack'
pack=out/f'HumanJourneyCore-{version}-world-wrap-example.zip'
archive(pack,[(str(p.relative_to(example)).replace('\\','/'),p.read_bytes()) for p in example.rglob('*') if p.is_file()])
preview=root/'example-seam-preview-datapack'
previewPack=out/f'HumanJourneyCore-{version}-preview-example.zip'
archive(previewPack,[(str(p.relative_to(preview)).replace(chr(92),'/'),p.read_bytes()) for p in preview.rglob('*') if p.is_file()])
completionExample=root/'example-experimental-completion-datapack'
completionPack=out/f'HumanJourneyCore-{version}-experimental-completion.zip'
archive(completionPack,[(str(p.relative_to(completionExample)).replace(chr(92),'/'),p.read_bytes()) for p in completionExample.rglob('*') if p.is_file()])
bundle=out/f'HumanJourneyCore-{version}-build.zip'
bundleFiles=[(completionPack.name,completionPack.read_bytes()),('EXPERIMENTAL-COMPLETION.md',(root/'docs/EXPERIMENTAL-COMPLETION.md').read_bytes()),('preview_route.py',(root/'tools/preview_route.py').read_bytes()),('SEAM-VIEW-TEST-ROUTE.json',(root/'docs/SEAM-VIEW-TEST-ROUTE.json').read_bytes()),(runtime.name,runtime.read_bytes()),(previewPack.name,previewPack.read_bytes()),('SEAM-VIEW-PREVIEW.md',(root/'docs/SEAM-VIEW-PREVIEW.md').read_bytes()),(source.name,source.read_bytes()),(pack.name,pack.read_bytes()),('verification.json',(out/'verification.json').read_bytes()),('WORLD-WRAP-FOUNDATION.md',(root/'docs/WORLD-WRAP-FOUNDATION.md').read_bytes())]
internal=''.join(f'{hashlib.sha256(data).hexdigest()}  {name}\n' for name,data in bundleFiles)
archive(bundle,bundleFiles+[('SHA256SUMS.txt',internal.encode())])
checks=''.join(f'{digest(p)}  {p.name}\n' for p in (runtime,source,pack,previewPack,completionPack,bundle,out/'verification.json'))
(out/'SHA256SUMS.txt').write_text(checks,encoding='utf-8')
print(json.dumps({'commit':release['commit'],'unit':counts,'artifacts':checks}))
