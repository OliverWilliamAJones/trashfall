param([switch]$Launch, [string]$BuildFolder = '')
$ErrorActionPreference = 'Stop'
Set-StrictMode -Version Latest
$projectRoot = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot '..'))
if ($BuildFolder -and $BuildFolder -notmatch '^[a-zA-Z0-9-]+$') { throw 'BuildFolder must be a single folder name using letters, numbers or hyphens.' }
$destinationRoot = if ($BuildFolder) { Join-Path $projectRoot "dist\$BuildFolder" } else { Join-Path $projectRoot 'dist' }
$packageOutput = Join-Path $destinationRoot 'TrashFall'
if ($env:OS -ne 'Windows_NT') { throw 'Build the Windows package on Windows.' }
$jdkBin = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME 'bin' } else {
    $javaCommand = Get-Command javac.exe -ErrorAction SilentlyContinue
    if (-not $javaCommand) { throw 'Install a full JDK 25 or newer; set JAVA_HOME or put its bin folder on PATH.' }
    Split-Path $javaCommand.Source
}
foreach ($tool in @('java.exe','javac.exe','jlink.exe','jpackage.exe')) {
    if (-not (Test-Path -LiteralPath (Join-Path $jdkBin $tool))) { throw "Missing $tool in the selected JDK: $jdkBin" }
}
$jdkRelease = Get-Content -LiteralPath (Join-Path (Split-Path $jdkBin) 'release') -Raw
if ($jdkRelease -notmatch 'OS_ARCH="(amd64|x86_64)"') { throw 'This script supports Windows x64 (amd64) only. Use an x64 JDK.' }
if ($jdkRelease -notmatch 'JAVA_VERSION="(\d+)' -or [int]$Matches[1] -lt 25) {
    throw 'TrashFall requires JDK 25 or newer to build.'
}
$env:JAVA_HOME = Split-Path $jdkBin

# Only these named generated directories are ever removed. Check resolved boundaries first.
function Remove-GeneratedDirectory([string]$path) {
    $absolute = [IO.Path]::GetFullPath($path)
    $allowed = @((Join-Path $projectRoot 'target\package'), $packageOutput)
    if ($absolute -notin $allowed) { throw "Refusing to remove unexpected path: $absolute" }
    # Also reject redirected parents, such as a dist junction pointing outside this workspace.
    $ancestor = $absolute
    while ($ancestor -ne $projectRoot) {
        if ((Test-Path -LiteralPath $ancestor) -and
            ((Get-Item -LiteralPath $ancestor -Force).Attributes -band [IO.FileAttributes]::ReparsePoint)) {
            throw "Refusing to use a redirected output path: $ancestor"
        }
        $ancestor = Split-Path $ancestor
    }
    if (Test-Path -LiteralPath $absolute) {
        # Reject junctions/symlinks anywhere in the generated tree before recursive removal.
        $entries = @((Get-Item -LiteralPath $absolute)) + @(Get-ChildItem -LiteralPath $absolute -Force -Recurse)
        if ($entries | Where-Object { $_.Attributes -band [IO.FileAttributes]::ReparsePoint }) {
            throw "Refusing to remove a generated tree containing a link: $absolute"
        }
        Remove-Item -LiteralPath $absolute -Recurse -Force
    }
}
Push-Location $projectRoot
try {
    if (-not (Test-Path -LiteralPath '.\mvnw.cmd')) { throw 'Maven Wrapper is missing. Restore the repository wrapper files.' }
    $stage = Join-Path $projectRoot 'target\package'
    $output = $packageOutput
    if (Get-Process TrashFall -ErrorAction SilentlyContinue | Where-Object { $_.Path -eq (Join-Path $output 'TrashFall.exe') }) { throw 'Close the running TrashFall application before rebuilding its folder.' }
    Remove-GeneratedDirectory $stage
    & .\mvnw.cmd -B -ntp clean verify
    if ($LASTEXITCODE -ne 0) { throw 'Maven verification failed. Packaging stopped.' }
    & .\mvnw.cmd -B -ntp dependency:copy-dependencies '-DincludeScope=runtime' '-DoutputDirectory=target/package/dependencies'
    if ($LASTEXITCODE -ne 0) { throw 'Could not collect runtime dependencies.' }
    if (-not (Test-Path -LiteralPath (Join-Path $stage 'dependencies'))) {
        throw 'Runtime dependency collection did not finish. Check network access and rerun the script.'
    }
    $modules = Join-Path $stage 'modules'
    $inputFolder = Join-Path $stage 'input'
    New-Item -ItemType Directory -Force -Path $modules,$inputFolder | Out-Null
    $fxJars = @(Get-ChildItem -LiteralPath (Join-Path $stage 'dependencies') -Filter 'javafx-*-win.jar')
    if ($fxJars.Count -ne 3) { throw 'Expected three Windows JavaFX modules (base, graphics, controls). Check the dependency platform.' }
    $fxJars | Copy-Item -Destination $modules
    $version = ([xml](Get-Content -LiteralPath 'pom.xml' -Raw)).project.version
    $artifact = "trashfall-$version.jar"
    Copy-Item -LiteralPath (Join-Path 'target' $artifact) -Destination $inputFolder
    $runtime = Join-Path $stage 'runtime'
    & (Join-Path $jdkBin 'jlink.exe') --module-path "$modules;$env:JAVA_HOME\jmods" --add-modules javafx.controls,java.desktop --strip-debug --no-header-files --no-man-pages --output $runtime
    if ($LASTEXITCODE -ne 0) { throw 'jlink failed to build the bundled Java/JavaFX runtime.' }
    Remove-GeneratedDirectory $output
    & (Join-Path $jdkBin 'jpackage.exe') --type app-image --name TrashFall --app-version $version --vendor Binfinite --description 'Five-level waste sorting game' --input $inputFolder --main-jar $artifact --main-class org.binfinite.trashfall.fx.Launcher --runtime-image $runtime --dest $destinationRoot --java-options '--add-modules=javafx.controls,java.desktop' --java-options '--enable-native-access=javafx.graphics'
    if ($LASTEXITCODE -ne 0) { throw 'jpackage failed. Check the output above.' }
    Copy-Item -LiteralPath 'scripts/run-packaged-dev.ps1' -Destination $output
    $licenses = Join-Path $output 'licenses'
    New-Item -ItemType Directory -Force -Path $licenses | Out-Null
    Copy-Item -LiteralPath 'src/main/resources/assets/fonts/Jersey20-OFL.txt' -Destination $licenses
    Copy-Item -LiteralPath 'src/main/resources/assets/showman/LICENSE-original-audio.txt' -Destination $licenses
    $sourceRevision = (& git rev-parse HEAD | Out-String).Trim()
    $sourceDirty = [bool](& git status --porcelain --untracked-files=normal)
    $appHash = (Get-FileHash -LiteralPath (Join-Path $output "app\$artifact") -Algorithm SHA256).Hash
    @("Source revision: $sourceRevision", "Uncommitted source changes: $sourceDirty", "Built UTC: $([DateTime]::UtcNow.ToString('o'))", "Application SHA256: $appHash") | Set-Content -LiteralPath (Join-Path $output 'build-info.txt')
    Copy-Item -LiteralPath 'README.md' -Destination $output
    Copy-Item -LiteralPath 'docs' -Destination (Join-Path $output 'docs') -Recurse
    Write-Host "Packaged: $output"
    Write-Host 'Copy or zip the WHOLE TrashFall folder, including app and runtime. The exe alone is not enough.'
    if ($Launch) { Start-Process -FilePath (Join-Path $output 'TrashFall.exe') -WorkingDirectory $output }
} finally { Pop-Location }
