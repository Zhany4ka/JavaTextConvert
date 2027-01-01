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

# --- End-to-end CLI smoke checks -------------------------------------------

function Invoke-Cli {
    param([string[]]$CliArgs, [string]$StandardInput)

    $base = Join-Path $outDir ('smoke-' + [guid]::NewGuid().ToString('N'))
    $stdoutPath = $base + '.out'
    $stderrPath = $base + '.err'
    $stdinPath = $base + '.in'

    $arguments = @('-cp', ('"' + $runClassPath + '"'), 'EncryptDecrypt')
    foreach ($cliArg in $CliArgs) {
        $arguments += '"' + $cliArg + '"'
    }
    $parameters = @{
        FilePath = 'java'
        ArgumentList = $arguments
        NoNewWindow = $true
        PassThru = $true
        Wait = $true
        RedirectStandardOutput = $stdoutPath
        RedirectStandardError = $stderrPath
    }
    if ($PSBoundParameters.ContainsKey('StandardInput')) {
        [IO.File]::WriteAllText($stdinPath, $StandardInput, (New-Object Text.UTF8Encoding($false)))
        $parameters.RedirectStandardInput = $stdinPath
    }

    try {
        $process = Start-Process @parameters
        $result = [pscustomobject]@{
            ExitCode = $process.ExitCode
            Out = [IO.File]::ReadAllText($stdoutPath, [Text.Encoding]::UTF8).Replace("`r`n", "`n").Trim()
            Err = [IO.File]::ReadAllText($stderrPath, [Text.Encoding]::UTF8).Replace("`r`n", "`n").Trim()
        }
    } finally {
        Remove-Item $stdoutPath, $stderrPath, $stdinPath -Force -ErrorAction SilentlyContinue
    }
    return $result
}

function Assert-CliResult {
    param([string]$Name, $Result, [int]$ExitCode, [string]$ExpectOut, [string]$ExpectErr)

    if ($Result.ExitCode -ne $ExitCode) {
        throw "CLI smoke check '$Name': expected exit code $ExitCode but was $($Result.ExitCode)"
    }
    if ($PSBoundParameters.ContainsKey('ExpectOut') -and $Result.Out -ne $ExpectOut) {
        throw "CLI smoke check '$Name': expected stdout <$ExpectOut> but was <$($Result.Out)>"
    }
    if ($PSBoundParameters.ContainsKey('ExpectErr') -and $Result.Err -ne $ExpectErr) {
        throw "CLI smoke check '$Name': expected stderr <$ExpectErr> but was <$($Result.Err)>"
    }
}

$result = Invoke-Cli -CliArgs @('encode', 'AZBY')
Assert-CliResult -Name 'encode arguments' -Result $result -ExitCode 0 -ExpectOut '1 26 2 25' -ExpectErr ''

$result = Invoke-Cli -CliArgs @('decode', '1,26,2,25')
Assert-CliResult -Name 'decode separators' -Result $result -ExitCode 0 -ExpectOut 'AZBY' -ExpectErr ''

$result = Invoke-Cli -CliArgs @('shift', '-1', 'AZ')
Assert-CliResult -Name 'negative shift key' -Result $result -ExitCode 0 -ExpectOut 'ZY' -ExpectErr ''

# Build the sample word from code points so this script stays ASCII-only and
# is parsed correctly by Windows PowerShell even without a UTF-8 BOM.
$cyrillicWord = -join ([char[]](0x041F, 0x0440, 0x0438, 0x0432, 0x0435, 0x0442))
$result = Invoke-Cli -CliArgs @('--alphabet', 'cyrillic', 'encode') -StandardInput ($cyrillicWord + "`n")
Assert-CliResult -Name 'Cyrillic stdin encode' -Result $result -ExitCode 0 -ExpectOut '17 18 10 3 6 20' -ExpectErr ''

$result = Invoke-Cli -CliArgs @('--alphabet', 'cyrillic', 'decode') -StandardInput "17 18 10 3 6 20`n"
Assert-CliResult -Name 'Cyrillic stdin decode' -Result $result -ExitCode 0 -ExpectOut $cyrillicWord -ExpectErr ''

$result = Invoke-Cli -CliArgs @('decode', '27')
Assert-CliResult -Name 'invalid data' -Result $result -ExitCode 1 -ExpectOut '' `
    -ExpectErr "Invalid token '27': expected a number from 1 to 26."

$result = Invoke-Cli -CliArgs @('affine', '5', '8', 'AFFINECIPHER')
Assert-CliResult -Name 'affine arguments' -Result $result -ExitCode 0 -ExpectOut 'IHHWVCSWFRCP' -ExpectErr ''

$result = Invoke-Cli -CliArgs @('unaffine', '5', '8', 'IHHWVCSWFRCP')
Assert-CliResult -Name 'unaffine arguments' -Result $result -ExitCode 0 -ExpectOut 'AFFINECIPHER' -ExpectErr ''

$result = Invoke-Cli -CliArgs @('vigenere', 'LEMON', 'ATTACKATDAWN')
Assert-CliResult -Name 'vigenere arguments' -Result $result -ExitCode 0 -ExpectOut 'LXFOPVEFRNHR' -ExpectErr ''

$result = Invoke-Cli -CliArgs @('unvigenere', 'LEMON', 'LXFOPVEFRNHR')
Assert-CliResult -Name 'unvigenere arguments' -Result $result -ExitCode 0 -ExpectOut 'ATTACKATDAWN' -ExpectErr ''

$result = Invoke-Cli -CliArgs @('affine', '2', '1', 'A')
Assert-CliResult -Name 'invalid affine key' -Result $result -ExitCode 2 -ExpectOut '' `
    -ExpectErr "Invalid affine key 'a' = 2: it must be coprime with the alphabet size 26.`nRun with --help for usage."

$cyrillicCipher = -join ([char[]](0x041F, 0x0441, 0x0438, 0x0433, 0x0435, 0x0443))
$cyrillicKey = -join ([char[]](0x0430, 0x0431))
$result = Invoke-Cli -CliArgs @('--alphabet', 'cyrillic', 'unvigenere', $cyrillicKey) `
    -StandardInput ($cyrillicCipher + "`n")
Assert-CliResult -Name 'Cyrillic Vigenere stdin' -Result $result -ExitCode 0 -ExpectOut $cyrillicWord -ExpectErr ''

$result = Invoke-Cli -CliArgs @('shift')
Assert-CliResult -Name 'missing key' -Result $result -ExitCode 2 -ExpectOut '' `
    -ExpectErr "Missing key for 'shift'.`nRun with --help for usage."

$result = Invoke-Cli -CliArgs @('--help')
Assert-CliResult -Name 'help' -Result $result -ExitCode 0 -ExpectErr ''
if (-not $result.Out.Contains('Usage:') -or -not $result.Out.Contains('Exit status: 0 success')) {
    throw "CLI smoke check 'help': usage text is incomplete"
}

$result = Invoke-Cli -CliArgs @() -StandardInput ("AZ BY!`nencrypt`n")
Assert-CliResult -Name 'interactive prompts' -Result $result -ExitCode 0 -ExpectErr ''
if (-not $result.Out.EndsWith('1 26 2 25')) {
    throw "CLI smoke check 'interactive prompts': expected the encoded result but got <$($result.Out)>"
}

Write-Host 'CLI smoke checks passed.'
Write-Host 'All checks passed.'
