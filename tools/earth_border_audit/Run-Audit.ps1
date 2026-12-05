$ErrorActionPreference = 'Stop'
$bundled = Join-Path $env:USERPROFILE '.cache/codex-runtimes/codex-primary-runtime/dependencies/python/python.exe'
if (Test-Path -LiteralPath $bundled -PathType Leaf) {
    & $bundled -X utf8 -B "$PSScriptRoot/earth_border_audit.py" @args
    exit $LASTEXITCODE
}
$python = Get-Command python -ErrorAction SilentlyContinue
if ($python -and $python.Source -notmatch 'WindowsApps') {
    & $python.Source -X utf8 -B "$PSScriptRoot/earth_border_audit.py" @args
    exit $LASTEXITCODE
}
$launcher = Get-Command py -ErrorAction SilentlyContinue
if ($launcher) {
    & $launcher.Source -3 -X utf8 -B "$PSScriptRoot/earth_border_audit.py" @args
    exit $LASTEXITCODE
}
throw 'Python 3.11+ is required. No Minecraft, Java, Gradle or Python packages are required.'
