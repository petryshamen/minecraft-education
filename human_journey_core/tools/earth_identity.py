"""Read-only local operator enrollment. No terrain completion or activation."""
import argparse,hashlib,json,os,pathlib,struct,re
XS=(-767,-256,256,766)
ZS=(-320,-128,128,320)
def sha(b): return hashlib.sha256(b).hexdigest()
def record(world,x,z):
    p=world/'region'/f'r.{x//32}.{z//32}.mca'
    if p.is_symlink(): raise ValueError('linked region refused')
    with p.open('rb') as f:
        size=os.fstat(f.fileno()).st_size
        if size<8192: raise ValueError('missing header')
        f.seek(((x%32)+32*(z%32))*4);loc=struct.unpack('>I',f.read(4))[0];off=(loc>>8)*4096;n=loc&255
        if off<8192 or not n or off+n*4096>size: raise ValueError('missing/invalid allocation')
        f.seek(off);length=struct.unpack('>I',f.read(4))[0]
        if not 2<=length<=4194304 or length+4>n*4096: raise ValueError('invalid length')
        data=f.read(length)
        if len(data)!=length or data[0] not in (1,2,3): raise ValueError('external/unsupported record')
        return data
def create(world,manifest,provenance):
    if not (world/'level.dat').is_file() or not (world/'region').is_dir(): raise ValueError('world root required')
    if not re.fullmatch('[0-9a-f]{64}',provenance): raise ValueError('64 lowercase hex provenance SHA-256 required')
    if not re.fullmatch('[a-z0-9_.-]+:[a-z0-9_./-]+',manifest) or len(manifest)>128: raise ValueError('namespaced manifest ID required')
    samples=[]
    for cx in XS:
        for cz in ZS:
            found=None
            for dx,dz in sorted(((dx,dz) for dx in range(-8,9) for dz in range(-8,9)),key=lambda v:(abs(v[0])+abs(v[1]),v)):
                x,z=cx+dx,cz+dz
                if not -768<=x<768 or not -384<=z<384: continue
                try: data=record(world,x,z)
                except (OSError,ValueError,struct.error): continue
                found={'chunk_x':x,'chunk_z':z,'sha256':sha(data)};break
            if found is None: raise ValueError(f'no stored sample near [{cx},{cz}]')
            samples.append(found)
    name=str(world.resolve(strict=True)).replace('\\','/')
    if os.name=='nt': name=name.lower()
    return {'schema_version':1,'manifest_id':manifest,'root_sha256':sha(('hj-earth-root-v1\n'+name).encode()),'provenance_sha256':provenance,'reviewed_import':True,'samples':samples}
def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--world',type=pathlib.Path,required=True);p.add_argument('--output',type=pathlib.Path,required=True);p.add_argument('--manifest-id',required=True);p.add_argument('--provenance-sha256',required=True);p.add_argument('--i-confirm-reviewed-offline-import',action='store_true',required=True);a=p.parse_args()
    world=a.world.resolve(strict=True);out=a.output.resolve()
    if out==world or world in out.parents or out.exists(): p.error('output must be new and outside world')
    if any(v.is_symlink() for v in (a.world,*a.world.parents)): p.error('linked world refused')
    data=create(world,a.manifest_id,a.provenance_sha256)
    with out.open('x',encoding='utf-8') as f: json.dump(data,f,indent=2);f.write('\n')
    print('Trust record created outside world. Review/install manually. Saved chunk readiness not certified.')
if __name__=='__main__': main()
