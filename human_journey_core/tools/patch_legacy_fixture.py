from pathlib import Path
import struct,zlib,sys,math
root=Path(sys.argv[1]).resolve()
assert root.parent.name=='safety-server' and root.parent.parent.name=='build',root
p=root/'region/r.0.0.mca';cx=cz=20;slot=cx+cz*32
with p.open('r+b') as f:
 f.seek(slot*4);loc=int.from_bytes(f.read(4),'big');assert loc
 f.seek((loc>>8)*4096);n=int.from_bytes(f.read(4),'big');assert f.read(1)==b'\x02';raw=zlib.decompress(f.read(n-1))
 old=b'\x08\x00\x06Status'+struct.pack('>H',14)+b'minecraft:full'
 assert raw.count(old)==1;raw=raw.replace(old,b'\x08\x00\x06Status'+struct.pack('>H',14)+b'liquid_carvers')
 marker=b'\x03\x00\x0bDataVersion';i=raw.index(marker)+len(marker);raw=raw[:i]+struct.pack('>i',2860)+raw[i+4:]
 payload=zlib.compress(raw);body=struct.pack('>i',len(payload)+1)+b'\x02'+payload
 f.seek(0,2);offset=math.ceil(f.tell()/4096);sectors=math.ceil(len(body)/4096);assert sectors<256
 f.seek(offset*4096);f.write(body+b'\x00'*(sectors*4096-len(body)));f.seek(slot*4);f.write(((offset<<8)|sectors).to_bytes(4,'big'))
print('Synthetic legacy fixture: data version 2860 / liquid_carvers; real worlds untouched')
