[CmdletBinding()]
param(
  [string]$RemoteRoot = "/sdcard/Download/LAFRYHI-Demo"
)

$ErrorActionPreference = "Stop"

function Write-Step {
  param([string]$Message)
  Write-Host "[DemoAssets] $Message"
}

function Invoke-Adb {
  param(
    [string]$AdbPath,
    [string]$Serial,
    [string[]]$Arguments
  )

  & $AdbPath -s $Serial @Arguments
  if ($LASTEXITCODE -ne 0) {
    throw "adb command failed: adb -s $Serial $($Arguments -join ' ')"
  }
}

$adbCmd = Get-Command adb -ErrorAction SilentlyContinue
if (-not $adbCmd) {
  throw "adb was not found. Install Android platform-tools or add adb to PATH."
}

$adbPath = $adbCmd.Source
Write-Step "Found adb at $adbPath"

$deviceLines = & $adbPath devices
if ($LASTEXITCODE -ne 0) {
  throw "adb devices failed."
}

$emulatorSerials = @()
foreach ($line in $deviceLines | Select-Object -Skip 1) {
  if ($line -match '^(emulator-[^\s]+)\s+device\s*$') {
    $emulatorSerials += $matches[1]
  }
}

if (-not $emulatorSerials) {
  throw "No connected emulator was found. Start an Android emulator whose serial begins with emulator-."
}

$serial = $emulatorSerials[0]
if ($emulatorSerials.Count -gt 1) {
  Write-Step "Multiple emulators detected. Using $serial and ignoring the others."
}
else {
  Write-Step "Using emulator $serial"
}

$sourceRoot = Join-Path $PSScriptRoot 'EmulatorImport'
$targets = @(
  @{ Local = Join-Path $sourceRoot 'Images'; Remote = "$RemoteRoot/Images" },
  @{ Local = Join-Path $sourceRoot 'Audio';  Remote = "$RemoteRoot/Audio"  },
  @{ Local = Join-Path $sourceRoot 'Music';  Remote = "$RemoteRoot/Music"  }
)

Write-Step "Creating remote folders under $RemoteRoot"
Invoke-Adb -AdbPath $adbPath -Serial $serial -Arguments @('shell', 'mkdir', '-p', "$RemoteRoot/Images", "$RemoteRoot/Audio", "$RemoteRoot/Music", "$RemoteRoot/Export")

foreach ($target in $targets) {
  $files = Get-ChildItem -LiteralPath $target.Local -File
  if (-not $files) {
    throw "No files found in $($target.Local)"
  }

  foreach ($file in $files) {
    $remoteFile = "$($target.Remote)/$($file.Name)"
    Write-Step "Pushing $($file.Name) to $remoteFile"
    Invoke-Adb -AdbPath $adbPath -Serial $serial -Arguments @('push', $file.FullName, $remoteFile)

    Write-Step "Scanning $remoteFile"
    Invoke-Adb -AdbPath $adbPath -Serial $serial -Arguments @(
      'shell', 'am', 'broadcast',
      '-a', 'android.intent.action.MEDIA_SCANNER_SCAN_FILE',
      '-d', "file://$remoteFile"
    )
  }
}

Write-Step "Export folder created at $RemoteRoot/Export"
Write-Step "Done. The emulator now has DemoAssets imported and scanned."

