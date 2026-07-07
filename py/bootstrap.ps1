#Requires -Version 5.1
<#
.SYNOPSIS
  Bootstrap the qmetry-automation skill on Windows.

.DESCRIPTION
  1. Ensure Python 3.10+ is installed (offers to install via winget)
  2. Create a venv under py\.venv and install requirements
  3. Prompt for QMetry + Jira credentials (idempotent - keeps existing values)
  4. Write them to %USERPROFILE%\.config\{qmetry,jira}\ with current-user-only ACL
  5. Validate live (Invoke-WebRequest) and run the Python doctor
  6. Check Node.js (npx) and wire the Playwright browser MCP server for AI agents

.EXAMPLE
  PS> .\py\bootstrap.ps1

  # If PowerShell complains about ExecutionPolicy, either run:
  PS> powershell -ExecutionPolicy Bypass -File .\py\bootstrap.ps1
  # ...or double-click py\bootstrap.cmd which handles the policy for you.
#>

$ErrorActionPreference = 'Stop'

function Say($msg)   { Write-Host "==> $msg" -ForegroundColor Cyan }
function Ok($msg)    { Write-Host "[OK] $msg" -ForegroundColor Green }
function Warn($msg)  { Write-Host "[!]  $msg" -ForegroundColor Yellow }
function Err-Msg($msg) { Write-Host "[X]  $msg" -ForegroundColor Red }
function Header($t)  { Write-Host ""; Write-Host $t -ForegroundColor White; Write-Host ('-' * 60) }

# Repo layout - this script lives in py\
$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$RepoRoot  = (Resolve-Path (Join-Path $ScriptDir '..')).Path
$PyDir     = Join-Path $RepoRoot 'py'
$VenvDir   = Join-Path $PyDir '.venv'

# -----------------------------------------------------------------------------
# Step 1 - Python 3.10+
# -----------------------------------------------------------------------------
Header '1/6  Python 3.10+'

function Find-Python {
  $tries = @(
    @{ exe = 'py';      pre = @('-3') },
    @{ exe = 'python';  pre = @() },
    @{ exe = 'python3'; pre = @() }
  )
  foreach ($t in $tries) {
    if (-not (Get-Command $t.exe -ErrorAction SilentlyContinue)) { continue }
    try {
      $argList = $t.pre + @('-c', 'import sys; print(f"{sys.version_info[0]}.{sys.version_info[1]}")')
      $ver = (& $t.exe @argList 2>$null) | Select-Object -First 1
      if (-not $ver) { continue }
      $parts = $ver.Trim() -split '\.'
      $maj = [int]$parts[0]; $min = [int]$parts[1]
      if ($maj -gt 3 -or ($maj -eq 3 -and $min -ge 10)) {
        return [pscustomobject]@{ Bin = $t.exe; Pre = $t.pre; Ver = $ver.Trim() }
      }
    } catch { continue }
  }
  return $null
}

$py = Find-Python
if ($py) {
  # Resolve a concrete path for the message; py launcher may not have a single fixed path.
  try { $resolved = (Get-Command $py.Bin -ErrorAction SilentlyContinue).Source } catch { $resolved = $py.Bin }
  if (-not $resolved) { $resolved = $py.Bin }
  Ok "Python $($py.Ver) is already installed at $resolved - using the existing install. No action needed for this step."
} else {
  Warn 'Python 3.10+ not found on PATH.'
  $reply = Read-Host 'Install Python 3.12 via winget? [Y/n]'
  if ($reply -match '^[Nn]') { Err-Msg 'Aborted.'; exit 1 }

  if (-not (Get-Command winget -ErrorAction SilentlyContinue)) {
    Err-Msg "winget not available. Install 'App Installer' from Microsoft Store, or download Python from https://www.python.org/downloads/windows/"
    exit 1
  }

  Say 'Installing Python.Python.3.12 via winget (silent)...'
  winget install -e --id Python.Python.3.12 --accept-source-agreements --accept-package-agreements --silent
  if ($LASTEXITCODE -ne 0) { Err-Msg 'winget install failed.'; exit 1 }

  # Refresh PATH in this session so the new install is visible
  $env:Path = [System.Environment]::GetEnvironmentVariable('Path', 'Machine') + ';' +
              [System.Environment]::GetEnvironmentVariable('Path', 'User')

  $py = Find-Python
  if (-not $py) {
    Err-Msg 'Python still not detected. Close this terminal, open a new one, and re-run.'
    exit 1
  }
  Ok "Installed Python $($py.Ver)."
}

$PyExe = $py.Bin
$PyPre = $py.Pre

# -----------------------------------------------------------------------------
# Step 2 - Windows long-path support
# -----------------------------------------------------------------------------
# Windows enforces a 260-character path limit unless LongPathsEnabled is set in
# the registry AND the kernel has been rebooted. pip extracts packages like
# playwright/lxml/jinja2 into deeply nested folders that routinely exceed 260
# chars, so without this flag the install half-completes and dies with
# "FileNotFoundError: ... \\?\..." errors that hide the real cause. Surface the
# problem up-front so the user fixes it once instead of debugging cryptic pip
# failures.

function Test-LongPathsEnabled {
  try {
    $lp = Get-ItemProperty -Path 'HKLM:\SYSTEM\CurrentControlSet\Control\FileSystem' `
            -Name LongPathsEnabled -ErrorAction Stop
    return ([int]$lp.LongPathsEnabled -eq 1)
  } catch {
    return $false
  }
}

if (-not (Test-LongPathsEnabled)) {
  Header '2/6  Windows long-path support'
  Warn 'Long-path support is DISABLED in the Windows registry.'
  Warn 'pip will likely fail extracting packages with deeply nested files'
  Warn '(playwright, lxml, jinja2, etc.) and the install will half-complete.'
  Write-Host ''
  Write-Host 'To fix, open a NEW PowerShell window AS ADMINISTRATOR and run:'
  Write-Host ''
  Write-Host '  Set-ItemProperty -Path "HKLM:\SYSTEM\CurrentControlSet\Control\FileSystem" `' -ForegroundColor Yellow
  Write-Host '    -Name "LongPathsEnabled" -Value 1' -ForegroundColor Yellow
  Write-Host ''
  Write-Host 'Then REBOOT Windows (required - the kernel only re-reads the flag at boot):'
  Write-Host ''
  Write-Host '  shutdown /r /t 0' -ForegroundColor Yellow
  Write-Host ''
  Write-Host 'After reboot, re-run this bootstrap script.'
  Write-Host ''
  $reply = Read-Host 'Continue anyway and risk a half-installed venv? [y/N]'
  if ($reply -notmatch '^[Yy]') {
    Err-Msg 'Aborted. Enable LongPathsEnabled, reboot, then re-run.'
    exit 1
  }
  Warn 'Continuing with long-path support disabled - pip may fail.'
} else {
  Ok 'Long-path support is enabled.'
}

# -----------------------------------------------------------------------------
# Step 3 - venv + requirements
# -----------------------------------------------------------------------------
Header '3/6  Virtualenv + requirements'

if (-not (Test-Path $VenvDir)) {
  Say "Creating venv at $VenvDir"
  & $PyExe @PyPre -m venv $VenvDir
  if ($LASTEXITCODE -ne 0) { Err-Msg 'Failed to create venv.'; exit 1 }
}

$VenvPython = Join-Path $VenvDir 'Scripts\python.exe'
if (-not (Test-Path $VenvPython)) { Err-Msg "venv python not found at $VenvPython"; exit 1 }

& $VenvPython -m pip install --quiet --upgrade pip
& $VenvPython -m pip install --quiet -r (Join-Path $PyDir 'requirements.txt')
if ($LASTEXITCODE -ne 0) { Err-Msg 'pip install failed.'; exit 1 }
& $VenvPython -m pip install --quiet -e $PyDir
if ($LASTEXITCODE -ne 0) { Err-Msg 'pip install -e (ai_generator) failed.'; exit 1 }
Ok "Dependencies installed in $VenvDir"

# -----------------------------------------------------------------------------
# Step 4 - credentials (idempotent)
# -----------------------------------------------------------------------------
Header '4/6  Credentials'

$QmetryDir = Join-Path $env:USERPROFILE '.config\qmetry'
$JiraDir   = Join-Path $env:USERPROFILE '.config\jira'
New-Item -ItemType Directory -Force -Path $QmetryDir | Out-Null
New-Item -ItemType Directory -Force -Path $JiraDir   | Out-Null

function Read-FileOrEmpty($path) {
  if (Test-Path $path) {
    $raw = Get-Content -Raw -Path $path -ErrorAction SilentlyContinue
    if ($null -ne $raw) { return $raw.Trim() }
  }
  return ''
}

function Mask-Secret($s) {
  if (-not $s) { return '(empty)' }
  $n = $s.Length
  if ($n -le 8) { return '****' }
  return "$($s.Substring(0,8))...$($s.Substring($n-3,3)) (length=$n)"
}

function Read-Secret($prompt) {
  $sec = Read-Host -Prompt $prompt -AsSecureString
  $b = [System.Runtime.InteropServices.Marshal]::SecureStringToBSTR($sec)
  try { return [System.Runtime.InteropServices.Marshal]::PtrToStringAuto($b) }
  finally { [System.Runtime.InteropServices.Marshal]::ZeroFreeBSTR($b) }
}

function Write-Secret($path, $value) {
  $tmp = "$path.tmp"
  $utf8NoBom = New-Object System.Text.UTF8Encoding($false)
  [IO.File]::WriteAllText($tmp, $value, $utf8NoBom)
  Move-Item -Force $tmp $path

  # Restrict ACL: disable inheritance, grant FullControl to current user only.
  try {
    $acl = Get-Acl $path
    $acl.SetAccessRuleProtection($true, $false)
    foreach ($r in @($acl.Access)) { $acl.RemoveAccessRule($r) | Out-Null }
    $me = [System.Security.Principal.WindowsIdentity]::GetCurrent().Name
    $rule = New-Object System.Security.AccessControl.FileSystemAccessRule(
      $me, 'FullControl', 'Allow')
    $acl.AddAccessRule($rule)
    Set-Acl -Path $path -AclObject $acl
  } catch {
    Warn "Could not restrict ACL on $path (continuing): $($_.Exception.Message)"
  }
}

# QMetry API key
$existingKey = Read-FileOrEmpty (Join-Path $QmetryDir 'api_key')
if ($existingKey) {
  Write-Host "Current QMetry API key: $(Mask-Secret $existingKey)"
  $reply = Read-Host 'Keep it? [Y/n]'
  if ($reply -match '^[Nn]') { $qmKey = Read-Secret 'New QMetry Open API key' }
  else { $qmKey = $existingKey }
} else {
  Write-Host 'QMetry Open API key. Get one from Jira -> QMetry -> Configuration -> Open API.'
  $qmKey = Read-Secret 'Paste it'
}
if (-not $qmKey) { Err-Msg 'QMetry API key is required.'; exit 1 }

# QMetry base URL
$existingBase = Read-FileOrEmpty (Join-Path $QmetryDir 'base_url')
$defaultBase  = if ($existingBase) { $existingBase } else { 'https://qtmcloud.qmetry.com/rest/api/latest' }
Write-Host 'QMetry server:'
Write-Host '  1) US  (qtmcloud.qmetry.com)         [default]'
Write-Host '  2) AU  (syd-qtmcloud.qmetry.com)'
Write-Host '  3) Custom'
$choice = Read-Host 'Choice [1]'
switch ($choice) {
  '2'     { $qmBase = 'https://syd-qtmcloud.qmetry.com/rest/api/latest' }
  '3'     { $qmBase = Read-Host 'Base URL' }
  default { $qmBase = $defaultBase }
}

# Jira email
$existingEmail = Read-FileOrEmpty (Join-Path $JiraDir 'email')
$promptEmail   = if ($existingEmail) { "Jira email [$existingEmail]" } else { 'Jira email' }
$jiraEmail = Read-Host $promptEmail
if (-not $jiraEmail) { $jiraEmail = $existingEmail }
if (-not $jiraEmail) { Err-Msg 'Jira email is required.'; exit 1 }

# Jira API token
$existingTok = Read-FileOrEmpty (Join-Path $JiraDir 'api_token')
if ($existingTok) {
  Write-Host "Current Jira API token: $(Mask-Secret $existingTok)"
  $reply = Read-Host 'Keep it? [Y/n]'
  if ($reply -match '^[Nn]') {
    Write-Host 'Get a token at https://id.atlassian.com/manage-profile/security/api-tokens'
    $jiraTok = Read-Secret 'Paste it'
  } else { $jiraTok = $existingTok }
} else {
  Write-Host 'Generate a Jira API token at https://id.atlassian.com/manage-profile/security/api-tokens'
  $jiraTok = Read-Secret 'Paste it'
}
if (-not $jiraTok) { Err-Msg 'Jira API token is required.'; exit 1 }

Write-Secret (Join-Path $QmetryDir 'api_key')   $qmKey
Write-Secret (Join-Path $QmetryDir 'base_url')  $qmBase
Write-Secret (Join-Path $JiraDir   'email')     $jiraEmail
Write-Secret (Join-Path $JiraDir   'api_token') $jiraTok
Ok 'Wrote credential files under %USERPROFILE%\.config\ with current-user-only ACL'

# -----------------------------------------------------------------------------
# Step 5 - live validation
# -----------------------------------------------------------------------------
Header '5/6  Validation'

Say "Probing QMetry $qmBase/testcases/search ..."
$qmStatus = 0
try {
  $resp = Invoke-WebRequest -Method POST -Uri "$qmBase/testcases/search" `
    -Headers @{ 'apiKey' = $qmKey } -ContentType 'application/json' `
    -Body '{"filter":{"projectIds":[10000]}}' -UseBasicParsing -TimeoutSec 15
  $qmStatus = [int]$resp.StatusCode
} catch {
  if ($_.Exception.Response) { $qmStatus = [int]$_.Exception.Response.StatusCode }
}
if ($qmStatus -ge 200 -and $qmStatus -lt 400) {
  Ok "QMetry OK (HTTP $qmStatus)"
} elseif ($qmStatus -eq 401 -or $qmStatus -eq 403) {
  Err-Msg "QMetry rejected the key (HTTP $qmStatus) - re-check the API key."
} else {
  Warn "QMetry returned HTTP $qmStatus - not a clear pass; check the base URL."
}

Say 'Probing Jira /rest/api/3/myself ...'
$pair  = "${jiraEmail}:${jiraTok}"
$basic = [Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes($pair))
$jiraStatus = 0
try {
  $resp = Invoke-WebRequest -Method GET -Uri 'https://constructiviq.atlassian.net/rest/api/3/myself' `
    -Headers @{ 'Authorization' = "Basic $basic" } -UseBasicParsing -TimeoutSec 15
  $jiraStatus = [int]$resp.StatusCode
} catch {
  if ($_.Exception.Response) { $jiraStatus = [int]$_.Exception.Response.StatusCode }
}
if ($jiraStatus -ge 200 -and $jiraStatus -lt 300) {
  Ok "Jira OK (HTTP $jiraStatus)"
} elseif ($jiraStatus -eq 401 -or $jiraStatus -eq 403) {
  Err-Msg "Jira rejected the credentials (HTTP $jiraStatus) - refresh the token."
} else {
  Warn "Jira returned HTTP $jiraStatus - check connectivity."
}

# Final smoke check
if (Test-Path (Join-Path $PyDir 'ai_generator')) {
  Say "Running 'python -m ai_generator doctor --offline' ..."
  Push-Location $RepoRoot
  $env:PYTHONPATH = $PyDir
  try { & $VenvPython -m ai_generator doctor --offline } catch { Warn "Doctor reported issues - run the full doctor for details." }
  Pop-Location
}

# -----------------------------------------------------------------------------
# Step 6 - AI agent wiring (Node.js + browser MCP)
# -----------------------------------------------------------------------------
Header '6/6  AI agent wiring (Node.js + browser MCP)'

function Find-NodeVersion {
  if (-not (Get-Command node -ErrorAction SilentlyContinue)) { return $null }
  try {
    $ver = (node --version) 2>$null | Select-Object -First 1
    if (-not $ver) { return $null }
    $major = [int](($ver.Trim().TrimStart('v') -split '\.')[0])
    if ($major -ge 18) { return $ver.Trim() }
  } catch { }
  return $null
}

$nodeVer = Find-NodeVersion
if ($nodeVer) {
  Ok "Node.js $nodeVer found - npx can run the Playwright browser MCP server."
} else {
  Warn 'Node.js 18+ not found on PATH. The Playwright browser MCP server needs Node.js (npx).'
  $reply = Read-Host 'Install Node.js LTS via winget? [Y/n]'
  if ($reply -match '^[Nn]') {
    Warn 'Skipped. Install Node.js 18+ from https://nodejs.org and re-run this script to finish MCP wiring.'
  } elseif (-not (Get-Command winget -ErrorAction SilentlyContinue)) {
    Warn "winget not available. Install 'App Installer' from Microsoft Store, or download Node.js 18+ from https://nodejs.org"
  } else {
    Say 'Installing OpenJS.NodeJS.LTS via winget (silent)...'
    winget install -e --id OpenJS.NodeJS.LTS --accept-source-agreements --accept-package-agreements --silent
    if ($LASTEXITCODE -ne 0) {
      Warn 'winget install failed. Install Node.js 18+ from https://nodejs.org'
    } else {
      # Refresh PATH in this session so the new install is visible
      $env:Path = [System.Environment]::GetEnvironmentVariable('Path', 'Machine') + ';' +
                  [System.Environment]::GetEnvironmentVariable('Path', 'User')
      $nodeVer = Find-NodeVersion
      if ($nodeVer) {
        Ok "Installed Node.js $nodeVer."
      } else {
        Warn 'Node.js still not detected in this session. Close this terminal, open a new one, and re-run if MCP fails. https://nodejs.org'
      }
    }
  }
}

Write-Host ''
Write-Host 'Browser MCP wiring status:'
Write-Host '  - Claude Code: uses the repo .mcp.json (already committed). Answer Yes when'
Write-Host '    prompted to enable the "playwright" server. If you previously declined, run:'
Write-Host '      claude mcp reset-project-choices'
Write-Host '  - Cursor: uses the repo .cursor\mcp.json (project-scoped). Enable the playwright'
Write-Host '    server once under Settings -> MCP if prompted.'

# Antigravity uses a user-level MCP config. Merge the playwright server into it,
# covering both the current (config\) and older preview (antigravity\) layouts.
function Merge-GeminiMcp($CfgFile) {
  $dir = Split-Path -Parent $CfgFile
  New-Item -ItemType Directory -Force -Path $dir | Out-Null

  $cfg = $null
  if (Test-Path $CfgFile) {
    try {
      $raw = Get-Content -Raw -Path $CfgFile -ErrorAction Stop
      if ($raw -and $raw.Trim()) { $cfg = $raw | ConvertFrom-Json }
    } catch {
      Warn "Existing $CfgFile is not valid JSON - backing it up to mcp_config.json.bak and starting fresh."
      Copy-Item -Force $CfgFile "$CfgFile.bak"
      $cfg = $null
    }
  }
  if ($null -eq $cfg) { $cfg = [pscustomobject]@{} }

  $playwrightServer = @{
    command = 'npx'
    args    = @('-y', '@playwright/mcp@latest', '--browser', 'chromium', '--test-id-attribute', 'data-testid')
  }

  # PowerShell 5.1: adding a property to a PSCustomObject needs Add-Member -Force.
  $serversProp = $cfg.PSObject.Properties['mcpServers']
  if ($serversProp -and $null -ne $serversProp.Value) {
    $cfg.mcpServers | Add-Member -NotePropertyName 'playwright' -NotePropertyValue $playwrightServer -Force
  } else {
    $cfg | Add-Member -NotePropertyName 'mcpServers' -NotePropertyValue ([pscustomobject]@{ playwright = $playwrightServer }) -Force
  }

  $json = $cfg | ConvertTo-Json -Depth 6
  $utf8NoBom = New-Object System.Text.UTF8Encoding($false)
  [IO.File]::WriteAllText($CfgFile, $json, $utf8NoBom)
  Ok "Antigravity: merged the playwright server into $CfgFile (other servers preserved)."
}

$gem = Join-Path $env:USERPROFILE '.gemini'
if (Test-Path $gem) {
  Merge-GeminiMcp (Join-Path $gem 'config\mcp_config.json')          # Antigravity 2.0 layout
  $preview = Join-Path $gem 'antigravity'
  if (Test-Path $preview) {
    Merge-GeminiMcp (Join-Path $preview 'mcp_config.json')           # older preview layout
  }
} else {
  Say 'Antigravity not detected (no %USERPROFILE%\.gemini directory) - skipped.'
  Say 'If you use Antigravity, launch it once so .gemini exists, then re-run this bootstrap.'
}

Write-Host ''
Ok 'Bootstrap complete.'
Write-Host 'Next steps (run from the repo root):'
Write-Host '  & py\.venv\Scripts\python.exe -m ai_generator doctor       # full check (live API)'
Write-Host '  & py\.venv\Scripts\python.exe -m ai_generator show         # display masked config'
Write-Host '  & py\.venv\Scripts\python.exe -m ai_generator configure    # change a value later'
