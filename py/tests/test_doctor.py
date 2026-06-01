import responses
import pytest
from ai_generator import doctor


# --- file-presence checks ---

def _setup_jira(home, *, missing=()):
    d = home / ".config" / "jira"
    d.mkdir(parents=True)
    for name in ("email", "api_token"):
        if name in missing:
            continue
        (d / name).write_text("x")


def _setup_qmetry(home, *, missing=()):
    d = home / ".config" / "qmetry"
    d.mkdir(parents=True)
    if "api_key" not in missing:
        (d / "api_key").write_text("k")
    if "base_url" not in missing:
        (d / "base_url").write_text("https://qtm/v2")


def test_python_deps_ok():
    r = doctor.check_python_deps()
    assert r.status == doctor.OK


def test_jira_creds_present(monkeypatch, tmp_path):
    monkeypatch.setenv("HOME", str(tmp_path))
    _setup_jira(tmp_path)
    assert doctor.check_jira_creds().status == doctor.OK


def test_jira_creds_missing(monkeypatch, tmp_path):
    monkeypatch.setenv("HOME", str(tmp_path))
    _setup_jira(tmp_path, missing=("api_token",))
    r = doctor.check_jira_creds()
    assert r.status == doctor.FAIL
    assert "api_token" in r.message


def test_qmetry_creds_present(monkeypatch, tmp_path):
    monkeypatch.setenv("HOME", str(tmp_path))
    _setup_qmetry(tmp_path)
    assert doctor.check_qmetry_creds().status == doctor.OK


def test_qmetry_creds_missing(monkeypatch, tmp_path):
    monkeypatch.setenv("HOME", str(tmp_path))
    _setup_qmetry(tmp_path, missing=("base_url",))
    r = doctor.check_qmetry_creds()
    assert r.status == doctor.FAIL
    assert "base_url" in r.message


# --- live API probes (mocked) ---

@responses.activate
def test_qmetry_live_200(monkeypatch, tmp_path):
    monkeypatch.setenv("HOME", str(tmp_path))
    _setup_qmetry(tmp_path)
    responses.add(responses.GET, "https://qtm/v2/testcases/gK9bfoKkCQEjZ2",
                  json=[{"versionNo": 1}], status=200)
    r = doctor.check_qmetry_live()
    assert r.status == doctor.OK
    assert "200" in r.message


@responses.activate
def test_qmetry_live_403(monkeypatch, tmp_path):
    monkeypatch.setenv("HOME", str(tmp_path))
    _setup_qmetry(tmp_path)
    responses.add(responses.GET, "https://qtm/v2/testcases/gK9bfoKkCQEjZ2",
                  json={"error": "x"}, status=403)
    r = doctor.check_qmetry_live()
    assert r.status == doctor.FAIL
    assert "403" in r.message


def test_qmetry_live_missing_creds(monkeypatch, tmp_path):
    monkeypatch.setenv("HOME", str(tmp_path))
    # no creds set up
    r = doctor.check_qmetry_live()
    assert r.status == doctor.FAIL


@responses.activate
def test_jira_live_200(monkeypatch, tmp_path):
    monkeypatch.setenv("HOME", str(tmp_path))
    _setup_jira(tmp_path)
    responses.add(responses.GET,
                  "https://constructiviq.atlassian.net/rest/api/3/issue/CIQ-11316",
                  json={"key": "CIQ-11316"}, status=200)
    r = doctor.check_jira_live()
    assert r.status == doctor.OK


@responses.activate
def test_jira_live_401(monkeypatch, tmp_path):
    monkeypatch.setenv("HOME", str(tmp_path))
    _setup_jira(tmp_path)
    responses.add(responses.GET,
                  "https://constructiviq.atlassian.net/rest/api/3/issue/CIQ-11316",
                  json={"errorMessages": ["x"]}, status=401)
    r = doctor.check_jira_live()
    assert r.status == doctor.FAIL


# --- subprocess-based checks (monkeypatched) ---

class _CP:
    def __init__(self, out="", err="", code=0):
        self.stdout = out
        self.stderr = err
        self.returncode = code


def test_jdk_ok(monkeypatch):
    monkeypatch.setattr(doctor, "_run",
                        lambda cmd: _CP(err='openjdk version "17.0.18" 2026-01-20'))
    r = doctor.check_jdk()
    assert r.status == doctor.OK
    assert "17.0.18" in r.message


def test_jdk_too_old(monkeypatch):
    monkeypatch.setattr(doctor, "_run",
                        lambda cmd: _CP(err='openjdk version "11.0.20" 2026'))
    assert doctor.check_jdk().status == doctor.FAIL


def test_jdk_not_on_path(monkeypatch):
    def _raise(cmd): raise FileNotFoundError("java")
    monkeypatch.setattr(doctor, "_run", _raise)
    assert doctor.check_jdk().status == doctor.FAIL


def test_maven_ok(monkeypatch):
    monkeypatch.setattr(doctor, "_run",
                        lambda cmd: _CP(out="Apache Maven 3.8.7\nMaven home: /usr/share/maven"))
    r = doctor.check_maven()
    assert r.status == doctor.OK
    assert "3.8.7" in r.message


def test_maven_not_on_path(monkeypatch):
    def _raise(cmd): raise FileNotFoundError("mvn")
    monkeypatch.setattr(doctor, "_run", _raise)
    assert doctor.check_maven().status == doctor.FAIL


# --- repo layout ---

def test_repo_layout_ok(tmp_path):
    (tmp_path / "ui-automation").mkdir()
    (tmp_path / "ui-automation/pom.xml").write_text("")
    (tmp_path / "py/ai_generator").mkdir(parents=True)
    (tmp_path / "py/ai_generator/cli.py").write_text("")
    (tmp_path / "ui-automation/src/test/java/com/ciq/ui/automation/testcases").mkdir(parents=True)
    (tmp_path / "ui-automation/src/main/java/com/ciq/ui/automation/frameworkannotation").mkdir(parents=True)
    (tmp_path / "ui-automation/src/main/java/com/ciq/ui/automation/frameworkannotation/TestGraph.java").write_text("")
    assert doctor.check_repo_layout(tmp_path).status == doctor.OK


def test_repo_layout_missing(tmp_path):
    r = doctor.check_repo_layout(tmp_path)
    assert r.status == doctor.FAIL
    assert "missing" in r.message


# --- playwright browsers ---

def test_playwright_browsers_present(monkeypatch, tmp_path):
    # Use PLAYWRIGHT_BROWSERS_PATH override so the test is OS-agnostic.
    monkeypatch.setenv("PLAYWRIGHT_BROWSERS_PATH", str(tmp_path))
    (tmp_path / "chromium-1208").mkdir(parents=True)
    r = doctor.check_playwright_browsers()
    assert r.status == doctor.OK
    assert "chromium-1208" in r.message


def test_playwright_browsers_missing(monkeypatch, tmp_path):
    monkeypatch.setenv("PLAYWRIGHT_BROWSERS_PATH", str(tmp_path / "absent"))
    assert doctor.check_playwright_browsers().status == doctor.FAIL


def test_playwright_cache_dir_per_platform(monkeypatch, tmp_path):
    monkeypatch.delenv("PLAYWRIGHT_BROWSERS_PATH", raising=False)
    monkeypatch.setenv("HOME", str(tmp_path))

    monkeypatch.setattr(doctor.sys, "platform", "linux")
    assert doctor._playwright_cache_dir() == tmp_path / ".cache" / "ms-playwright"

    monkeypatch.setattr(doctor.sys, "platform", "darwin")
    assert doctor._playwright_cache_dir() == tmp_path / "Library" / "Caches" / "ms-playwright"

    monkeypatch.setattr(doctor.sys, "platform", "win32")
    monkeypatch.setenv("LOCALAPPDATA", str(tmp_path / "AppData" / "Local"))
    assert doctor._playwright_cache_dir() == tmp_path / "AppData" / "Local" / "ms-playwright"


def test_playwright_cache_dir_env_override(monkeypatch, tmp_path):
    monkeypatch.setenv("PLAYWRIGHT_BROWSERS_PATH", str(tmp_path / "custom"))
    assert doctor._playwright_cache_dir() == tmp_path / "custom"


def test_playwright_cache_dir_env_override_zero_falls_back(monkeypatch, tmp_path):
    # Playwright treats "0" as "use the default" — _playwright_cache_dir mirrors that.
    monkeypatch.setenv("PLAYWRIGHT_BROWSERS_PATH", "0")
    monkeypatch.setenv("HOME", str(tmp_path))
    monkeypatch.setattr(doctor.sys, "platform", "linux")
    assert doctor._playwright_cache_dir() == tmp_path / ".cache" / "ms-playwright"


# --- install hint (cross-OS doctor remediation) ---

def test_install_hint_per_platform(monkeypatch):
    monkeypatch.setattr(doctor.sys, "platform", "linux")
    assert "apt install" in doctor._install_hint("jdk")
    assert "apt install" in doctor._install_hint("maven")

    monkeypatch.setattr(doctor.sys, "platform", "darwin")
    assert "brew install" in doctor._install_hint("jdk")
    assert "brew install" in doctor._install_hint("maven")

    monkeypatch.setattr(doctor.sys, "platform", "win32")
    assert "winget" in doctor._install_hint("jdk")
    assert "winget" in doctor._install_hint("maven")


def test_jdk_remediation_uses_platform_hint(monkeypatch):
    monkeypatch.setattr(doctor, "_run", lambda cmd: _CP(err='openjdk version "11.0.20" 2026'))
    monkeypatch.setattr(doctor.sys, "platform", "darwin")
    r = doctor.check_jdk()
    assert r.status == doctor.FAIL
    assert "brew" in r.hint


def test_maven_remediation_uses_platform_hint(monkeypatch):
    def _raise(cmd): raise FileNotFoundError("mvn")
    monkeypatch.setattr(doctor, "_run", _raise)
    monkeypatch.setattr(doctor.sys, "platform", "win32")
    r = doctor.check_maven()
    assert r.status == doctor.FAIL
    assert "winget" in r.hint


# --- browser MCP (always WARN) ---

def test_browser_mcp_warn():
    assert doctor.check_browser_mcp().status == doctor.WARN


# --- runner + renderers + exit code ---

def test_run_all_offline_skips_live_probes(monkeypatch, tmp_path):
    monkeypatch.setenv("HOME", str(tmp_path))
    _setup_jira(tmp_path)
    _setup_qmetry(tmp_path)
    results = doctor.run_all_checks(offline=True, repo_root=tmp_path)
    names = [r.name for r in results]
    assert "QMetry live" not in names
    assert "Jira live" not in names


def test_render_human_includes_summary():
    results = [doctor.CheckResult(doctor.OK, "X", "ok"),
               doctor.CheckResult(doctor.FAIL, "Y", "bad", hint="fix it")]
    out = doctor.render_human(results)
    assert "exit 1" in out
    assert "1 FAIL" in out
    assert "hint: fix it" in out


def test_render_json_round_trips():
    import json
    results = [doctor.CheckResult(doctor.OK, "X", "ok")]
    parsed = json.loads(doctor.render_json(results))
    assert parsed[0]["status"] == "OK"


def test_exit_code():
    assert doctor.exit_code([doctor.CheckResult(doctor.OK, "x", "")]) == 0
    assert doctor.exit_code([doctor.CheckResult(doctor.WARN, "x", "")]) == 0
    assert doctor.exit_code([doctor.CheckResult(doctor.FAIL, "x", "")]) == 1
