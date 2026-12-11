"""Generated CI fixture only. No user-world path accepted."""
from pathlib import Path
import json,struct
root=Path('build/safety-server');assert (root/'COMPLETION_PREPARED.txt').exists()
world=root/'isolated-completion-fixture';assert (world/'level.dat').exists()
pack=world/'datapacks/completion-test';(pack/'data/human_journey/core').mkdir(parents=True,exist_ok=True)
example=Path('example-experimental-completion-datapack')
for p in example.rglob('*'):
 if p.is_file():
  dst=pack/p.relative_to(example);dst.parent.mkdir(parents=True,exist_ok=True);dst.write_bytes(p.read_bytes())
# Known corrupt existing record, no fabricated status promotion.
p=world/'region/r.-19.6.mca';assert not p.exists()
header=bytearray(8192);slot=(-600%32)+(200%32)*32;header[slot*4:slot*4+4]=((2<<8)|1).to_bytes(4,'big')
payload=b'\x00\x00\x00\x04\x02bad'
p.write_bytes(header+payload+bytes(4096-len(payload)))
