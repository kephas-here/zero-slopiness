#!/usr/bin/env bash
# Installs the amalitech-lab skill into your coding agents' skill folders (macOS / Linux / WSL / Git Bash).
# Re-run after every trainer update to push the latest rules.
#
#   ./install.sh                         # all known agents
#   ./install.sh claude codex            # just these
#   ./install.sh --project /path/to/repo # into one repo instead (shared with the repo)
#   ./install.sh --dir /some/skills/dir  # any other agent's skills folder
#   ./install.sh --uninstall             # remove from all known agents

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
SOURCE="$SCRIPT_DIR/skills/amalitech-lab"
NAME="amalitech-lab"

target_for() {
  case "$1" in
    claude) echo "$HOME/.claude/skills" ;;   # Claude Code
    codex)  echo "$HOME/.codex/skills" ;;    # OpenAI Codex CLI
    agents) echo "$HOME/.agents/skills" ;;   # shared Agent Skills path read by several agents
    *) return 1 ;;
  esac
}

install_to() {
  local dest="$1/$NAME"
  mkdir -p "$1"
  rm -rf "$dest"
  cp -R "$SOURCE" "$dest"
  chmod +x "$dest/scripts/scan.py" 2>/dev/null || true
  echo "Installed -> $dest"
}

uninstall_from() {
  local dest="$1/$NAME"
  if [ -d "$dest" ]; then rm -rf "$dest"; echo "Removed  -> $dest"; fi
}

ALL_AGENTS=(claude codex agents)

case "${1:-}" in
  --project)
    [ -n "${2:-}" ] || { echo "Usage: $0 --project /path/to/repo" >&2; exit 1; }
    install_to "$2/.claude/skills"
    install_to "$2/.agents/skills"
    ;;
  --dir)
    [ -n "${2:-}" ] || { echo "Usage: $0 --dir /path/to/skills" >&2; exit 1; }
    install_to "$2"
    ;;
  --uninstall)
    for a in "${ALL_AGENTS[@]}"; do uninstall_from "$(target_for "$a")"; done
    ;;
  -h|--help)
    sed -n '2,9p' "$0" | sed 's/^# \{0,1\}//'
    ;;
  *)
    agents=("$@")
    [ ${#agents[@]} -gt 0 ] || agents=("${ALL_AGENTS[@]}")
    for a in "${agents[@]}"; do
      if dir="$(target_for "$a")"; then install_to "$dir"
      else echo "Unknown agent '$a' (known: ${ALL_AGENTS[*]}); use --dir for others" >&2; fi
    done
    ;;
esac
