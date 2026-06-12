"""Interactive setup, masked display, and reset for ai_generator credentials.

Three end-user-facing operations:
  - run_configure(): walks the user through QMetry + Jira credential setup,
    validating each entry against the live API. Idempotent — re-running
    keeps existing values unless the user explicitly replaces them.
  - run_show(): displays the current config with secrets masked.
  - run_reset(): deletes credential files (with per-file confirmation).

All three target the same paths as config.py:
  ~/.config/qmetry/api_key
  ~/.config/qmetry/base_url
  ~/.config/jira/email
  ~/.config/jira/api_token
"""
from __future__ import annotations

import os
import sys
import urllib.error
import urllib.request
import base64
import json
from pathlib import Path
from typing import Optional


# ──────────────────────────────────────────────────────────────────────────
# Paths + helpers
# ──────────────────────────────────────────────────────────────────────────

def _home() -> Path:
    return Path(os.environ.get("HOME", str(Path.home())))


def _config_dir() -> Path:
    return _home() / ".config"


QMETRY_DIR = _config_dir() / "qmetry"
JIRA_DIR = _config_dir() / "jira"

QMETRY_KEY_PATH = QMETRY_DIR / "api_key"
QMETRY_URL_PATH = QMETRY_DIR / "base_url"
JIRA_EMAIL_PATH = JIRA_DIR / "email"
JIRA_TOKEN_PATH = JIRA_DIR / "api_token"

QMETRY_URLS = {
    "us": "https://qtmcloud.qmetry.com/rest/api/latest",
    "au": "https://syd-qtmcloud.qmetry.com/rest/api/latest",
}


def _read(path: Path) -> Optional[str]:
    if not path.exists():
        return None
    return path.read_text(encoding="utf-8").strip()


def _write_secure(path: Path, value: str) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(value, encoding="utf-8")
    try:
        path.chmod(0o600)
    except OSError:
        pass  # Windows doesn't always honor chmod — best effort


def _mask(secret: Optional[str]) -> str:
    if not secret:
        return "(not set)"
    if len(secret) <= 12:
        return "***"
    return f"{secret[:8]}...{secret[-3:]} (length={len(secret)})"


def _prompt(prompt: str, *, default: Optional[str] = None, secret: bool = False) -> str:
    """Read a line from stdin. Returns the default if user just hits Enter."""
    suffix = f" [{default}]" if default else ""
    full = f"{prompt}{suffix}: "
    if secret:
        try:
            import getpass
            v = getpass.getpass(full)
        except (ImportError, OSError):
            v = input(full)
    else:
        v = input(full)
    v = v.strip()
    return v if v else (default or "")


def _yesno(prompt: str, *, default_yes: bool = True) -> bool:
    suffix = " [Y/n]" if default_yes else " [y/N]"
    while True:
        v = input(f"{prompt}{suffix}: ").strip().lower()
        if not v:
            return default_yes
        if v in ("y", "yes"):
            return True
        if v in ("n", "no"):
            return False


# ──────────────────────────────────────────────────────────────────────────
# Live validators
# ──────────────────────────────────────────────────────────────────────────

def _validate_qmetry(api_key: str, base_url: str) -> tuple[bool, str]:
    """Verify the QMetry API key against /testcases/search with an empty body.
    A 200 OR a 4xx other than 401/403 means auth is fine."""
    if not api_key or not base_url:
        return False, "missing key or base_url"
    try:
        req = urllib.request.Request(
            url=f"{base_url}/testcases/search",
            method="POST",
            data=json.dumps({"filter": {"projectIds": [10000]}, "pagination": {"page": 1, "rows": 1}}).encode("utf-8"),
            headers={
                "apiKey": api_key,
                "Content-Type": "application/json",
                "Accept": "application/json",
            },
        )
        with urllib.request.urlopen(req, timeout=10) as resp:
            return resp.status == 200, f"HTTP {resp.status}"
    except urllib.error.HTTPError as e:
        if e.code in (401, 403):
            return False, f"auth rejected (HTTP {e.code})"
        return True, f"reachable (HTTP {e.code})"
    except (urllib.error.URLError, TimeoutError, OSError) as e:
        return False, f"network error: {e}"


def _validate_jira(email: str, api_token: str) -> tuple[bool, str]:
    """Verify Jira creds by fetching CIQ-1's summary. 200 = good, 401/403 = bad."""
    if not email or not api_token:
        return False, "missing email or token"
    creds = base64.b64encode(f"{email}:{api_token}".encode("utf-8")).decode("ascii")
    try:
        req = urllib.request.Request(
            url="https://constructiviq.atlassian.net/rest/api/3/myself",
            headers={"Authorization": f"Basic {creds}", "Accept": "application/json"},
        )
        with urllib.request.urlopen(req, timeout=10) as resp:
            return resp.status == 200, f"authenticated as {email}"
    except urllib.error.HTTPError as e:
        if e.code in (401, 403):
            return False, f"auth rejected (HTTP {e.code}) — token expired or wrong"
        return True, f"reachable (HTTP {e.code})"
    except (urllib.error.URLError, TimeoutError, OSError) as e:
        return False, f"network error: {e}"


# ──────────────────────────────────────────────────────────────────────────
# configure
# ──────────────────────────────────────────────────────────────────────────

def run_configure() -> int:
    """Interactive setup wizard. Returns 0 on success, 1 if user aborts."""
    print()
    print("QMetry Automation Setup")
    print("─" * 40)
    print("This walks you through credentials and defaults.")
    print("Existing values are kept unless you replace them explicitly.")
    print()

    # ── 1/4: Python venv detection (informational only) ──────────────────
    venv = Path(__file__).resolve().parents[1] / ".venv"
    if venv.is_dir():
        print(f"[1/4] Python virtualenv     ✓  found at {venv}")
    else:
        print(f"[1/4] Python virtualenv     !  not at {venv}")
        print(f"      First-time setup:")
        print(f"        cd {venv.parent}")
        print(f"        python3 -m venv .venv && source .venv/bin/activate && pip install -r requirements.txt")
    print()

    # ── 2/4: QMetry API key ──────────────────────────────────────────────
    print("[2/4] QMetry API key")
    print("      Get a new key from: Jira → QMetry → Configuration → Open API")
    existing_key = _read(QMETRY_KEY_PATH)
    if existing_key:
        print(f"      Currently set: {_mask(existing_key)}")
        if _yesno("      Keep this value?", default_yes=True):
            qmetry_key = existing_key
        else:
            qmetry_key = _prompt("      Paste new API key", secret=True)
    else:
        qmetry_key = _prompt("      Paste API key", secret=True)
    if not qmetry_key:
        print("      ! No key entered — skipping QMetry config.")
        qmetry_key = ""
    print()

    # ── 3/4: QMetry base URL ─────────────────────────────────────────────
    print("[3/4] QMetry base URL")
    existing_url = _read(QMETRY_URL_PATH)
    if existing_url:
        print(f"      Currently: {existing_url}")
        if _yesno("      Keep this value?", default_yes=True):
            qmetry_url = existing_url
        else:
            existing_url = None
    if not existing_url:
        region = _prompt("      Region [US/AU]", default="US").lower()
        qmetry_url = QMETRY_URLS.get(region, QMETRY_URLS["us"])
        print(f"      → {qmetry_url}")
    else:
        qmetry_url = existing_url
    print()

    # ── 4/4: Jira credentials ────────────────────────────────────────────
    print("[4/4] Jira credentials (for --jira enrichment + linked-case discovery)")
    existing_email = _read(JIRA_EMAIL_PATH)
    jira_email = _prompt("      Email", default=existing_email or "")
    existing_token = _read(JIRA_TOKEN_PATH)
    if existing_token:
        print(f"      Token currently: {_mask(existing_token)}")
        if _yesno("      Keep this token?", default_yes=True):
            jira_token = existing_token
        else:
            print("      Get a new token from: https://id.atlassian.com/manage-profile/security/api-tokens")
            jira_token = _prompt("      Paste new token", secret=True)
    else:
        print("      Get a token from: https://id.atlassian.com/manage-profile/security/api-tokens")
        jira_token = _prompt("      Paste token", secret=True)
    print()

    # ── Persist (only files that have values) ─────────────────────────────
    print("Saving...")
    if qmetry_key:
        _write_secure(QMETRY_KEY_PATH, qmetry_key)
        print(f"  ✓ wrote {QMETRY_KEY_PATH}")
    if qmetry_url:
        _write_secure(QMETRY_URL_PATH, qmetry_url)
        print(f"  ✓ wrote {QMETRY_URL_PATH}")
    if jira_email:
        _write_secure(JIRA_EMAIL_PATH, jira_email)
        print(f"  ✓ wrote {JIRA_EMAIL_PATH}")
    if jira_token:
        _write_secure(JIRA_TOKEN_PATH, jira_token)
        print(f"  ✓ wrote {JIRA_TOKEN_PATH}")
    print()

    # ── Validation ──────────────────────────────────────────────────────
    print("Validating against live APIs (10s timeout each)...")
    if qmetry_key and qmetry_url:
        ok, msg = _validate_qmetry(qmetry_key, qmetry_url)
        print(f"  QMetry:  {'✓' if ok else '✗'}  {msg}")
    if jira_email and jira_token:
        ok, msg = _validate_jira(jira_email, jira_token)
        print(f"  Jira:    {'✓' if ok else '✗'}  {msg}")
    print()
    print("✓ Setup complete. Try:")
    print('    python -m ai_generator parse "https://constructiviq.atlassian.net/browse/CIQ-XXX"')
    return 0


# ──────────────────────────────────────────────────────────────────────────
# show
# ──────────────────────────────────────────────────────────────────────────

def run_show() -> int:
    """Display current config with secrets masked. Returns 0."""
    print()
    print("Current ai_generator configuration")
    print("─" * 40)
    print()
    print("QMetry:")
    print(f"  api_key  : {_mask(_read(QMETRY_KEY_PATH))}")
    print(f"  base_url : {_read(QMETRY_URL_PATH) or '(not set)'}")
    print(f"  files    : {QMETRY_KEY_PATH}")
    print(f"             {QMETRY_URL_PATH}")
    print()
    print("Jira:")
    print(f"  email    : {_read(JIRA_EMAIL_PATH) or '(not set)'}")
    print(f"  token    : {_mask(_read(JIRA_TOKEN_PATH))}")
    print(f"  files    : {JIRA_EMAIL_PATH}")
    print(f"             {JIRA_TOKEN_PATH}")
    print()
    print("To validate credentials work:  python -m ai_generator doctor")
    print("To reconfigure:                python -m ai_generator configure")
    return 0


# ──────────────────────────────────────────────────────────────────────────
# reset
# ──────────────────────────────────────────────────────────────────────────

def run_reset() -> int:
    """Delete credential files after per-file confirmation. Returns 0."""
    print()
    print("Reset ai_generator credentials")
    print("─" * 40)
    print("This will DELETE the credential files below.")
    print()

    targets = [
        (QMETRY_KEY_PATH, "QMetry API key"),
        (QMETRY_URL_PATH, "QMetry base URL"),
        (JIRA_EMAIL_PATH, "Jira email"),
        (JIRA_TOKEN_PATH, "Jira API token"),
    ]

    deleted = 0
    skipped_missing = 0
    for path, label in targets:
        if not path.exists():
            print(f"  ·  {label:18}  not present, skipping")
            skipped_missing += 1
            continue
        if _yesno(f"  Delete {label} ({path})?", default_yes=False):
            try:
                path.unlink()
                print(f"  ✓  deleted")
                deleted += 1
            except OSError as e:
                print(f"  ✗  failed: {e}")
        else:
            print(f"  ·  kept")
    print()
    print(f"Deleted {deleted} file(s). To set new values run:")
    print(f"  python -m ai_generator configure")
    return 0


# ──────────────────────────────────────────────────────────────────────────
# help
# ──────────────────────────────────────────────────────────────────────────

def run_help() -> int:
    """Print the end-user sub-command reference."""
    print()
    print("ai_generator — end-user sub-commands")
    print("─" * 40)
    print()
    print("  configure    Interactive setup wizard — credentials + defaults.")
    print("               Idempotent; safe to re-run.")
    print()
    print("  doctor       Health check — verifies credentials + tools are")
    print("               present and working. Pass --offline to skip API probes.")
    print()
    print("  show         Display current config with secrets masked.")
    print()
    print("  reset        Delete credential files (per-file confirmation).")
    print()
    print("  help         This message.")
    print()
    print("Automation (default — no sub-command):")
    print()
    print("  parse <text>           Extract --jira/--qmetry/--folder from a URL or msg")
    print("  generate ...           Build the per-case prompt pack")
    print("  generate-folder ...    Batch-generate one pack per case in a folder")
    print()
    print("Examples:")
    print('  python -m ai_generator configure')
    print('  python -m ai_generator doctor')
    print('  python -m ai_generator parse "CIQ-11523"')
    print('  python -m ai_generator generate --jira CIQ-11523 --env QA --login')
    return 0
