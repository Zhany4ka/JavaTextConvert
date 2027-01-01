#requires -Version 5.1
<#
.SYNOPSIS
Compiles the project and packages a runnable JAR under out/.

.DESCRIPTION
The JAR has EncryptDecrypt as its Main-Class, so the CLI can be started with
`java -jar out/javatextconvert.jar`. Build output is ignored by git.
#>

$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $PSScriptRoot
$outDir = Join-Path $root 'out'
$classesDir = Join-Path $outDir 'jar-classes'
$jarPath = Join-Path $outDir 'javatextconvert.jar'

function Invoke-Tool {
    param([string]$FilePath, [string[]]$Arguments)
    & $FilePath @Arguments
    if ($LASTEXITCODE -ne 0) {
        throw "$FilePath exited with code $LASTEXITCODE"
    }
}

function Resolve-JarTool {
    $command = Get-Command 'jar' -ErrorAction SilentlyContinue
    if ($command) {
        return $command.Source
    }
    $java = Get-Command 'java' -ErrorAction SilentlyContinue
    if (-not $java) {
        throw 'java was not found on PATH.'
    }
    # java prints these settings to stderr; capture them without letting
    # Windows PowerShell turn the native stderr into a terminating error.
    $previousErrorAction = $ErrorActionPreference
    $ErrorActionPreference = 'Continue'
    try {
        $javaHome = (& java -XshowSettings:properties -version 2>&1 |
            Select-String -Pattern '^\s*java\.home = (.+)$' |
            ForEach-Object { $_.Matches[0].Groups[1].Value.Trim() } |
            Select-Object -First 1)
    } finally {
        $ErrorActionPreference = $previousErrorAction
    }
    if (-not $javaHome) {
        throw 'Could not determine java.home to locate the jar tool.'
    }
    $executable = if ([Environment]::OSVersion.Platform -eq [PlatformID]::Win32NT) { 'jar.exe' } else { 'jar' }
    $candidate = Join-Path (Join-Path $javaHome 'bin') $executable
    if (-not (Test-Path $candidate)) {
        throw "Could not find the jar tool under $javaHome."
    }
    return $candidate
}

$jarTool = Resolve-JarTool

if (Test-Path $classesDir) {
    Remove-Item -Recurse -Force $classesDir
}
New-Item -ItemType Directory -Force -Path $classesDir | Out-Null
if (Test-Path $jarPath) {
    Remove-Item -Force $jarPath
}

$sources = @(Get-ChildItem -Path $root -Filter '*.java' -File | ForEach-Object { $_.FullName })
if ($sources.Count -eq 0) {
    throw 'No main sources found.'
}

Invoke-Tool 'javac' (@('-d', $classesDir) + $sources)
Invoke-Tool $jarTool @('--create', '--file', $jarPath, '--main-class', 'EncryptDecrypt', '-C', $classesDir, '.')

if (-not (Test-Path $jarPath)) {
    throw 'The JAR was not created.'
}
Write-Host "Built $jarPath"
