<#
.SYNOPSIS
  Builds the World Clock APK, runs JVM unit tests, and copies the APK to dist\.

.DESCRIPTION
  Android Gradle Plugin does not officially support project paths containing non-ASCII
  characters. When this project is checked out under such a path (for example a Chinese
  workspace folder), the script mirrors the sources to an ASCII-only staging directory
  and builds there. The resulting APK is copied back to the project's dist\ folder.

.PARAMETER StageDir
  ASCII-only build directory. Defaults to <parent of GRADLE_USER_HOME>\Build\WorldClock.

.PARAMETER SkipTests
  Skip testDebugUnitTest.

.PARAMETER ConnectedTests
  Also run connectedDebugAndroidTest. Requires a booted emulator or connected device.

.EXAMPLE
  .\scripts\build.ps1

.EXAMPLE
  .\scripts\build.ps1 -StageDir 'D:\Android\Build\WorldClock' -ConnectedTests
#>
[CmdletBinding()]
param(
  [string]$StageDir = "",
  [switch]$SkipTests,
  [switch]$ConnectedTests
)

$ErrorActionPreference = 'Stop'
$projectRoot = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$isAsciiPath = $projectRoot -notmatch '[^\x00-\x7F]'

if ([string]::IsNullOrWhiteSpace($StageDir)) {
  if ($isAsciiPath) {
    $StageDir = $projectRoot
  } else {
    $base = if ($env:GRADLE_USER_HOME) {
      Split-Path -Parent $env:GRADLE_USER_HOME
    } else {
      [System.IO.Path]::GetPathRoot($projectRoot)
    }
    $StageDir = Join-Path $base 'Build\WorldClock'
  }
}
$StageDir = [System.IO.Path]::GetFullPath($StageDir)
if ($StageDir -match '[^\x00-\x7F]') {
  throw "StageDir must be an ASCII-only path. Current value: $StageDir"
}

$gradleProject = $projectRoot
if ($StageDir -ne $projectRoot) {
  New-Item -ItemType Directory -Path $StageDir -Force | Out-Null
  & robocopy $projectRoot $StageDir /MIR /XD build .gradle .idea .kotlin /NFL /NDL /NJH /NJS /NP | Out-Null
  if ($LASTEXITCODE -ge 8) {
    throw "Failed to mirror sources to the build directory (robocopy exit $LASTEXITCODE)"
  }
  $gradleProject = $StageDir
  Write-Host "Project path contains non-ASCII characters. Sources mirrored to: $gradleProject"
}

$tasks = @()
if (-not $SkipTests) { $tasks += 'testDebugUnitTest' }
if ($ConnectedTests) { $tasks += 'connectedDebugAndroidTest' }
$tasks += 'assembleDebug'

$gradlew = Join-Path $gradleProject 'gradlew.bat'
& $gradlew -p $gradleProject @tasks --console=plain
if ($LASTEXITCODE -ne 0) {
  throw "Gradle build failed (exit $LASTEXITCODE)"
}

$apk = Join-Path $gradleProject 'app\build\outputs\apk\debug\app-debug.apk'
if (-not (Test-Path -LiteralPath $apk)) {
  throw "Build output not found: $apk"
}

$version = 'debug'
$metadataPath = Join-Path $gradleProject 'app\build\outputs\apk\debug\output-metadata.json'
if (Test-Path -LiteralPath $metadataPath) {
  $metadata = Get-Content -Raw -Encoding UTF8 -LiteralPath $metadataPath | ConvertFrom-Json
  if ($metadata.elements -and $metadata.elements[0].versionName) {
    $version = $metadata.elements[0].versionName
  }
}

$distDir = Join-Path $projectRoot 'dist'
New-Item -ItemType Directory -Path $distDir -Force | Out-Null
$targetApk = Join-Path $distDir "WorldClock-v$version.apk"
Copy-Item -LiteralPath $apk -Destination $targetApk -Force
$sha256 = (Get-FileHash -Algorithm SHA256 -LiteralPath $targetApk).Hash.ToLowerInvariant()

Write-Host ""
Write-Host "BUILD SUCCEEDED"
Write-Host "APK: $targetApk"
Write-Host "SHA-256: $sha256"
