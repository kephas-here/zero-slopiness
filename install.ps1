# Installs the amalitech-lab skill into your coding agents' skill folders (Windows; also works with pwsh on macOS/Linux).
# Re-run after every trainer update to push the latest rules.
#
#   .\install.ps1                              # all known agents
#   .\install.ps1 -Agents claude,codex         # just these
#   .\install.ps1 -Project C:\path\to\lab-repo # into one repo instead (shared with the repo)
#   .\install.ps1 -Dir C:\some\skills\dir      # any other agent's skills folder
#   .\install.ps1 -Uninstall                   # remove from all known agents
#
# If scripts are blocked:  powershell -ExecutionPolicy Bypass -File .\install.ps1

param(
    [string[]]$Agents = @("claude", "codex", "agents"),
    [string]$Project,
    [string]$Dir,
    [switch]$Uninstall
)

$ErrorActionPreference = "Stop"
$name = "amalitech-lab"
$source = Join-Path (Join-Path $PSScriptRoot "skills") $name

$targets = @{
    "claude" = Join-Path (Join-Path $HOME ".claude") "skills"   # Claude Code
    "codex"  = Join-Path (Join-Path $HOME ".codex") "skills"    # OpenAI Codex CLI
    "agents" = Join-Path (Join-Path $HOME ".agents") "skills"   # shared Agent Skills path read by several agents
}

function Install-Skill([string]$skillsDir) {
    $dest = Join-Path $skillsDir $name
    New-Item -ItemType Directory -Force $skillsDir | Out-Null
    if (Test-Path $dest) { Remove-Item -Recurse -Force $dest }
    Copy-Item -Recurse $source $dest
    Write-Host "Installed -> $dest"
}

function Uninstall-Skill([string]$skillsDir) {
    $dest = Join-Path $skillsDir $name
    if (Test-Path $dest) { Remove-Item -Recurse -Force $dest; Write-Host "Removed  -> $dest" }
}

if ($Project) {
    Install-Skill (Join-Path (Join-Path $Project ".claude") "skills")
    Install-Skill (Join-Path (Join-Path $Project ".agents") "skills")
    return
}
if ($Dir) { Install-Skill $Dir; return }

foreach ($a in $Agents) {
    if (-not $targets.ContainsKey($a)) { Write-Warning "Unknown agent '$a' (known: $($targets.Keys -join ', ')); use -Dir for others"; continue }
    if ($Uninstall) { Uninstall-Skill $targets[$a] } else { Install-Skill $targets[$a] }
}
