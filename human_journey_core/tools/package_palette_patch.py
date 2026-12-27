"""Focused completion patch validation bundle; no world reads or completion."""
from pathlib import Path
import hashlib,json,os,zipfile,xml.etree.ElementTree as ET
root=Path.cwd();out=root/'build/release';out.mkdir(parents=True,exist_ok=True);version='0.24.0'
def archive(path,entries):
    with zipfile.ZipFile(path,'x',zipfile.ZIP_DEFLATED,compresslevel=9) as z:
        for name,data in sorted(entries):
            info=zipfile.ZipInfo(name,(2026,1,1,0,0,0));info.compress_type=zipfile.ZIP_DEFLATED;z.writestr(info,data)
runtime=root/'build/libs'/f'human_journey_core-{version}.jar'
with zipfile.ZipFile(runtime) as z:
    assert json.loads(z.read('pack.mcmeta'))['pack']['pack_format']==64
    assert not any('EarthPaletteProbe' in n or 'SafetyServerValidation' in n or 'PreviewPerformanceSmoke' in n or 'PreviewClientSmoke' in n for n in z.namelist())
counts=dict(tests=0,failures=0,errors=0,skipped=0);suites=[]
for p in (root/'build/test-results/test').glob('TEST-*.xml'):
    suite=ET.parse(p).getroot();suites.append(suite.get('name'))
    assert '.wrap.completion.' in suite.get('name') or '.wrap.preview.' in suite.get('name')
    for k in counts:counts[k]+=int(suite.get(k,0))
assert counts['tests']>=40 and counts['failures']==counts['errors']==counts['skipped']==0,counts
seam=json.loads((root/'build/safety-server/SEAM_COMPLETION_SERVER_OK.json').read_text())
assert seam['changed_block_positions']==seam['changed_biome_cells']==seam['outside_saved_records']==0
assert seam['compared_chunks']==2484 and seam['canonical_positions_preserved'] and not seam['semantics_pending']
performance=json.loads((root/'build/preview-client-smoke/PREVIEW_PERFORMANCE.json').read_text())
assert len(performance['rows'])==6 and all(r['all_eligible_ready'] and r['visible_nonempty_alias_sections']>0 for r in performance['rows'])
stability=json.loads((root/'build/preview-client-smoke/PREVIEW_CLIENT_STARTUP_OK.json').read_text())
assert all(stability.get(k) for k in ['stationary_stability','ack_recovery','atomic_refresh','retreat_reapproach','native_light_unchanged_after_cleanup','datapack_disable_cleanup'])
native_preview=json.loads((root/'build/safety-server/PREVIEW_SERVER_OK.json').read_text())
assert native_preview['terrain_generation_steps']==0 and native_preview['owned_tickets_after_cleanup']==0
assert [r['ready'] for r in native_preview['performance']]==[110,210,342]
scheduler=json.loads((root/'build/reports/preview-scheduler-before-after.json').read_text())
moving=json.loads((root/'build/reports/preview-moving-before-after.json').read_text())
baseline=json.loads((root/'docs/measurements/preview-0.23.1-baseline.json').read_text())
report=dict(baseline=baseline,moving=moving,stability=stability,native_preview=native_preview,performance=performance,scheduler=scheduler,seam=seam,version=version,commit=os.environ['GITHUB_SHA'],focused=counts,suites=suites,
    normal_core_build=True,root_pack_mcmeta=64,terrain_completion_executed='synthetic native Forge fixtures only',gameplay_tested=False,
    native_dfu_versions=[2730,2860,4440],existing_only_guards_unchanged=True)
(out/'verification.json').write_text(json.dumps(report,indent=2),encoding='utf-8')
source=out/f'HumanJourneyCore-{version}-source.zip'
exclude={'build','releases','.gradle','.gradle-user-home','.gradle-project-cache','.tmp','.java-user-home','.hj','logs','__pycache__'}
files=[('human_journey_core/'+p.relative_to(root).as_posix(),p.read_bytes()) for p in root.rglob('*') if p.is_file() and not any(a in exclude for a in p.relative_to(root).parts)]
files.append(('.github/workflows/human-journey-core.yml',(root.parent/'.github/workflows/human-journey-core.yml').read_bytes()));archive(source,files)
example=root/'example-experimental-completion-datapack';pack=out/f'HumanJourneyCore-{version}-experimental-completion.zip'
archive(pack,[(p.relative_to(example).as_posix(),p.read_bytes()) for p in example.rglob('*') if p.is_file()])
probe=root/'build/libs'/f'human_journey_core-{version}-palette-probe.jar'
bundle=out/f'HumanJourneyCore-{version}-build.zip'
entries=[(p.name,p.read_bytes()) for p in [runtime,source,pack,probe,out/'verification.json',root/'docs/EXPERIMENTAL-COMPLETION.md',root/'CHANGELOG.md',root/'docs/SEAM-PERFORMANCE.md',root/'docs/measurements/preview-0.23.1-baseline.json',root/'docs/measurements/preview-0.24.0-candidate.json']]
checks=''.join(f'{hashlib.sha256(data).hexdigest()}  {name}\n' for name,data in entries)
archive(bundle,entries+[('SHA256SUMS.txt',checks.encode())])
(out/'SHA256SUMS.txt').write_text(checks+f'{hashlib.sha256(bundle.read_bytes()).hexdigest()}  {bundle.name}\n',encoding='utf-8')
print(json.dumps(report));print((out/'SHA256SUMS.txt').read_text())
