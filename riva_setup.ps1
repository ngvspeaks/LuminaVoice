# Riva Setup Script for LuminaVoice (PowerShell Version)
$RivaVersion = "2.14.0"
$RivaDir = "riva_quickstart_v$RivaVersion"

if (-not $env:NGC_API_KEY) {
    Write-Error "Error: NGC_API_KEY environment variable is not set."
    exit 1
}

Write-Host "Initializing Riva v$RivaVersion setup..."

# Create directory
if (-not (Test-Path $RivaDir)) {
    New-Item -ItemType Directory -Path $RivaDir
}
Set-Location $RivaDir

# Download Riva Quick Start using the local ngc.exe
Write-Host "Downloading Riva Quick Start scripts..."
& ..\ngc.exe registry resource download-version "nvidia/riva/riva_quickstart:$RivaVersion"

if ($LASTEXITCODE -ne 0) {
    Write-Error "Failed to download Riva Quick Start."
    exit 1
}

# The download creates a folder like riva_quickstart_v2.14.0
# We need to find where it downloaded.
$DownloadedDir = Get-ChildItem -Directory | Where-Object { $_.Name -like "riva_quickstart*" } | Select-Object -First 1
if ($DownloadedDir) {
    Set-Location $DownloadedDir.FullName
}

Write-Host "Riva initialization complete. Please run the init and start scripts manually if needed."
Write-Host "Note: riva_init.sh and riva_start.sh typically require a bash environment."
