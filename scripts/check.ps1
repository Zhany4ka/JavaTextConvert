#requires -Version 5.1
<#
.SYNOPSIS
Compiles the project and runs every *Test class under tests/.

.DESCRIPTION
Uses only a JDK: there are no third-party test dependencies.
Build output goes to out/, which is ignored by git.
#>

$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $PSScriptRoot
$outDir = Join-Path $root 'out'
$mainOut = Join-Path $outDir 'main'
$testOut = Join-Path $outDir 'test'
$pathSeparator = [IO.Path]::PathSeparator

function Invoke-Tool {
    param([string]$FilePath, [string[]]$Arguments)
    & $FilePath @Arguments
    if ($LASTEXITCODE -ne 0) {
        throw "$FilePath exited with code $LASTEXITCODE"
    }
}

if (Test-Path $outDir) {
    Remove-Item -Recurse -Force $outDir
}
New-Item -ItemType Directory -Force -Path $mainOut, $testOut | Out-Null

$mainSources = @(Get-ChildItem -Path $root -Filter '*.java' -File | ForEach-Object { $_.FullName })
if ($mainSources.Count -eq 0) {
    throw 'No main sources found.'
}
Invoke-Tool 'javac' (@('-d', $mainOut) + $mainSources)

$testDir = Join-Path $root 'tests'
$testSources = @(Get-ChildItem -Path $testDir -Filter '*.java' -File | ForEach-Object { $_.FullName })
if ($testSources.Count -eq 0) {
    throw 'No test sources found.'
}
Invoke-Tool 'javac' (@('-d', $testOut, '-cp', $mainOut) + $testSources)

$suites = @(Get-ChildItem -Path $testDir -Filter '*Test.java' -File | ForEach-Object { $_.BaseName })
if ($suites.Count -eq 0) {
    throw 'No test suites found.'
}
$runClassPath = $mainOut + $pathSeparator + $testOut
foreach ($suite in $suites) {
    Invoke-Tool 'java' @('-cp', $runClassPath, $suite)
}

Write-Host 'All checks passed.'
