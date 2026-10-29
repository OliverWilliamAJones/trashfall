$ErrorActionPreference = 'Stop'
$projectRoot = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot '..'))
$previousOptions = $env:JAVA_TOOL_OPTIONS
Push-Location $projectRoot
try {
    $env:JAVA_TOOL_OPTIONS = "$previousOptions -Dtrashfall.dev=true"
    & .\mvnw.cmd javafx:run
    if ($LASTEXITCODE -ne 0) { throw 'Developer launch failed.' }
} finally { $env:JAVA_TOOL_OPTIONS = $previousOptions; Pop-Location }
