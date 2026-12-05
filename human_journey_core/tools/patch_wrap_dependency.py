from pathlib import Path
import struct,zlib,sys,math
root=Path(sys.argv[1]).resolve();assert root.parent.name=='safety-server' and root.parent.parent.name=='build'
status=(root.parent/'WRAP_DEPENDENCY_STATUS.txt').read_text().strip().encode();assert status!=b'minecraft:full'
cx,cz=762,-124;p=root/'region'/f'r.{cx//32}.{cz//32}.mca';slot=cx%32+(cz%32)*32
with p.open('r+b') as f:
 f.seek(slot*4);loc=int.from_bytes(f.read(4),'big');assert loc;f.seek((loc>>8)*4096);n=int.from_bytes(f.read(4),'big');assert f.read(1)==b'\x02';raw=zlib.decompress(f.read(n-1));old=b'\x08\x00\x06Status'+struct.pack('>H',14)+b'minecraft:full';assert raw.count(old)==1;raw=raw.replace(old,b'\x08\x00\x06Status'+struct.pack('>H',len(status))+status);payload=zlib.compress(raw);body=struct.pack('>i',len(payload)+1)+b'\x02'+payload;f.seek(0,2);off=math.ceil(f.tell()/4096);count=math.ceil(len(body)/4096);f.seek(off*4096);f.write(body+b'\x00'*(count*4096-len(body)));f.seek(slot*4);f.write(((off<<8)|count).to_bytes(4,'big'))
print('Synthetic wrap dependency [762,-124] minimum status:',status.decode())

# A separate synthetic CARVERS route demonstrates rejection, ordinary native completion and restart.
cx,cz=-768,-276;p=root/'region'/f'r.{cx//32}.{cz//32}.mca';slot=cx%32+(cz%32)*32
with p.open('r+b') as f:
 f.seek(slot*4);loc=int.from_bytes(f.read(4),'big');assert loc;f.seek((loc>>8)*4096);n=int.from_bytes(f.read(4),'big');assert f.read(1)==b'\x02';raw=zlib.decompress(f.read(n-1));old=b'\x08\x00\x06Status'+struct.pack('>H',14)+b'minecraft:full';assert raw.count(old)==1;status=b'minecraft:carvers';raw=raw.replace(old,b'\x08\x00\x06Status'+struct.pack('>H',len(status))+status);payload=zlib.compress(raw);body=struct.pack('>i',len(payload)+1)+b'\x02'+payload;f.seek(0,2);off=math.ceil(f.tell()/4096);count=math.ceil(len(body)/4096);f.seek(off*4096);f.write(body+b'\x00'*(count*4096-len(body)));f.seek(slot*4);f.write(((off<<8)|count).to_bytes(4,'big'))
print('Synthetic CARVERS lifecycle route [-768,-276]')
