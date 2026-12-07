"""Copy only the disposable CI fixture into the test client's saves."""
from pathlib import Path
import shutil
root=Path('build').resolve()
source=root/'safety-server/isolated-earth-fixture'
client=root/'preview-client-smoke'
destination=client/'saves/preview-fixture'
if not (root/'safety-server/PREVIEW_SERVER_OK.json').is_file(): raise SystemExit('validated disposable fixture required')
if destination.exists(): raise SystemExit('refusing to replace client fixture')
destination.parent.mkdir(parents=True,exist_ok=True)
shutil.copytree(source,destination)
(client/'options.txt').write_text('renderDistance:4\nsimulationDistance:5\nmaxFps:30\nenableVsync:false\nonboardAccessibility:false\npauseOnLostFocus:false\n',encoding='utf-8')
print('Disposable connected-client fixture ready; no real world accessed')
