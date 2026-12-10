"""HJ Earth Completion Lab 1.0.0. Offline metadata, exact-record clones, semantic diffs.
No command in this module starts Minecraft or changes a chunk status.
"""
from __future__ import annotations
import argparse,collections,gzip,hashlib,io,json,math,os,pathlib,re,struct,sys,time,zlib
VERSION="1.0.0"
MAX_NBT=32*1024*1024
STATUS=["empty","structure_starts","structure_references","biomes","noise","surface","carvers","features","initialize_light","light","spawn","full"]
def digest(p):
    h=hashlib.sha256()
    with open(p,"rb") as f:
        for b in iter(lambda:f.read(1024*1024),b""):h.update(b)
    return h.hexdigest()
def status(s):
    s=s.removeprefix("minecraft:")
    return {"liquid_carvers":"carvers","heightmaps":"spawn"}.get(s,s)
class NBT:
    def __init__(self,b):self.b=memoryview(b);self.i=0;self.nodes=0
    def take(self,n):
        if n<0 or self.i+n>len(self.b):raise ValueError("truncated NBT")
        out=self.b[self.i:self.i+n].tobytes();self.i+=n;return out
    def num(self,f):return struct.unpack(">"+f,self.take(struct.calcsize(f)))[0]
    def string(self):return self.take(self.num("H")).decode("utf-8",errors="strict")
    def value(self,t,depth=0):
        self.nodes+=1
        if depth>64 or self.nodes>8_000_000:raise ValueError("NBT bounds")
        if t in (1,2,3,4,5,6):return self.num({1:"b",2:"h",3:"i",4:"q",5:"f",6:"d"}[t])
        if t==7:return self.take(self.num("i"))
        if t==8:return self.string()
        if t==9:
            sub=self.num("B");n=self.num("i")
            if n<0 or n>1_000_000 or (sub==0 and n):raise ValueError("NBT list bound")
            return [self.value(sub,depth+1) for _ in range(n)]
        if t==10:
            out={}
            while True:
                k=self.num("B")
                if not k:return out
                name=self.string()
                if name in out:raise ValueError("duplicate NBT key")
                out[name]=self.value(k,depth+1)
        if t in (11,12):
            n=self.num("i");width=4 if t==11 else 8
            if n<0 or n*width>MAX_NBT:raise ValueError("NBT array bound")
            return list(struct.unpack(">"+("i" if t==11 else "q")*n,self.take(n*width)))
        raise ValueError("unsupported NBT tag "+str(t))
    def root(self):
        if self.num("B")!=10:raise ValueError("compound root required")
        self.string();out=self.value(10)
        if self.i!=len(self.b):raise ValueError("trailing NBT bytes")
        return out
def inflate(b,kind):
    if kind not in (1,2,3):raise ValueError("unsupported compression "+str(kind))
    if kind==3:
        if len(b)>MAX_NBT:raise ValueError("NBT size")
        return b
    d=zlib.decompressobj(31 if kind==1 else 15)
    out=d.decompress(b,MAX_NBT+1)
    if len(out)>MAX_NBT or d.unconsumed_tail or not d.eof or d.unused_data:raise ValueError("invalid/oversized compressed stream")
    return out
def read_nbt(path):
    b=pathlib.Path(path).read_bytes()
    return NBT(inflate(b,1 if b[:2]==b"\x1f\x8b" else 3)).root()
def record(world,x,z):
    p=world/"region"/f"r.{x//32}.{z//32}.mca"
    if not p.is_file():raise ValueError(f"MISSING_REGION {x},{z}")
    with p.open("rb") as f:
        i=x%32+32*(z%32);f.seek(i*4);loc=f.read(4)
        if len(loc)!=4:raise ValueError("truncated region header")
        offset=int.from_bytes(loc[:3],"big");sectors=loc[3]
        if not offset or not sectors:raise ValueError(f"MISSING_RECORD {x},{z}")
        if offset<2:raise ValueError("header overlap")
        f.seek(offset*4096);head=f.read(5)
        if len(head)!=5:raise ValueError("truncated record header")
        length=int.from_bytes(head[:4],"big")
        if length<1 or length+4>sectors*4096:raise ValueError("invalid record length")
        code=head[4];external=bool(code&128)
        if external:
            if length!=1:raise ValueError("invalid external marker")
            ep=p.parent/f"c.{x}.{z}.mcc"
            if ep.stat().st_size>8*1024*1024:raise ValueError("external record bound")
            payload=ep.read_bytes()
            if len(payload)>8*1024*1024:raise ValueError("external record bound")
            raw=head
        else:
            payload=f.read(length-1)
            if len(payload)!=length-1:raise ValueError("truncated record")
            raw=head+payload;ep=None
    nbt=NBT(inflate(payload,code&127)).root()
    obj=nbt.get("Level",nbt)
    if obj.get("xPos")!=x or obj.get("zPos")!=z:raise ValueError("coordinate mismatch")
    return {"file":p,"external":ep,"raw":raw,"compressed_bytes":len(payload),"nbt":obj,"sha256":hashlib.sha256(raw+ (payload if external else b"")).hexdigest()}
def palette_values(container,n,minimum_bits):
    pal=container.get("palette")
    if not isinstance(pal,list) or not pal:raise ValueError("empty palette")
    if len(pal)==1:return [pal[0]]*n
    bits=max(minimum_bits,(len(pal)-1).bit_length());per=64//bits
    data=container.get("data",[])
    if len(data)!=(n+per-1)//per:raise ValueError("packed palette length mismatch")
    mask=(1<<bits)-1;out=[]
    for i in range(n):
        idx=((data[i//per]&((1<<64)-1))>>((i%per)*bits))&mask
        if idx>=len(pal):raise ValueError("palette index")
        out.append(pal[idx])
    return out
def canonical(o):
    return json.dumps(o,sort_keys=True,separators=(",",":"),ensure_ascii=True,default=lambda x:{"bytes":x.hex()})
def block_key(v):return canonical(v)
def sections(nbt):
    out={}
    for s in nbt.get("sections",nbt.get("Sections",[])):
        y=s["Y"]
        if y in out:raise ValueError("duplicate section")
        out[y]=s
    return out
AIR={"Name":"minecraft:air"}
def diff(before,after):
    a=sections(before);b=sections(after);blocks=biomes=0;examples=[];changes=collections.Counter()
    for y in sorted(set(a)|set(b)):
        left=a.get(y,{});right=b.get(y,{})
        av=palette_values(left["block_states"],4096,4) if "block_states" in left else [AIR]*4096
        bv=palette_values(right["block_states"],4096,4) if "block_states" in right else [AIR]*4096
        for i,(old,new) in enumerate(zip(av,bv)):
            if old==new:continue
            blocks+=1;changes[(block_key(old),block_key(new))]+=1
            if len(examples)<64:examples.append({"x":before["xPos"]*16+i%16,"y":y*16+i//256,"z":before["zPos"]*16+(i//16)%16,"before":old,"after":new})
        if ("biomes" in left)!=("biomes" in right):biomes+=64
        elif "biomes" in left:
            biomes+=sum(x!=z for x,z in zip(palette_values(left["biomes"],64,1),palette_values(right["biomes"],64,1)))
    meta={}
    for name in sorted((set(before)|set(after))-{"sections","Sections"}):
        old=canonical(before.get(name));new=canonical(after.get(name))
        if old!=new:meta[name]={"before_sha256":hashlib.sha256(old.encode()).hexdigest(),"after_sha256":hashlib.sha256(new.encode()).hexdigest(),"before":json.loads(old) if len(old)<=400 else "[large value: see hash]","after":json.loads(new) if len(new)<=400 else "[large value: see hash]"}
    lights={}
    for y in sorted(set(a)|set(b)):
        for k in ("SkyLight","BlockLight"):
            if a.get(y,{}).get(k)!=b.get(y,{}).get(k):lights[f"{y}:{k}"]="changed"
    return {"block_changes":blocks,"biome_cell_changes":biomes,"block_examples":examples,"block_transitions":[{"before":json.loads(k[0]),"after":json.loads(k[1]),"count":v} for k,v in sorted(changes.items())],"metadata_changes":meta,"lighting_changes":lights}
def valid_world(p):
    p=pathlib.Path(p).resolve(strict=True)
    if not p.is_dir() or not (p/"level.dat").is_file() or not (p/"region").is_dir():raise ValueError("explicit Overworld save required")
    return p
def points(s):
    values=[]
    for pair in s.split(";"):
        v=pair.split(",")
        if len(v)!=2:raise ValueError("use x,z;x,z chunk coordinates")
        x,z=map(int,v)
        if not -768<=x<768 or not -384<=z<384:raise ValueError("outside bounded Earth sample")
        values.append((x,z))
    if not 1<=len(values)<=16:raise ValueError("1..16 sample points")
    return values
def describe(world,coords):
    result=[]
    for x,z in coords:
        try:
            r=record(world,x,z);n=r["nbt"];s=sections(n)
            biome=sorted({v for sec in s.values() for v in sec.get("biomes",{}).get("palette",[])})
            names=sorted({v["Name"] for sec in s.values() for v in sec.get("block_states",{}).get("palette",[])})
            result.append({"chunk":[x,z],"status":n.get("Status"),"data_version":n.get("DataVersion"),"biomes":biome,"block_palette":names,"record_sha256":r["sha256"]})
        except Exception as ex:result.append({"chunk":[x,z],"error":str(ex)})
    return result
def prepare(world,targets,dependencies,out):
    if len(targets)>4:raise ValueError("four target cap")
    out=pathlib.Path(out).resolve()
    if out.exists():raise ValueError("clone output must not exist")
    if world==out or world in out.parents or out in world.parents:raise ValueError("clone cannot overlap source")
    if "earth-completion-lab" not in str(out):raise ValueError("isolated lab output required")
    report=json.loads(pathlib.Path(dependencies).read_text())
    dep=report.get("minecraft:full",report.get("full",{}))["accumulated"]
    if not 1<=len(dep)<=16 or any(status(s) not in STATUS for s in dep):raise ValueError("invalid native dependency report")
    required={}
    for x,z in targets:
        for dx in range(1-len(dep),len(dep)):
            for dz in range(1-len(dep),len(dep)):
                k=(x+dx,z+dz)
                if not -768<=k[0]<768 or not -384<=k[1]<384:raise ValueError("dependency outside canonical Earth")
                req=STATUS.index(status(dep[max(abs(dx),abs(dz))]))
                required[k]=max(req,required.get(k,0))
    if len(required)>2304:raise ValueError("bounded dataset cap")
    records={};sources={};ledger=[]
    # Validate ALL dependencies before creating the output.
    for k,req in sorted(required.items()):
        r=record(world,*k);s=status(r["nbt"].get("Status",""))
        if s not in STATUS or STATUS.index(s)<STATUS.index("carvers"):raise ValueError(f"EARLY_STATUS {k} {s}")
        stored=r.pop("nbt")["Status"]
        records[k]=r
        if sum(v["compressed_bytes"] for v in records.values())>64*1024*1024:raise ValueError("compressed dataset memory cap")
        for p in (r["file"],r["external"]):
            if p and p not in sources:sources[p]=digest(p)
        ledger.append({"chunk":k,"stored":stored,"required":STATUS[req],"sha256":r["sha256"]})
    sources[world/"level.dat"]=digest(world/"level.dat")
    region=out/"world"/"region";region.mkdir(parents=True)
    (out/"world"/"level.dat").write_bytes((world/"level.dat").read_bytes())
    groups=collections.defaultdict(list)
    for k,r in records.items():groups[(k[0]//32,k[1]//32)].append((k,r))
    for (rx,rz),items in groups.items():
        header=bytearray(8192);body=bytearray();offset=2
        for (x,z),r in sorted(items):
            raw=r["raw"];n=(len(raw)+4095)//4096
            if n>255:raise ValueError("region sector cap")
            idx=x%32+32*(z%32);header[idx*4:idx*4+4]=(offset<<8|n).to_bytes(4,"big")
            body.extend(raw);body.extend(bytes(n*4096-len(raw)));offset+=n
            if r["external"]:(region/r["external"].name).write_bytes(r["external"].read_bytes())
        (region/f"r.{rx}.{rz}.mca").write_bytes(header+body)
    config={"schema":1,"tool":VERSION,"disposable":True,"generation_allowed":False,"targets":targets,"allowed":sorted(required),"source_file_hashes":{str(p.relative_to(world)):v for p,v in sources.items()},"records":ledger,"native_dependency_sha256":digest(dependencies),"production_safe":False}
    (out/"eula.txt").write_text("eula=true\n")
    (out/"server.properties").write_text("server-ip=127.0.0.1\nserver-port=0\nonline-mode=false\nwhite-list=true\nmax-players=0\nlevel-name=world\nview-distance=2\nsimulation-distance=2\nspawn-protection=0\nmax-tick-time=120000\n")
    for p,h in sources.items():
        if digest(p)!=h:raise ValueError("SOURCE_CHANGED_DURING_COPY")
    (out/"LAB.json").write_text(json.dumps(config,indent=2))
    return {"targets":targets,"records":len(records),"source_files_hashed":len(sources),"clone_bytes":sum(p.stat().st_size for p in out.rglob("*") if p.is_file()),"input_unchanged":True}
def region_positions(world):
    found=set()
    for p in (pathlib.Path(world)/"region").glob("r.*.*.mca"):
        m=re.fullmatch(r"r\.(-?\d+)\.(-?\d+)\.mca",p.name)
        if not m:raise ValueError("invalid region filename")
        rx,rz=map(int,m.groups())
        with p.open("rb") as stream:header=stream.read(4096)
        if len(header)!=4096:raise ValueError("truncated region header")
        for i in range(1024):
            if int.from_bytes(header[i*4:i*4+4],"big"):found.add((rx*32+i%32,rz*32+i//32))
    return found
def compare(root):
    root=pathlib.Path(root);results={};unmatched=[]
    before=root/"normalized-before";after=root/"native-after"
    for p in sorted(after.glob("*.nbt")):
        b=before/p.name
        if not b.exists():unmatched.append(p.name);continue
        results[p.stem]=diff(read_nbt(b),read_nbt(p))
    missing=sorted(p.name for p in before.glob("*.nbt") if not (after/p.name).exists())
    manifest=json.loads((root/"LAB.json").read_text())
    unexpected=sorted(region_positions(root/"world")-set(map(tuple,manifest["allowed"])))
    return {"schema":1,"tool":VERSION,"unexpected_region_records":unexpected,"native_result":json.loads((root/"RESULT.json").read_text()) if (root/"RESULT.json").exists() else None,"compared_records":len(results),"block_changes":sum(r["block_changes"] for r in results.values()),"biome_cell_changes":sum(r["biome_cell_changes"] for r in results.values()),"after_without_baseline":unmatched,"baseline_without_after":missing,"chunks":results,"production_safe":False}
def verify(world,root):
    config=json.loads((pathlib.Path(root)/"LAB.json").read_text())
    return {name:digest(world/name)==h for name,h in config["source_file_hashes"].items()}
def peak_memory():
    try:
        if os.name!="nt":
            import resource
            return resource.getrusage(resource.RUSAGE_SELF).ru_maxrss*(1 if sys.platform=="darwin" else 1024)
        import ctypes
        from ctypes import wintypes
        class Counters(ctypes.Structure):
            _fields_=[("cb",wintypes.DWORD),("faults",wintypes.DWORD)]+[(n,ctypes.c_size_t) for n in ("peak_ws","ws","peak_pool","pool","peak_nonpaged","nonpaged","pagefile","peak_pagefile")]
        c=Counters();c.cb=ctypes.sizeof(c)
        ctypes.windll.kernel32.GetCurrentProcess.restype=wintypes.HANDLE
        ctypes.windll.psapi.GetProcessMemoryInfo.argtypes=[wintypes.HANDLE,ctypes.POINTER(Counters),wintypes.DWORD]
        ctypes.windll.psapi.GetProcessMemoryInfo.restype=wintypes.BOOL
        if ctypes.windll.psapi.GetProcessMemoryInfo(ctypes.windll.kernel32.GetCurrentProcess(),ctypes.byref(c),c.cb):return c.peak_ws
    except Exception:pass
    return None
def main():
    ap=argparse.ArgumentParser(description=__doc__)
    sub=ap.add_subparsers(dest="command",required=True)
    p=sub.add_parser("inspect");p.add_argument("--world",required=True);p.add_argument("--points",required=True)
    p=sub.add_parser("prepare");p.add_argument("--world",required=True);p.add_argument("--targets",required=True);p.add_argument("--dependencies",required=True);p.add_argument("--out",required=True)
    p=sub.add_parser("compare");p.add_argument("--root",required=True)
    p=sub.add_parser("verify-source");p.add_argument("--world",required=True);p.add_argument("--root",required=True)
    a=ap.parse_args();start=time.monotonic()
    if a.command=="inspect":result=describe(valid_world(a.world),points(a.points))
    elif a.command=="prepare":result=prepare(valid_world(a.world),points(a.targets),a.dependencies,a.out)
    elif a.command=="verify-source":result=verify(valid_world(a.world),a.root)
    else:result=compare(a.root)
    print(json.dumps({"duration_seconds":time.monotonic()-start,"peak_working_set_bytes":peak_memory(),"result":result},indent=2))
if __name__=="__main__":main()
