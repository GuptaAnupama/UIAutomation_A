"""Pre-flight health check for the ai_generator skill.

Each check is small and independent and returns a CheckResult. The runner
collects them; the CLI renders them. Live network checks (Jira, QMetry) can
be skipped with --offline.
"""
from __future__ import annotations

import json
import os
import re
import subprocess
import sys
from dataclasses import asdict, dataclass
from pathlib import Path
from typing import List, Optional

OK, FAIL, WARN = "OK", "FAIL", "WARN"


@dataclass
class CheckResult:
    status: str
    name: str
    message: str
    hint: Optional[str] = None


def _home() -> Path:
    return Path(os.environ.get("HOME", str(Path.home())))


def _platform_key() -> str:
    if sys.platform == "darwin":
        return "darwin"
    if sys.platform.startswith("win"):
        return "win"
    return "linux"


_INSTALL_HINTS = {
    "jdk": {
        "linux":  "apt install openjdk-17-jdk  (or: dnf install java-17-openjdk-devel)",
        "darwin": "brew install openjdk@17",
        "win":    "winget install Microsoft.OpenJDK.17  (or: choco install openjdk17)",
    },
    "maven": {
        "linux":  "apt install maven",
        "darwin": "brew install maven",
        "win":    "winget install Apache.Maven  (or: choco install maven)",
    },
}


def _install_hint(tool: str) -> str:
    return _INSTALL_HINTS[tool][_platform_key()]


def _playwright_cache_dir() -> Path:
    """Resolve Playwright's browser cache location.

    Honors the standard PLAYWRIGHT_BROWSERS_PATH env var when set to a real
    path (Playwright treats "0" as "use the default" — we do too). Otherwise
    falls back to the per-OS default.
    """
    override = os.environ.get("PLAYWRIGHT_BROWSERS_PATH")
    if override and override != "0":
        return Path(override)
    key = _platform_key()
    if key == "darwin":
        return _home() / "Library" / "Caches" / "ms-playwright"
    if key == "win":
        local = os.environ.get("LOCALAPPDATA") or str(_home() / "AppData" / "Local")
        return Path(local) / "ms-playwright"
    return _home() / ".cache" / "ms-playwright"


def check_python_deps() -> CheckResult:
    missing = []
    for mod in ("requests", "jinja2", "lxml"):
        try:
            __import__(mod)
        except ImportError:
            missing.append(mod)
    if missing:
        return CheckResult(FAIL, "Python deps",
                           f"missing: {', '.join(missing)}",
                           "pip install -r py/requirements.txt")
    return CheckResult(OK, "Python deps", "requests, jinja2, lxml importable")


def check_jira_creds() -> CheckResult:
    d = _home() / ".config" / "jira"
    miss = [n for n in ("email", "api_token") if not (d / n).exists()]
    if miss:
        return CheckResult(FAIL, "Jira creds",
                           "missing: " + ", ".join("~/.config/jira/" + n for n in miss),
                           "see handbook §3 Credentials")
    return CheckResult(OK, "Jira creds", "present at ~/.config/jira/{email,api_token}")


def check_qmetry_creds() -> CheckResult:
    d = _home() / ".config" / "qmetry"
    miss = [n for n in ("api_key", "base_url") if not (d / n).exists()]
    if miss:
        return CheckResult(FAIL, "QMetry creds",
                           "missing: " + ", ".join("~/.config/qmetry/" + n for n in miss),
                           "see handbook §3 Credentials")
    return CheckResult(OK, "QMetry creds", "present at ~/.config/qmetry/{api_key,base_url}")


def check_qmetry_live(probe_id: str = "gK9bfoKkCQEjZ2", timeout: int = 10) -> CheckResult:
    from ai_generator import config
    try:
        import requests
        creds = config.load_qmetry_credentials()
        url = f"{creds.base_url}/testcases/{probe_id}"
        r = requests.get(url, headers={"apiKey": creds.api_key}, timeout=timeout)
        if r.status_code == 200:
            return CheckResult(OK, "QMetry live", f"GET /testcases/{probe_id} → 200")
        return CheckResult(FAIL, "QMetry live",
                           f"GET /testcases/{probe_id} → {r.status_code}",
                           "check ~/.config/qmetry/base_url host = qtmcloud.qmetry.com; "
                           "regenerate Open API key")
    except config.MissingCredentialsError as e:
        return CheckResult(FAIL, "QMetry live", "creds missing", str(e))
    except Exception as e:
        return CheckResult(FAIL, "QMetry live",
                           f"error: {e.__class__.__name__}: {e}",
                           "check network + base_url")


def check_jira_live(probe_key: str = "CIQ-11316", tenant: str = "constructiviq",
                    timeout: int = 10) -> CheckResult:
    from ai_generator import config
    try:
        import requests
        creds = config.load_jira_credentials()
        url = f"https://{tenant}.atlassian.net/rest/api/3/issue/{probe_key}"
        r = requests.get(url, auth=(creds.email, creds.api_token),
                         headers={"Accept": "application/json"}, timeout=timeout)
        if r.status_code == 200:
            return CheckResult(OK, "Jira live", f"GET /rest/api/3/issue/{probe_key} → 200")
        return CheckResult(FAIL, "Jira live",
                           f"GET /rest/api/3/issue/{probe_key} → {r.status_code}",
                           "re-check ~/.config/jira/email and api_token")
    except config.MissingCredentialsError as e:
        return CheckResult(FAIL, "Jira live", "creds missing", str(e))
    except Exception as e:
        return CheckResult(FAIL, "Jira live",
                           f"error: {e.__class__.__name__}: {e}",
                           "check network + tenant")


def _run(cmd):
    return subprocess.run(cmd, capture_output=True, text=True, timeout=10)


def check_jdk() -> CheckResult:
    try:
        r = _run(["java", "-version"])
        out = ((r.stdout or "") + (r.stderr or "")).strip()
        m = re.search(r'version "(\d+)', out)
        if not m:
            first = out.splitlines()[0] if out else "(no output)"
            return CheckResult(FAIL, "JDK", f"unrecognised: {first}",
                               _install_hint("jdk"))
        major = int(m.group(1))
        first = out.splitlines()[0]
        if major < 17:
            return CheckResult(FAIL, "JDK", f"version {major} < 17 ({first})",
                               _install_hint("jdk"))
        return CheckResult(OK, "JDK", first)
    except FileNotFoundError:
        return CheckResult(FAIL, "JDK", "java not on PATH", _install_hint("jdk"))


_ANSI_RE = re.compile(r"\x1b\[[0-9;]*[a-zA-Z]")


def check_maven() -> CheckResult:
    try:
        r = _run(["mvn", "-v"])
        text = r.stdout or r.stderr or ""
        first = _ANSI_RE.sub("", text.splitlines()[0]) if text else ""
        if "Maven" not in first:
            return CheckResult(FAIL, "Maven", f"unexpected: {first!r}", _install_hint("maven"))
        return CheckResult(OK, "Maven", first.strip())
    except FileNotFoundError:
        return CheckResult(FAIL, "Maven", "mvn not on PATH", _install_hint("maven"))


def check_repo_layout(repo_root: Path) -> CheckResult:
    repo_root = Path(repo_root)
    paths = {
        "ui-automation/pom.xml": repo_root / "ui-automation" / "pom.xml",
        "py/ai_generator/cli.py": repo_root / "py/ai_generator/cli.py",
        "testcases dir": repo_root / "ui-automation/src/test/java/com/ciq/ui/automation/testcases",
        "@TestGraph.java": (repo_root /
            "ui-automation/src/main/java/com/ciq/ui/automation/frameworkannotation/TestGraph.java"),
    }
    missing = [k for k, p in paths.items() if not p.exists()]
    if missing:
        return CheckResult(FAIL, "Repo layout",
                           "missing: " + ", ".join(missing),
                           "wrong cwd, or branch missing Plan A/D")
    return CheckResult(OK, "Repo layout", "all expected files present")


def check_playwright_browsers() -> CheckResult:
    cache = _playwright_cache_dir()
    if not cache.exists():
        return CheckResult(FAIL, "Playwright browsers", f"no cache at {cache}",
                           "mvn -pl ui-automation exec:java -Dexec.args=install")
    chromium = sorted(cache.glob("chromium*"))
    firefox = sorted(cache.glob("firefox*"))
    webkit = sorted(cache.glob("webkit*"))
    if not chromium:
        return CheckResult(FAIL, "Playwright browsers", "no chromium-* in cache",
                           "mvn -pl ui-automation exec:java -Dexec.args=install")
    sample = ", ".join(p.name for p in (chromium[:1] + firefox[:1] + webkit[:1]))
    return CheckResult(OK, "Playwright browsers", sample)


def check_browser_mcp() -> CheckResult:
    return CheckResult(WARN, "Browser MCP", "can't auto-check from Python",
                       "verify in your AI tool's MCP settings (handbook §3)")


def run_all_checks(*, offline: bool = False,
                   repo_root: Optional[Path] = None) -> List[CheckResult]:
    repo_root = Path(repo_root) if repo_root else Path(__file__).resolve().parents[2]
    results = [
        check_python_deps(),
        check_jira_creds(),
        check_qmetry_creds(),
    ]
    if not offline:
        results.append(check_qmetry_live())
        results.append(check_jira_live())
    results.extend([
        check_jdk(),
        check_maven(),
        check_repo_layout(repo_root),
        check_playwright_browsers(),
        check_browser_mcp(),
    ])
    return results


_SYMBOL = {OK: "✓", FAIL: "✗", WARN: "⚠"}


def render_human(results: List[CheckResult]) -> str:
    lines = ["Health check — ai_generator"]
    for r in results:
        lines.append(f"  {_SYMBOL[r.status]} {r.name:<22} {r.message}")
        if r.status == FAIL and r.hint:
            lines.append(f"      hint: {r.hint}")
    n_ok = sum(1 for r in results if r.status == OK)
    n_fail = sum(1 for r in results if r.status == FAIL)
    n_warn = sum(1 for r in results if r.status == WARN)
    code = 0 if n_fail == 0 else 1
    lines.append("")
    lines.append(f"{n_fail} FAIL · {n_warn} WARN · {n_ok} OK   →   exit {code}")
    return "\n".join(lines)


def render_json(results: List[CheckResult]) -> str:
    return json.dumps([asdict(r) for r in results], indent=2)


def exit_code(results: List[CheckResult]) -> int:
    return 0 if not any(r.status == FAIL for r in results) else 1
