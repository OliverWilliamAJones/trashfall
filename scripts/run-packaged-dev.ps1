$ErrorActionPreference = 'Stop'
# This file is also copied beside TrashFall.exe when packaging.
$executable = Join-Path $PSScriptRoot 'TrashFall.exe'
if (-not (Test-Path -LiteralPath $executable)) {
    $executable = Join-Path $PSScriptRoot '..\dist\TrashFall\TrashFall.exe'
}
if (-not (Test-Path -LiteralPath $executable)) { throw 'Build the standard Windows package first.' }
$previousOptions = $env:JAVA_TOOL_OPTIONS
try {
    $env:JAVA_TOOL_OPTIONS = "$previousOptions -Dtrashfall.dev=true"
    Start-Process -FilePath ([IO.Path]::GetFullPath($executable)) -WorkingDirectory (Split-Path $executable)
} finally { $env:JAVA_TOOL_OPTIONS = $previousOptions }
