#!/usr/bin/env bash
#
# Bootstrap the qmetry-automation skill on a fresh machine:
#   1. Ensure Python 3.10+ is installed (offers to install it via the OS package manager)
#   2. Create a venv under py/.venv and install requirements
#   3. Prompt for QMetry + Jira credentials (idempotent — keeps existing values by default)
#   4. Write them to ~/.config/qmetry/ and ~/.config/jira/ with chmod 600
#   5. Validate live (curl) and run the Python doctor as a final smoke check
#   6. Wire up AI agents: check Node.js and configure the Playwright browser MCP
#
# Run from the repo root:    bash py/bootstrap.sh
# Or from anywhere:           bash /path/to/qa-automation/py/bootstrap.sh
#
set -euo pipefail

# ─────────────────────────────────────────────────────────────────────────────
# Colors (silently no-op if the terminal can't render them)
# ─────────────────────────────────────────────────────────────────────────────
if [ -t 1 ] && command -v tput >/dev/null 2>&1 && [ "$(tput colors 2>/dev/null || echo 0)" -ge 8 ]; then
  C_BOLD=$(tput bold); C_DIM=$(tput dim); C_RED=$(tput setaf 1)
  C_GREEN=$(tput setaf 2); C_YELLOW=$(tput setaf 3); C_BLUE=$(tput setaf 4)
  C_RESET=$(tput sgr0)
else
  C_BOLD=""; C_DIM=""; C_RED=""; C_GREEN=""; C_YELLOW=""; C_BLUE=""; C_RESET=""
fi

say()    { printf '%s\n' "${C_BLUE}==>${C_RESET} $*"; }
ok()     { printf '%s\n' "${C_GREEN}✓${C_RESET} $*"; }
warn()   { printf '%s\n' "${C_YELLOW}!${C_RESET} $*"; }
err()    { printf '%s\n' "${C_RED}✗${C_RESET} $*" >&2; }
header() { printf '\n%s\n%s\n' "${C_BOLD}$*${C_RESET}" "$(printf '%.0s─' {1..60})"; }

# ─────────────────────────────────────────────────────────────────────────────
# Locate repo root (script lives in py/)
# ─────────────────────────────────────────────────────────────────────────────
SCRIPT_DIR=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)
REPO_ROOT=$(cd -- "$SCRIPT_DIR/.." && pwd)
PY_DIR="$REPO_ROOT/py"
VENV_DIR="$PY_DIR/.venv"

# ─────────────────────────────────────────────────────────────────────────────
# Step 1 — ensure Python 3.10+
# ─────────────────────────────────────────────────────────────────────────────
header "1/5  Python 3.10+"

detect_python() {
  for candidate in python3.13 python3.12 python3.11 python3.10 python3 python; do
    if command -v "$candidate" >/dev/null 2>&1; then
      ver=$("$candidate" -c 'import sys; print("%d.%d" % sys.version_info[:2])' 2>/dev/null || echo "0.0")
      major=${ver%.*}; minor=${ver#*.}
      if [ "$major" -gt 3 ] || { [ "$major" -eq 3 ] && [ "$minor" -ge 10 ]; }; then
        PYTHON_BIN=$(command -v "$candidate")
        PYTHON_VER="$ver"
        return 0
      fi
    fi
  done
  return 1
}

install_python() {
  local os; os=$(uname -s)
  case "$os" in
    Linux)
      if [ -f /etc/os-release ]; then . /etc/os-release; fi
      case "${ID:-}${ID_LIKE:-}" in
        *debian*|*ubuntu*)
          say "Installing python3 via apt (sudo password may be required)"
          sudo apt-get update -y
          sudo apt-get install -y python3 python3-venv python3-pip
          ;;
        *fedora*|*rhel*|*centos*)
          say "Installing python3 via dnf"
          sudo dnf install -y python3 python3-pip
          ;;
        *arch*)
          say "Installing python via pacman"
          sudo pacman -Sy --noconfirm python python-pip
          ;;
        *suse*)
          say "Installing python3 via zypper"
          sudo zypper install -y python3 python3-pip
          ;;
        *)
          err "Unsupported Linux distribution. Install Python 3.10+ manually and re-run."
          return 1
          ;;
      esac
      ;;
    Darwin)
      if command -v brew >/dev/null 2>&1; then
        say "Installing python via brew"
        brew install python
      else
        err "Homebrew not found. Install it from https://brew.sh, then re-run."
        return 1
      fi
      ;;
    MINGW*|MSYS*|CYGWIN*)
      err "Detected Git Bash on Windows. Install Python from https://www.python.org/downloads/windows/ and re-run."
      return 1
      ;;
    *)
      err "Unsupported OS: $os. Install Python 3.10+ manually and re-run."
      return 1
      ;;
  esac
}

if detect_python; then
  ok "Python $PYTHON_VER is already installed at $PYTHON_BIN — using the existing install. No action needed for this step."
else
  warn "Python 3.10+ not found on PATH."
  printf '%s' "Install it now via the OS package manager? [Y/n] "
  read -r reply
  case "${reply:-Y}" in
    [Nn]*) err "Aborted."; exit 1 ;;
  esac
  install_python || exit 1
  detect_python || { err "Python still not detected after install."; exit 1; }
  ok "Installed Python $PYTHON_VER at $PYTHON_BIN."
fi

# ─────────────────────────────────────────────────────────────────────────────
# Step 2 — venv + requirements
# ─────────────────────────────────────────────────────────────────────────────
header "2/5  Virtualenv + requirements"

if [ ! -d "$VENV_DIR" ]; then
  say "Creating venv at $VENV_DIR"
  "$PYTHON_BIN" -m venv "$VENV_DIR"
fi
# shellcheck disable=SC1091
. "$VENV_DIR/bin/activate"

pip install --quiet --upgrade pip
pip install --quiet -r "$PY_DIR/requirements.txt"
# Editable install so "python -m ai_generator" works from any directory (idempotent)
pip install --quiet -e "$PY_DIR"
ok "Dependencies installed in $VENV_DIR"

# ─────────────────────────────────────────────────────────────────────────────
# Step 3 — collect credentials (idempotent)
# ─────────────────────────────────────────────────────────────────────────────
header "3/5  Credentials"

QMETRY_DIR="$HOME/.config/qmetry"
JIRA_DIR="$HOME/.config/jira"
mkdir -p "$QMETRY_DIR" "$JIRA_DIR"
chmod 700 "$QMETRY_DIR" "$JIRA_DIR" 2>/dev/null || true

read_or_empty() { [ -f "$1" ] && cat "$1" || true; }
mask_secret() {
  local s="$1"
  local n=${#s}
  if [ "$n" -le 8 ]; then printf '••••'; else printf '%s...%s (length=%d)' "${s:0:8}" "${s: -3}" "$n"; fi
}

# QMetry API key
existing_qm_key=$(read_or_empty "$QMETRY_DIR/api_key")
if [ -n "$existing_qm_key" ]; then
  printf '%s\n' "Current QMetry API key: $(mask_secret "$existing_qm_key")"
  printf '%s' "Keep it? [Y/n] "
  read -r reply
  case "${reply:-Y}" in
    [Nn]*)
      printf '%s' "New QMetry Open API key: "
      read -rs qm_key; printf '\n'
      ;;
    *) qm_key="$existing_qm_key" ;;
  esac
else
  printf '%s\n' "QMetry Open API key. Get one from Jira -> QMetry -> Configuration -> Open API."
  printf '%s' "Paste it: "
  read -rs qm_key; printf '\n'
fi
[ -z "$qm_key" ] && { err "QMetry API key is required."; exit 1; }

# QMetry base URL
existing_base=$(read_or_empty "$QMETRY_DIR/base_url")
default_base="${existing_base:-https://qtmcloud.qmetry.com/rest/api/latest}"
printf '%s\n' "QMetry server:"
printf '%s\n' "  1) US  (qtmcloud.qmetry.com)         [default]"
printf '%s\n' "  2) AU  (syd-qtmcloud.qmetry.com)"
printf '%s\n' "  3) Custom"
printf '%s' "Choice [1]: "
read -r choice
case "${choice:-1}" in
  2) qm_base="https://syd-qtmcloud.qmetry.com/rest/api/latest" ;;
  3) printf '%s' "Base URL: "; read -r qm_base ;;
  *) qm_base="$default_base" ;;
esac

# Jira email
existing_email=$(read_or_empty "$JIRA_DIR/email")
printf '%s' "Jira email${existing_email:+ [$existing_email]}: "
read -r jira_email
[ -z "$jira_email" ] && jira_email="$existing_email"
[ -z "$jira_email" ] && { err "Jira email is required."; exit 1; }

# Jira API token
existing_token=$(read_or_empty "$JIRA_DIR/api_token")
if [ -n "$existing_token" ]; then
  printf '%s\n' "Current Jira API token: $(mask_secret "$existing_token")"
  printf '%s' "Keep it? [Y/n] "
  read -r reply
  case "${reply:-Y}" in
    [Nn]*)
      printf '%s\n' "Get a token at https://id.atlassian.com/manage-profile/security/api-tokens"
      printf '%s' "Paste it: "
      read -rs jira_token; printf '\n'
      ;;
    *) jira_token="$existing_token" ;;
  esac
else
  printf '%s\n' "Jira API token. Generate one at https://id.atlassian.com/manage-profile/security/api-tokens"
  printf '%s' "Paste it: "
  read -rs jira_token; printf '\n'
fi
[ -z "$jira_token" ] && { err "Jira API token is required."; exit 1; }

# Write files atomically with 0600
write_secret() {
  local path="$1" value="$2"
  local tmp; tmp=$(mktemp "${path}.XXXXXX")
  printf '%s' "$value" > "$tmp"
  chmod 600 "$tmp" 2>/dev/null || true
  mv -f "$tmp" "$path"
}
write_secret "$QMETRY_DIR/api_key"  "$qm_key"
write_secret "$QMETRY_DIR/base_url" "$qm_base"
write_secret "$JIRA_DIR/email"      "$jira_email"
write_secret "$JIRA_DIR/api_token"  "$jira_token"
ok "Wrote $QMETRY_DIR/{api_key,base_url} and $JIRA_DIR/{email,api_token} (mode 0600)"

# ─────────────────────────────────────────────────────────────────────────────
# Step 4 — validate live
# ─────────────────────────────────────────────────────────────────────────────
header "4/5  Validation"

if command -v curl >/dev/null 2>&1; then
  say "Probing QMetry $qm_base/testcases/search ..."
  qm_status=$(curl -sS -o /dev/null -w '%{http_code}' \
    -X POST "$qm_base/testcases/search" \
    -H "apiKey: $qm_key" \
    -H "Content-Type: application/json" \
    -d '{"filter":{"projectIds":[10000]}}' || echo "000")
  case "$qm_status" in
    2*|3*) ok "QMetry OK (HTTP $qm_status)" ;;
    401|403) err "QMetry rejected the key (HTTP $qm_status) — re-check the API key." ;;
    *) warn "QMetry returned HTTP $qm_status — not a clear pass; check the base URL." ;;
  esac

  say "Probing Jira /rest/api/3/myself ..."
  jira_status=$(curl -sS -o /dev/null -w '%{http_code}' \
    -u "$jira_email:$jira_token" \
    "https://constructiviq.atlassian.net/rest/api/3/myself" || echo "000")
  case "$jira_status" in
    2*) ok "Jira OK (HTTP $jira_status)" ;;
    401|403) err "Jira rejected the credentials (HTTP $jira_status) — refresh the token." ;;
    *) warn "Jira returned HTTP $jira_status — check connectivity." ;;
  esac
else
  warn "curl not available — skipping live validation."
fi

# Final smoke check via the Python doctor
if [ -d "$PY_DIR/ai_generator" ]; then
  say "Running 'python -m ai_generator doctor --offline' ..."
  ( cd "$REPO_ROOT" && PYTHONPATH="$PY_DIR" python -m ai_generator doctor --offline ) || \
    warn "Doctor reported issues — run 'python -m ai_generator doctor' for details."
fi

# ─────────────────────────────────────────────────────────────────────────────
# Step 5 — AI agent wiring (Node.js + browser MCP)
# ─────────────────────────────────────────────────────────────────────────────
header "5/5  AI agent wiring (Node.js + browser MCP)"

node_ok() {
  command -v node >/dev/null 2>&1 || return 1
  local ver major
  ver=$(node --version 2>/dev/null) || return 1
  major=${ver#v}; major=${major%%.*}
  [ "$major" -ge 18 ] 2>/dev/null
}

install_node() {
  local os; os=$(uname -s)
  case "$os" in
    Darwin)
      if command -v brew >/dev/null 2>&1; then
        say "Installing node via brew"
        brew install node
      else
        warn "Homebrew not found. Install Node.js 18+ from https://nodejs.org and re-run if you want the browser MCP."
        return 1
      fi
      ;;
    Linux)
      if [ -f /etc/os-release ]; then . /etc/os-release; fi
      case "${ID:-}${ID_LIKE:-}" in
        *debian*|*ubuntu*)
          say "Installing nodejs via apt (sudo password may be required)"
          sudo apt-get install -y nodejs npm
          ;;
        *fedora*|*rhel*|*centos*)
          say "Installing nodejs via dnf"
          sudo dnf install -y nodejs
          ;;
        *arch*)
          say "Installing nodejs via pacman"
          sudo pacman -Sy --noconfirm nodejs npm
          ;;
        *suse*)
          say "Installing nodejs via zypper"
          sudo zypper install -y nodejs
          ;;
        *)
          warn "Unsupported Linux distribution. Install Node.js 18+ from https://nodejs.org if you want the browser MCP."
          return 1
          ;;
      esac
      ;;
    *)
      warn "Unsupported OS: $os. Install Node.js 18+ from https://nodejs.org if you want the browser MCP."
      return 1
      ;;
  esac
}

if node_ok; then
  ok "Node.js $(node --version) found"
else
  warn "Node.js 18+ not found — the Playwright browser MCP server runs via npx and needs it."
  printf '%s' "Install Node.js now via the OS package manager? [Y/n] "
  read -r reply
  case "${reply:-Y}" in
    [Nn]*)
      warn "Skipped Node.js install. The browser MCP is optional — install Node.js 18+ from https://nodejs.org later to enable it."
      ;;
    *)
      if install_node && node_ok; then
        ok "Node.js $(node --version) installed"
      else
        warn "Node.js install did not complete. The browser MCP is optional — install Node.js 18+ from https://nodejs.org later to enable it."
      fi
      ;;
  esac
fi

say "MCP wiring status:"
printf '%s\n' "  Claude Code: uses the repo's .mcp.json — answer Yes when it asks to enable"
printf '%s\n' "               the 'playwright' server. If you previously declined, run:"
printf '%s\n' "               claude mcp reset-project-choices"
printf '%s\n' "  Cursor:      uses the repo's .cursor/mcp.json — enable the playwright"
printf '%s\n' "               server once under Settings -> MCP."

# Antigravity uses a user-level MCP config. Merge the playwright server into it,
# covering both the current (config/) and older preview (antigravity/) layouts.
merge_gemini_mcp() {
  target="$1"
  mkdir -p "$(dirname "$target")"
  if [ -f "$target" ]; then
    cp -f "$target" "$target.bak"
    say "Backed up existing config to $target.bak"
  fi
  if "$VENV_DIR/bin/python" - "$target" <<'PYEOF'
import json
import sys

path = sys.argv[1]
server = {
    "command": "npx",
    "args": [
        "-y",
        "@playwright/mcp@latest",
        "--browser",
        "chromium",
        "--test-id-attribute",
        "data-testid",
    ],
}
try:
    with open(path, encoding="utf-8") as fh:
        config = json.load(fh)
except FileNotFoundError:
    config = {}
if not isinstance(config, dict):
    raise SystemExit(f"{path} is not a JSON object")
config.setdefault("mcpServers", {})["playwright"] = server
with open(path, "w", encoding="utf-8") as fh:
    json.dump(config, fh, indent=2)
    fh.write("\n")
PYEOF
  then
    ok "Antigravity: merged the playwright MCP server into $target"
  else
    warn "Antigravity: could not update $target — add the playwright server manually (other servers were left untouched)."
  fi
}

if [ -d "$HOME/.gemini" ] || command -v antigravity >/dev/null 2>&1; then
  merge_gemini_mcp "$HOME/.gemini/config/mcp_config.json"          # Antigravity 2.0 layout
  if [ -d "$HOME/.gemini/antigravity" ]; then
    merge_gemini_mcp "$HOME/.gemini/antigravity/mcp_config.json"   # older preview layout
  fi
else
  say "Antigravity not detected — skipping its MCP config."
  say "If you use Antigravity, launch it once so ~/.gemini exists, then re-run this bootstrap."
fi

printf '\n'
ok "Bootstrap complete."
printf '%s\n' "Next steps (run from the repo root):"
printf '%s\n' "  \"$VENV_DIR/bin/python\" -m ai_generator doctor          # full check (live API)"
printf '%s\n' "  \"$VENV_DIR/bin/python\" -m ai_generator show            # display masked config"
printf '%s\n' "  \"$VENV_DIR/bin/python\" -m ai_generator configure       # change a value later"
