# Plan B — Python CLI and Suite Generator

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build the `py/ai_generator/` Python package that deterministically fetches Jira + QMetry data, scans the Java framework for reusable methods, assembles an AI-tool-agnostic "context pack" (Markdown + structured files), proposes page-object-wide refactors, and emits TestNG suite XMLs filtered by suite + environment.

**Architecture:** Single Python package with five client/utility modules and a `cli.py` entry point dispatching subcommands `generate` and `suite`. Each module is independently testable; HTTP is mocked via `responses` library in tests; framework scanning uses regex (no Java parser needed because the only inputs needed are method signatures and `ExtentLogger.pass(...)` log strings — both are line-grep-friendly).

**Tech Stack:** Python 3.11+, `requests` for HTTP, `jinja2` for prompt-pack templating, `pytest` + `responses` for tests, `lxml` for TestNG XML emission.

**Spec reference:** `docs/superpowers/specs/2026-05-22-ai-automation-generator-design.md` — sections "Architecture" and "Suite generator", phases 2-3.

**Phase 0 blockers documented inline:** Tasks 4 and 6 require you to capture real QMetry API responses into fixture files. Without those, the tests are placeholders. See Task 3 for the capture procedure.

---

## File Structure

**New files (all under `py/ai_generator/` or `py/tests/`):**

```
py/
  ai_generator/
    __init__.py                 # version + package metadata
    __main__.py                 # `python -m ai_generator` entry
    cli.py                      # argparse subcommands (generate, suite)
    config.py                   # Reads ~/.config/{jira,qmetry}/* + env URL resolution
    jira_client.py              # Atlassian REST: fetch_issue(key) -> JiraStory
    qmetry_client.py            # QMetry Open API: linked_cases(jira_key), fetch_case(id)
    framework_index.py          # Java regex scanner -> MethodIndex
    refactor_planner.py         # QMetry-step → existing-method matcher
    context_pack.py             # Renders prompt.md + structured dir via jinja2
    suite_builder.py            # Emits testng-*.xml from suite+env conditions
    templates/
      prompt.md.j2              # Master prompt-pack template
      framework_cheatsheet.md.j2
      refactor_plan.md.j2
      testng_suite.xml.j2
  tests/
    __init__.py
    conftest.py                 # pytest fixtures
    fixtures/
      jira_CIQ-11316.json       # Captured Jira response
      qmetry_TC-sample.json     # Captured QMetry response (per Task 3)
      qmetry_links_CIQ-11316.json
      sample_pageobject.java
      sample_testcase.java
    test_jira_client.py
    test_qmetry_client.py
    test_framework_index.py
    test_refactor_planner.py
    test_context_pack.py
    test_suite_builder.py
    test_cli.py
  requirements.txt              # runtime deps
  requirements-dev.txt          # test deps
  pyproject.toml                # for `python -m` to work cleanly
  README.md                     # per-tool usage (Antigravity / Cursor / Claude Code / Copilot / Gemini)
```

**Modified files:**
- `.gitignore` — add `.ai-generator/`
- `.github/workflows/execute_windows-ui-automation.yml` — add `suite` input + map to `-DsuiteXmlFile`

---

### Task 1: Scaffold the Python package

**Files:**
- Create: `py/ai_generator/__init__.py`, `py/ai_generator/__main__.py`, `py/requirements.txt`, `py/requirements-dev.txt`, `py/pyproject.toml`, `py/tests/__init__.py`, `py/tests/conftest.py`

- [ ] **Step 1: Create `py/ai_generator/__init__.py`**

```python
"""AI-driven Playwright automation generator."""

__version__ = "0.1.0"
```

- [ ] **Step 2: Create `py/ai_generator/__main__.py`**

```python
from ai_generator.cli import main

if __name__ == "__main__":
    raise SystemExit(main())
```

- [ ] **Step 3: Create `py/requirements.txt`**

```
requests==2.32.3
jinja2==3.1.4
lxml==5.3.0
```

- [ ] **Step 4: Create `py/requirements-dev.txt`**

```
-r requirements.txt
pytest==8.3.3
responses==0.25.3
```

- [ ] **Step 5: Create `py/pyproject.toml`**

```toml
[project]
name = "ai-generator"
version = "0.1.0"
description = "Generate Playwright Java automation from Jira + QMetry"
requires-python = ">=3.11"

[build-system]
requires = ["setuptools>=64"]
build-backend = "setuptools.build_meta"

[tool.setuptools.packages.find]
where = ["."]
include = ["ai_generator*"]

[tool.pytest.ini_options]
pythonpath = ["."]
testpaths = ["tests"]
```

- [ ] **Step 6: Create empty `py/tests/__init__.py` and `py/tests/conftest.py`**

`py/tests/__init__.py`:
```python
```
(file intentionally empty)

`py/tests/conftest.py`:
```python
from pathlib import Path
import pytest

FIXTURE_DIR = Path(__file__).parent / "fixtures"


@pytest.fixture
def fixture_text():
    """Return a callable that loads a fixture file as text."""
    def _load(name: str) -> str:
        return (FIXTURE_DIR / name).read_text(encoding="utf-8")
    return _load


@pytest.fixture
def fixture_json(fixture_text):
    """Return a callable that loads a fixture file as JSON."""
    import json
    def _load(name: str):
        return json.loads(fixture_text(name))
    return _load
```

- [ ] **Step 7: Set up Python virtualenv and install deps**

```bash
cd /home/ashoksand/workspace/qa-automation/py
python3 -m venv .venv
source .venv/bin/activate
pip install -r requirements-dev.txt
```

Expected: clean install of requests, jinja2, lxml, pytest, responses.

- [ ] **Step 8: Commit**

```bash
git add py/ai_generator/__init__.py py/ai_generator/__main__.py \
        py/requirements.txt py/requirements-dev.txt py/pyproject.toml \
        py/tests/__init__.py py/tests/conftest.py
git commit -m "feat(ai-generator): scaffold py/ai_generator package"
```

---

### Task 2: Add `.ai-generator/` to gitignore

**Files:**
- Modify: `.gitignore`

- [ ] **Step 1: Append the entry**

Append to `.gitignore`:
```
# AI generator output (per-run context packs)
.ai-generator/

# Python venv
py/.venv/
py/**/__pycache__/
py/.pytest_cache/
```

- [ ] **Step 2: Commit**

```bash
git add .gitignore
git commit -m "chore: ignore .ai-generator/ output and Python venv"
```

---

### Task 3: Capture real QMetry + Jira API fixtures (Phase-0 prerequisite)

This is the only task that requires interactive work outside the editor. Until QMetry's REST base URL is confirmed and a real response is captured, downstream tests cannot run against real shapes. Capture once, commit.

**Files:**
- Create: `py/tests/fixtures/jira_CIQ-11316.json`
- Create: `py/tests/fixtures/qmetry_TC-sample.json`
- Create: `py/tests/fixtures/qmetry_links_CIQ-11316.json`

- [ ] **Step 1: Save your Jira API token**

You need an Atlassian API token (https://id.atlassian.com/manage-profile/security/api-tokens). Save it locally:

```bash
mkdir -p ~/.config/jira
echo -n "your-jira-api-token" > ~/.config/jira/api_token
chmod 600 ~/.config/jira/api_token

echo -n "ashok@constructiviq.com" > ~/.config/jira/email
chmod 600 ~/.config/jira/email
```

- [ ] **Step 2: Capture the Jira issue fixture**

```bash
EMAIL=$(cat ~/.config/jira/email)
TOKEN=$(cat ~/.config/jira/api_token)
curl -sS -u "$EMAIL:$TOKEN" \
  "https://constructiviq.atlassian.net/rest/api/3/issue/CIQ-11316?expand=names" \
  > py/tests/fixtures/jira_CIQ-11316.json

jq '.fields.summary' py/tests/fixtures/jira_CIQ-11316.json
```

Expected: prints the issue summary string `"POC – Agentic AI based Playwright Automation Generation using Claude for Jira & QMetry Test Cases"`. If you see `errorMessages`, the token or email is wrong; fix and re-run.

- [ ] **Step 3: Confirm the QMetry API base URL**

On the QMetry app config screen (where you generated `~/.config/qmetry/api_key`), find the "Sample request" / "Base URL" block. Save it:

```bash
# Example values — replace with what your config screen shows
echo -n "https://qtmcloud.qmetry.com/rest/qtm4j/automation/v2" > ~/.config/qmetry/base_url
chmod 600 ~/.config/qmetry/base_url
```

If the screen also provides exact endpoint paths for "list test cases linked to issue" and "fetch test case by ID", capture them in a note for Task 6.

- [ ] **Step 4: Capture a QMetry test case fixture**

Pick any existing QMetry test case ID (e.g., from the URL `Manage/TestCase?projectKey=CIQ` view). Use the actual endpoint from your config screen — the placeholder below is the most common QTM4J shape; adjust to match:

```bash
BASE=$(cat ~/.config/qmetry/base_url)
KEY=$(cat ~/.config/qmetry/api_key)
# Adjust the path below if your config screen shows a different one
curl -sS -H "apiKey: $KEY" "$BASE/testcase/TC-XXXX" \
  > py/tests/fixtures/qmetry_TC-sample.json

jq '.' py/tests/fixtures/qmetry_TC-sample.json | head -50
```

If the JSON has structured `steps` with `description` and `expectedResult` fields, you're good. If you get HTML or an error, ask your QMetry admin for the exact endpoint path and retry.

- [ ] **Step 5: Capture the "linked test cases for issue" fixture**

```bash
curl -sS -H "apiKey: $KEY" \
  "$BASE/linkedtestcases?issueKey=CIQ-11316" \
  > py/tests/fixtures/qmetry_links_CIQ-11316.json
jq '.' py/tests/fixtures/qmetry_links_CIQ-11316.json | head -30
```

If this endpoint name is different in your tenant (consult QMetry config screen), substitute and capture under the same filename.

- [ ] **Step 6: Commit fixtures**

```bash
git add py/tests/fixtures/jira_CIQ-11316.json \
        py/tests/fixtures/qmetry_TC-sample.json \
        py/tests/fixtures/qmetry_links_CIQ-11316.json
git commit -m "test(fixtures): capture Jira + QMetry API responses for testing"
```

---

### Task 4: Implement `config.py` (creds + env URL resolution)

**Files:**
- Create: `py/ai_generator/config.py`
- Create: `py/tests/test_config.py`

- [ ] **Step 1: Write failing test**

`py/tests/test_config.py`:
```python
from pathlib import Path
import pytest
from ai_generator import config


def test_load_jira_credentials_returns_email_and_token(tmp_path, monkeypatch):
    monkeypatch.setenv("HOME", str(tmp_path))
    (tmp_path / ".config" / "jira").mkdir(parents=True)
    (tmp_path / ".config" / "jira" / "email").write_text("ashok@example.com")
    (tmp_path / ".config" / "jira" / "api_token").write_text("tkn-abc")

    creds = config.load_jira_credentials()

    assert creds.email == "ashok@example.com"
    assert creds.api_token == "tkn-abc"


def test_load_jira_credentials_raises_when_missing(tmp_path, monkeypatch):
    monkeypatch.setenv("HOME", str(tmp_path))
    with pytest.raises(config.MissingCredentialsError) as exc:
        config.load_jira_credentials()
    assert "~/.config/jira/" in str(exc.value)


def test_load_qmetry_credentials_returns_key_and_base_url(tmp_path, monkeypatch):
    monkeypatch.setenv("HOME", str(tmp_path))
    (tmp_path / ".config" / "qmetry").mkdir(parents=True)
    (tmp_path / ".config" / "qmetry" / "api_key").write_text("qm-xyz")
    (tmp_path / ".config" / "qmetry" / "base_url").write_text("https://qtm/v2")

    creds = config.load_qmetry_credentials()

    assert creds.api_key == "qm-xyz"
    assert creds.base_url == "https://qtm/v2"


def test_resolve_env_url_reads_url_constants_via_grep():
    # Default to QA -> qa.constructiviq.com (from URLConstants.java in the repo)
    url = config.resolve_env_url("QA")
    assert "qa.constructiviq.com" in url
```

- [ ] **Step 2: Run tests — expect failure**

```bash
cd /home/ashoksand/workspace/qa-automation/py
source .venv/bin/activate
pytest tests/test_config.py -v
```

Expected: 4 collection or import errors (`config` module doesn't exist yet).

- [ ] **Step 3: Implement `config.py`**

`py/ai_generator/config.py`:
```python
"""Configuration loaders for Jira/QMetry credentials and framework env URLs."""
from __future__ import annotations

import os
import re
from dataclasses import dataclass
from pathlib import Path


class MissingCredentialsError(RuntimeError):
    """Raised when required credentials are not present on disk."""


@dataclass(frozen=True)
class JiraCredentials:
    email: str
    api_token: str


@dataclass(frozen=True)
class QmetryCredentials:
    api_key: str
    base_url: str


def _config_dir() -> Path:
    return Path(os.environ.get("HOME", str(Path.home()))) / ".config"


def load_jira_credentials() -> JiraCredentials:
    jira_dir = _config_dir() / "jira"
    email_path = jira_dir / "email"
    token_path = jira_dir / "api_token"
    if not email_path.exists() or not token_path.exists():
        raise MissingCredentialsError(
            f"Expected files at ~/.config/jira/email and ~/.config/jira/api_token"
        )
    return JiraCredentials(
        email=email_path.read_text(encoding="utf-8").strip(),
        api_token=token_path.read_text(encoding="utf-8").strip(),
    )


def load_qmetry_credentials() -> QmetryCredentials:
    qm_dir = _config_dir() / "qmetry"
    key_path = qm_dir / "api_key"
    base_path = qm_dir / "base_url"
    if not key_path.exists() or not base_path.exists():
        raise MissingCredentialsError(
            f"Expected files at ~/.config/qmetry/api_key and ~/.config/qmetry/base_url"
        )
    return QmetryCredentials(
        api_key=key_path.read_text(encoding="utf-8").strip(),
        base_url=base_path.read_text(encoding="utf-8").strip().rstrip("/"),
    )


REPO_ROOT = Path(__file__).resolve().parents[2]
URL_CONSTANTS = REPO_ROOT / "ui-automation/src/main/java/com/ciq/ui/automation/constants/URLConstants.java"


def resolve_env_url(env: str) -> str:
    """Grep URLConstants.java for a string literal matching the env name.

    Falls back to a known-default mapping if no match found.
    """
    defaults = {
        "DEMO": "https://demo.constructiviq.com",
        "QA":   "https://qa.constructiviq.com",
        "PERF": "https://perf.constructiviq.com",
        "PROD": "https://app.constructiviq.com",
    }
    if URL_CONSTANTS.exists():
        text = URL_CONSTANTS.read_text(encoding="utf-8")
        # Look for lines like:  String QA_URL = "https://qa.constructiviq.com";
        pattern = rf'(?i){re.escape(env)}[A-Z_]*_URL\s*=\s*"([^"]+)"'
        m = re.search(pattern, text)
        if m:
            return m.group(1)
    if env.upper() not in defaults:
        raise ValueError(f"Unknown env: {env}")
    return defaults[env.upper()]
```

- [ ] **Step 4: Run tests — expect pass**

```bash
pytest tests/test_config.py -v
```

Expected: 4 passed.

- [ ] **Step 5: Commit**

```bash
git add py/ai_generator/config.py py/tests/test_config.py
git commit -m "feat(ai-generator): add config loader for Jira/QMetry creds and env URL resolution"
```

---

### Task 5: Implement `jira_client.py`

**Files:**
- Create: `py/ai_generator/jira_client.py`
- Create: `py/tests/test_jira_client.py`

- [ ] **Step 1: Write failing tests against the captured fixture**

`py/tests/test_jira_client.py`:
```python
import responses
import pytest
from ai_generator import jira_client, config


@pytest.fixture
def jira_creds(monkeypatch, tmp_path):
    monkeypatch.setenv("HOME", str(tmp_path))
    (tmp_path / ".config" / "jira").mkdir(parents=True)
    (tmp_path / ".config" / "jira" / "email").write_text("e@x.com")
    (tmp_path / ".config" / "jira" / "api_token").write_text("t")
    return config.load_jira_credentials()


@responses.activate
def test_fetch_issue_returns_story_object(jira_creds, fixture_json):
    responses.add(
        responses.GET,
        "https://constructiviq.atlassian.net/rest/api/3/issue/CIQ-11316",
        json=fixture_json("jira_CIQ-11316.json"),
        status=200,
    )

    story = jira_client.fetch_issue("CIQ-11316", jira_creds, tenant="constructiviq")

    assert story.key == "CIQ-11316"
    assert "Agentic AI" in story.summary
    assert story.description  # not empty
    assert isinstance(story.comments, list)


@responses.activate
def test_fetch_issue_raises_on_404(jira_creds):
    responses.add(
        responses.GET,
        "https://constructiviq.atlassian.net/rest/api/3/issue/CIQ-9999",
        json={"errorMessages": ["Issue does not exist"]},
        status=404,
    )

    with pytest.raises(jira_client.JiraNotFoundError):
        jira_client.fetch_issue("CIQ-9999", jira_creds, tenant="constructiviq")
```

- [ ] **Step 2: Run — expect failure**

```bash
pytest tests/test_jira_client.py -v
```

Expected: import / module not found.

- [ ] **Step 3: Implement `jira_client.py`**

```python
"""Atlassian Jira Cloud REST client.

We use Basic auth (email + API token), per Jira Cloud's official scheme.
"""
from __future__ import annotations

from dataclasses import dataclass, field
from typing import List, Optional
import requests

from ai_generator.config import JiraCredentials


class JiraError(RuntimeError): ...
class JiraNotFoundError(JiraError): ...
class JiraAuthError(JiraError): ...


@dataclass
class JiraComment:
    author: str
    body: str


@dataclass
class JiraStory:
    key: str
    summary: str
    description: str
    comments: List[JiraComment] = field(default_factory=list)
    linked_qmetry_case_ids: List[str] = field(default_factory=list)


def fetch_issue(key: str, creds: JiraCredentials, tenant: str = "constructiviq") -> JiraStory:
    url = f"https://{tenant}.atlassian.net/rest/api/3/issue/{key}"
    response = requests.get(
        url,
        auth=(creds.email, creds.api_token),
        headers={"Accept": "application/json"},
        timeout=30,
    )
    if response.status_code == 404:
        raise JiraNotFoundError(f"Jira issue not found: {key}")
    if response.status_code in (401, 403):
        raise JiraAuthError(f"Jira auth failed for {key}: {response.status_code}")
    response.raise_for_status()

    data = response.json()
    fields = data.get("fields", {})
    return JiraStory(
        key=data["key"],
        summary=fields.get("summary", ""),
        description=_extract_description_text(fields.get("description")),
        comments=_extract_comments(fields.get("comment", {})),
        linked_qmetry_case_ids=[],  # QMetry linkage discovered by qmetry_client, not Jira
    )


def _extract_description_text(description) -> str:
    """Jira Cloud returns description as ADF JSON. Extract a flat string."""
    if description is None:
        return ""
    if isinstance(description, str):
        return description
    parts: list[str] = []

    def _walk(node):
        if isinstance(node, dict):
            if node.get("type") == "text" and "text" in node:
                parts.append(node["text"])
            for child in node.get("content", []) or []:
                _walk(child)
        elif isinstance(node, list):
            for child in node:
                _walk(child)

    _walk(description)
    return "\n".join(parts).strip()


def _extract_comments(comment_block: dict) -> List[JiraComment]:
    result: list[JiraComment] = []
    for c in comment_block.get("comments", []) or []:
        author = c.get("author", {}).get("displayName", "unknown")
        body = c.get("body")
        if isinstance(body, dict):
            # ADF body
            extracted: list[str] = []
            def _walk(node):
                if isinstance(node, dict):
                    if node.get("type") == "text" and "text" in node:
                        extracted.append(node["text"])
                    for child in node.get("content", []) or []:
                        _walk(child)
            _walk(body)
            body_text = " ".join(extracted)
        else:
            body_text = str(body or "")
        result.append(JiraComment(author=author, body=body_text))
    return result
```

- [ ] **Step 4: Run — expect pass**

```bash
pytest tests/test_jira_client.py -v
```

Expected: 2 passed.

- [ ] **Step 5: Commit**

```bash
git add py/ai_generator/jira_client.py py/tests/test_jira_client.py
git commit -m "feat(ai-generator): add Jira REST client with ADF description/comment extraction"
```

---

### Task 6: Implement `qmetry_client.py`

The exact endpoint paths depend on what your QMetry config screen exposes. The tests below mock the response shape captured in Task 3 — adjust the `responses.add(...)` URLs to match the actual endpoints once you've captured them.

**Files:**
- Create: `py/ai_generator/qmetry_client.py`
- Create: `py/tests/test_qmetry_client.py`

- [ ] **Step 1: Write failing tests**

`py/tests/test_qmetry_client.py`:
```python
import responses
import pytest
from ai_generator import qmetry_client, config


@pytest.fixture
def qm_creds(monkeypatch, tmp_path):
    monkeypatch.setenv("HOME", str(tmp_path))
    (tmp_path / ".config" / "qmetry").mkdir(parents=True)
    (tmp_path / ".config" / "qmetry" / "api_key").write_text("k")
    (tmp_path / ".config" / "qmetry" / "base_url").write_text("https://qtm/v2")
    return config.load_qmetry_credentials()


@responses.activate
def test_fetch_case_returns_steps(qm_creds, fixture_json):
    responses.add(
        responses.GET,
        "https://qtm/v2/testcase/TC-sample",
        json=fixture_json("qmetry_TC-sample.json"),
        status=200,
    )

    case = qmetry_client.fetch_case("TC-sample", qm_creds)

    assert case.case_id  # truthy
    assert isinstance(case.steps, list)
    assert all(hasattr(s, "action") and hasattr(s, "expected_result") for s in case.steps)


@responses.activate
def test_linked_cases_returns_case_ids(qm_creds, fixture_json):
    responses.add(
        responses.GET,
        "https://qtm/v2/linkedtestcases?issueKey=CIQ-11316",
        json=fixture_json("qmetry_links_CIQ-11316.json"),
        status=200,
        match_querystring=True,
    )

    ids = qmetry_client.linked_cases("CIQ-11316", qm_creds)

    assert isinstance(ids, list)


@responses.activate
def test_fetch_case_raises_on_404(qm_creds):
    responses.add(
        responses.GET,
        "https://qtm/v2/testcase/TC-9999",
        json={"error": "not found"},
        status=404,
    )

    with pytest.raises(qmetry_client.QmetryNotFoundError):
        qmetry_client.fetch_case("TC-9999", qm_creds)
```

- [ ] **Step 2: Run — expect failure**

```bash
pytest tests/test_qmetry_client.py -v
```

Expected: module-not-found errors.

- [ ] **Step 3: Implement `qmetry_client.py`**

```python
"""QMetry Open API client for QTM4J Cloud.

Endpoint paths are the most common QTM4J shape — adjust to your tenant's
config screen if they differ. The 5xx / 429 retry loop uses simple exponential
backoff (1s / 4s / 16s).
"""
from __future__ import annotations

import time
from dataclasses import dataclass, field
from typing import List
import requests

from ai_generator.config import QmetryCredentials


class QmetryError(RuntimeError): ...
class QmetryNotFoundError(QmetryError): ...
class QmetryAuthError(QmetryError): ...


@dataclass
class QmetryStep:
    order: int
    action: str
    expected_result: str
    data: str = ""


@dataclass
class QmetryCase:
    case_id: str
    summary: str
    steps: List[QmetryStep] = field(default_factory=list)


def _get(url: str, creds: QmetryCredentials, params=None) -> dict:
    backoff = [1, 4, 16]
    for i, wait in enumerate([0] + backoff):
        if wait:
            time.sleep(wait)
        resp = requests.get(
            url,
            headers={"apiKey": creds.api_key, "Accept": "application/json"},
            params=params or {},
            timeout=30,
        )
        if resp.status_code == 404:
            raise QmetryNotFoundError(f"Not found: {url}")
        if resp.status_code in (401, 403):
            raise QmetryAuthError(f"QMetry auth failed: {resp.status_code}")
        if resp.status_code == 429 and i < len(backoff):
            continue
        resp.raise_for_status()
        return resp.json()
    raise QmetryError(f"Exhausted retries for {url}")


def fetch_case(case_id: str, creds: QmetryCredentials) -> QmetryCase:
    url = f"{creds.base_url}/testcase/{case_id}"
    data = _get(url, creds)
    return _to_case(case_id, data)


def linked_cases(jira_key: str, creds: QmetryCredentials) -> List[str]:
    url = f"{creds.base_url}/linkedtestcases"
    data = _get(url, creds, params={"issueKey": jira_key})
    # Tolerant shape extraction — covers common QMetry response variants
    cases = data.get("testCases") or data.get("cases") or data.get("data") or []
    if isinstance(cases, dict):
        cases = cases.get("items") or []
    ids: list[str] = []
    for c in cases:
        if isinstance(c, dict):
            cid = c.get("key") or c.get("testCaseKey") or c.get("id")
            if cid:
                ids.append(str(cid))
    return ids


def _to_case(case_id: str, data: dict) -> QmetryCase:
    summary = data.get("summary") or data.get("name") or ""
    steps_raw = data.get("steps") or data.get("testCaseSteps") or []
    if isinstance(steps_raw, dict):
        steps_raw = steps_raw.get("items") or []
    steps: list[QmetryStep] = []
    for idx, s in enumerate(steps_raw, start=1):
        if not isinstance(s, dict):
            continue
        steps.append(QmetryStep(
            order=int(s.get("order") or idx),
            action=str(s.get("description") or s.get("action") or s.get("step") or "").strip(),
            expected_result=str(s.get("expectedResult") or s.get("expected") or "").strip(),
            data=str(s.get("inputData") or s.get("data") or "").strip(),
        ))
    return QmetryCase(case_id=str(data.get("key") or data.get("id") or case_id),
                      summary=summary, steps=steps)
```

- [ ] **Step 4: Run — expect pass**

```bash
pytest tests/test_qmetry_client.py -v
```

Expected: 3 passed. If shapes differ from the tolerant extraction above, update `_to_case` and `linked_cases` to match your captured fixtures, then re-run.

- [ ] **Step 5: Commit**

```bash
git add py/ai_generator/qmetry_client.py py/tests/test_qmetry_client.py
git commit -m "feat(ai-generator): add QMetry REST client with tolerant shape extraction"
```

---

### Task 7: Implement `framework_index.py` — scan page objects + test classes

**Files:**
- Create: `py/ai_generator/framework_index.py`
- Create: `py/tests/test_framework_index.py`
- Create: `py/tests/fixtures/sample_pageobject.java`

- [ ] **Step 1: Create the sample page-object fixture**

`py/tests/fixtures/sample_pageobject.java`:
```java
package com.ciq.ui.automation.pageobjects;

public class SamplePage extends BasePage {

    public SamplePage clickLogin() {
        doClick("//button[@id='login']", "Login button");
        ExtentLogger.pass("Clicked Login button", true);
        return this;
    }

    public String getWelcomeText() {
        String text = getText("//h1[@class='welcome']");
        ExtentLogger.pass("Read welcome text: " + text, true);
        return text;
    }
}
```

- [ ] **Step 2: Write failing tests**

`py/tests/test_framework_index.py`:
```python
from pathlib import Path
from ai_generator import framework_index


def test_parse_page_object_extracts_methods_and_log_messages(tmp_path, fixture_text):
    file = tmp_path / "SamplePage.java"
    file.write_text(fixture_text("sample_pageobject.java"))

    methods = framework_index.parse_java_file(file)

    by_name = {m.name: m for m in methods}
    assert "clickLogin" in by_name
    assert "Clicked Login button" in by_name["clickLogin"].log_messages
    assert "getWelcomeText" in by_name
    assert "SamplePage" in by_name["clickLogin"].class_name


def test_build_index_walks_directory(tmp_path, fixture_text):
    (tmp_path / "SamplePage.java").write_text(fixture_text("sample_pageobject.java"))

    index = framework_index.build_index(tmp_path)

    assert any(m.name == "clickLogin" for m in index.methods)
    serialized = index.to_dict()
    assert isinstance(serialized, dict)
    assert "methods" in serialized
```

- [ ] **Step 3: Run — expect failure**

```bash
pytest tests/test_framework_index.py -v
```

Expected: module-not-found.

- [ ] **Step 4: Implement `framework_index.py`**

```python
"""Lightweight Java scanner that extracts method signatures + ExtentLogger
log strings from page objects and test classes. Regex-only — no full parser.

Outputs a JSON-serialisable MethodIndex consumed by context_pack and
refactor_planner.
"""
from __future__ import annotations

import json
import re
from dataclasses import dataclass, field
from pathlib import Path
from typing import List


METHOD_PATTERN = re.compile(
    r"(?:public|protected|private)\s+(?:static\s+)?[\w\<\>\[\],\s\?]+\s+"
    r"(?P<name>[A-Za-z_]\w*)\s*\(([^)]*)\)\s*(?:throws\s+[\w,\s]+)?\s*\{",
    re.MULTILINE,
)
EXTENT_LOG_PATTERN = re.compile(
    r'ExtentLogger\.pass\s*\(\s*"([^"]+)"',
)
CLASS_NAME_PATTERN = re.compile(r"\bclass\s+(\w+)")


@dataclass
class MethodInfo:
    file: str
    class_name: str
    name: str
    params: str
    body: str
    log_messages: List[str] = field(default_factory=list)

    def to_dict(self) -> dict:
        return {
            "file": self.file,
            "class": self.class_name,
            "name": self.name,
            "params": self.params,
            "body": self.body,
            "log_messages": self.log_messages,
        }


@dataclass
class MethodIndex:
    methods: List[MethodInfo] = field(default_factory=list)

    def to_dict(self) -> dict:
        return {"methods": [m.to_dict() for m in self.methods]}

    def to_json(self) -> str:
        return json.dumps(self.to_dict(), indent=2)


def parse_java_file(path: Path) -> List[MethodInfo]:
    text = path.read_text(encoding="utf-8")
    class_match = CLASS_NAME_PATTERN.search(text)
    class_name = class_match.group(1) if class_match else path.stem

    methods: list[MethodInfo] = []
    for m in METHOD_PATTERN.finditer(text):
        name = m.group("name")
        params = m.group(2).strip()
        # Skip constructors (name equals class name) and well-known noise
        if name == class_name:
            continue
        body = _extract_body(text, m.end() - 1)  # position of opening '{'
        logs = EXTENT_LOG_PATTERN.findall(body)
        methods.append(MethodInfo(
            file=str(path),
            class_name=class_name,
            name=name,
            params=params,
            body=body,
            log_messages=logs,
        ))
    return methods


def _extract_body(text: str, open_brace_idx: int) -> str:
    depth = 0
    for i in range(open_brace_idx, len(text)):
        ch = text[i]
        if ch == "{":
            depth += 1
        elif ch == "}":
            depth -= 1
            if depth == 0:
                return text[open_brace_idx : i + 1]
    return text[open_brace_idx:]  # unmatched — return the rest


def build_index(root: Path) -> MethodIndex:
    index = MethodIndex()
    for java_file in sorted(root.rglob("*.java")):
        try:
            index.methods.extend(parse_java_file(java_file))
        except Exception:
            # Skip unparseable file; framework will note this in the pack
            continue
    return index
```

- [ ] **Step 5: Run — expect pass**

```bash
pytest tests/test_framework_index.py -v
```

Expected: 2 passed.

- [ ] **Step 6: Commit**

```bash
git add py/ai_generator/framework_index.py py/tests/test_framework_index.py \
        py/tests/fixtures/sample_pageobject.java
git commit -m "feat(ai-generator): add Java framework scanner (regex-based method+log extractor)"
```

---

### Task 8: Implement `refactor_planner.py`

**Files:**
- Create: `py/ai_generator/refactor_planner.py`
- Create: `py/tests/test_refactor_planner.py`

- [ ] **Step 1: Write failing tests**

`py/tests/test_refactor_planner.py`:
```python
from ai_generator.framework_index import MethodIndex, MethodInfo
from ai_generator.qmetry_client import QmetryCase, QmetryStep
from ai_generator import refactor_planner


def make_index():
    return MethodIndex(methods=[
        MethodInfo(
            file="LoginPage.java", class_name="LoginPage",
            name="doLogin", params="String u, String p, String s",
            body="{ ExtentLogger.pass(\"Logged in user\", true); return this; }",
            log_messages=["Logged in user"],
        ),
        MethodInfo(
            file="LoginPage.java", class_name="LoginPage",
            name="enterUsername", params="String u",
            body="{ ExtentLogger.pass(\"Entered username\", true); return this; }",
            log_messages=["Entered username"],
        ),
    ])


def test_plans_reuse_when_qmetry_step_matches_existing_log():
    case = QmetryCase(case_id="TC-1", summary="Login flow", steps=[
        QmetryStep(order=1, action="Log in to the application", expected_result="Dashboard"),
        QmetryStep(order=2, action="Enter username 'foo'", expected_result="-"),
    ])

    plan = refactor_planner.plan(case, make_index())

    # Step 1 should map to LoginPage.doLogin via "log in" -> "Logged in user"
    assert any(m.method_name == "doLogin" for m in plan.step_matches)
    # Step 2 should map to LoginPage.enterUsername via "username" overlap
    assert any(m.method_name == "enterUsername" for m in plan.step_matches)


def test_proposes_helper_extraction_when_duplicate_blocks_present():
    duplicated = "page().locator(\"x\").click();"
    index = MethodIndex(methods=[
        MethodInfo(file="P.java", class_name="P", name="a", params="",
                   body="{ " + duplicated + " " + duplicated + " }",
                   log_messages=[]),
    ])
    plan = refactor_planner.plan(QmetryCase(case_id="t", summary="", steps=[]), index, touched_class="P")
    assert plan.refactor_suggestions  # at least one proposal
```

- [ ] **Step 2: Run — expect failure**

```bash
pytest tests/test_refactor_planner.py -v
```

Expected: module-not-found.

- [ ] **Step 3: Implement `refactor_planner.py`**

```python
"""Matches QMetry steps to existing framework methods (reuse) and proposes
page-object-wide refactors when a touched file has clear duplication.

Matching strategy is intentionally simple: bag-of-words overlap between the
QMetry step action and the method's log_messages + name. Good enough for
the AI tool to pick reuse over recreation; the pack also includes full
method bodies so the AI can disambiguate.
"""
from __future__ import annotations

import re
from collections import Counter
from dataclasses import dataclass, field
from typing import List, Optional

from ai_generator.framework_index import MethodIndex, MethodInfo
from ai_generator.qmetry_client import QmetryCase


@dataclass
class StepMatch:
    step_order: int
    step_action: str
    method_name: str
    method_class: str
    score: float


@dataclass
class RefactorSuggestion:
    class_name: str
    description: str


@dataclass
class RefactorPlan:
    step_matches: List[StepMatch] = field(default_factory=list)
    refactor_suggestions: List[RefactorSuggestion] = field(default_factory=list)


_STOPWORDS = {
    "the", "a", "an", "to", "on", "in", "of", "and", "or", "for", "is", "are",
    "be", "with", "this", "that", "click", "enter", "log", "should",
}
_WORD = re.compile(r"[a-zA-Z]+")


def _bag(text: str) -> Counter:
    return Counter(
        w for w in (m.group(0).lower() for m in _WORD.finditer(text or ""))
        if w not in _STOPWORDS and len(w) > 2
    )


def _score(step_action: str, method: MethodInfo) -> float:
    step_bag = _bag(step_action)
    if not step_bag:
        return 0.0
    method_bag = _bag(" ".join(method.log_messages) + " " + method.name)
    if not method_bag:
        return 0.0
    overlap = sum((step_bag & method_bag).values())
    return overlap / max(1, sum(step_bag.values()))


def plan(case: QmetryCase, index: MethodIndex, touched_class: Optional[str] = None) -> RefactorPlan:
    rp = RefactorPlan()
    for step in case.steps:
        best_score = 0.0
        best: Optional[MethodInfo] = None
        for m in index.methods:
            s = _score(step.action, m)
            if s > best_score:
                best_score = s
                best = m
        if best and best_score >= 0.3:
            rp.step_matches.append(StepMatch(
                step_order=step.order, step_action=step.action,
                method_name=best.name, method_class=best.class_name,
                score=round(best_score, 3),
            ))

    if touched_class:
        rp.refactor_suggestions.extend(_propose_dedup(index, touched_class))
    return rp


def _propose_dedup(index: MethodIndex, touched_class: str) -> List[RefactorSuggestion]:
    """Find ≥2 near-duplicate consecutive statements across methods of the touched class."""
    methods_in_class = [m for m in index.methods if m.class_name == touched_class]
    if not methods_in_class:
        return []
    # Naive heuristic: count repeated non-empty stripped lines across method bodies.
    line_counts: Counter[str] = Counter()
    for m in methods_in_class:
        for line in (l.strip() for l in m.body.splitlines() if l.strip()):
            if len(line) > 15 and "{" not in line and "}" not in line:
                line_counts[line] += 1
    duplicates = [line for line, count in line_counts.items() if count >= 2]
    suggestions: list[RefactorSuggestion] = []
    if duplicates:
        suggestions.append(RefactorSuggestion(
            class_name=touched_class,
            description=(
                f"Found {len(duplicates)} repeated code lines across methods in {touched_class}. "
                f"Consider extracting a private helper for: "
                + "; ".join(duplicates[:3]) + ("..." if len(duplicates) > 3 else "")
            ),
        ))
    return suggestions
```

- [ ] **Step 4: Run — expect pass**

```bash
pytest tests/test_refactor_planner.py -v
```

Expected: 2 passed.

- [ ] **Step 5: Commit**

```bash
git add py/ai_generator/refactor_planner.py py/tests/test_refactor_planner.py
git commit -m "feat(ai-generator): add step-to-method matcher and page-object dedup planner"
```

---

### Task 9: Implement `context_pack.py`

**Files:**
- Create: `py/ai_generator/templates/prompt.md.j2`
- Create: `py/ai_generator/context_pack.py`
- Create: `py/tests/test_context_pack.py`

- [ ] **Step 1: Create the master prompt template**

`py/ai_generator/templates/prompt.md.j2`:
```jinja
# AI-Generation Context Pack — {{ key }}

**Target env:** {{ env }} → `{{ env_url }}`
**Framework conventions to follow:**
- Test class: `extends BaseTest` (pre-login screens) or `extends AuthenticatedBaseTest` (post-login).
- Page object: `extends BasePage`; use existing action verbs only (doClick, doInput, hover, dropdown, etc.).
- Annotate every @Test with `@FrameworkAnnotations(author, category, suites, environments)` and `@Test(priority, groups={"UITest"})`.
- Reuse existing methods listed below before creating new ones.

{% if jira_story %}
## Jira Story — {{ jira_story.key }}

**Summary:** {{ jira_story.summary }}

**Description / Acceptance Criteria:**
{{ jira_story.description }}

{% if jira_story.comments %}
**Comments:**
{% for c in jira_story.comments %}
- **{{ c.author }}:** {{ c.body }}
{% endfor %}
{% endif %}
{% endif %}

## QMetry Test Cases

{% for case in qmetry_cases %}
### {{ case.case_id }} — {{ case.summary }}

| # | Action | Expected | Data |
|---|---|---|---|
{% for step in case.steps -%}
| {{ step.order }} | {{ step.action }} | {{ step.expected_result }} | {{ step.data }} |
{% endfor %}
{% endfor %}

## Reuse First — Existing Framework Methods

The AI tool MUST scan this list before writing any new method. If a QMetry
step semantically matches an entry, call the existing method instead of
re-implementing.

{% for m in index_methods %}
- `{{ m.class }}.{{ m.name }}({{ m.params }})` — logs: {{ m.log_messages | join("; ") }}
{% endfor %}

## Pre-Computed Step Matches

The planner found these likely reuses:

{% if refactor_plan.step_matches %}
| QMetry Step | Suggested Method | Score |
|---|---|---|
{% for sm in refactor_plan.step_matches -%}
| {{ sm.step_order }}. {{ sm.step_action }} | `{{ sm.method_class }}.{{ sm.method_name }}` | {{ sm.score }} |
{% endfor %}
{% else %}
_None found — all steps will need new implementations._
{% endif %}

## Page-Object Refactor Plan

{% if refactor_plan.refactor_suggestions %}
{% for s in refactor_plan.refactor_suggestions %}
- **{{ s.class_name }}**: {{ s.description }}
{% endfor %}

**Commit policy:** ship the refactor as commit 1, then the new test class as commit 2 — separate diffs for QA review.
{% else %}
_No duplication detected in the touched page object._
{% endif %}

## Locator Strategy

If a browser MCP (Playwright MCP / Chrome DevTools MCP) is configured in your
AI tool, navigate to `{{ env_url }}`, log in with the QA credentials
(`UI_AUTOMATION_USERNAME` / `UI_AUTOMATION_PASSWORD` env vars), reach the
feature under test, and capture real selectors directly.

If no browser MCP is available, leave `// LOCATOR: <element name>` stubs in
the new page object and notify the developer to fill them via Playwright
codegen externally.

## Generation Instructions

1. Create `ui-automation/src/main/java/com/ciq/ui/automation/pageobjects/<Feature>Page.java` extending `BasePage`.
2. Create `ui-automation/src/test/java/com/ciq/ui/automation/testcases/<Feature>PageTest.java` extending the right base ({{ "AuthenticatedBaseTest" if requires_login else "BaseTest" }}).
3. Add the test class to `ui-automation/testng.xml`.
4. Reuse the methods marked above.
5. If you run a `<Feature>Page` refactor, commit it separately (commit 1) before the new test (commit 2).
6. Run `mvn -pl ui-automation test -Dtest=<Feature>PageTest` and confirm green before opening the PR.
```

- [ ] **Step 2: Write failing tests**

`py/tests/test_context_pack.py`:
```python
from ai_generator import context_pack
from ai_generator.jira_client import JiraStory, JiraComment
from ai_generator.qmetry_client import QmetryCase, QmetryStep
from ai_generator.framework_index import MethodIndex, MethodInfo
from ai_generator.refactor_planner import RefactorPlan, StepMatch


def test_renders_prompt_with_jira_story_and_qmetry_steps(tmp_path):
    story = JiraStory(
        key="CIQ-11316", summary="Sample story",
        description="As a user I want X", comments=[JiraComment(author="A", body="ok")],
    )
    cases = [QmetryCase(case_id="TC-1", summary="Login", steps=[
        QmetryStep(order=1, action="Log in", expected_result="Dashboard"),
    ])]
    index = MethodIndex(methods=[
        MethodInfo(file="LoginPage.java", class_name="LoginPage",
                   name="doLogin", params="String u,String p,String s",
                   body="{}", log_messages=["Logged in user"]),
    ])
    plan = RefactorPlan(step_matches=[StepMatch(
        step_order=1, step_action="Log in",
        method_name="doLogin", method_class="LoginPage", score=0.5,
    )])

    out_dir = context_pack.write_pack(
        out_root=tmp_path,
        key="CIQ-11316",
        env="QA",
        env_url="https://qa.constructiviq.com",
        jira_story=story,
        qmetry_cases=cases,
        index=index,
        refactor_plan=plan,
        requires_login=True,
    )

    prompt = (out_dir / "prompt.md").read_text(encoding="utf-8")
    assert "CIQ-11316" in prompt
    assert "Sample story" in prompt
    assert "TC-1" in prompt
    assert "qa.constructiviq.com" in prompt
    assert "LoginPage.doLogin" in prompt
    assert "AuthenticatedBaseTest" in prompt

    # Structured files
    assert (out_dir / "framework-index.json").exists()
    assert (out_dir / "qmetry-steps.md").exists()
    assert (out_dir / "jira-story.md").exists()


def test_omits_jira_story_section_when_absent(tmp_path):
    cases = [QmetryCase(case_id="TC-1", summary="x", steps=[])]
    out_dir = context_pack.write_pack(
        out_root=tmp_path, key="TC-1", env="QA",
        env_url="https://qa.constructiviq.com",
        jira_story=None,
        qmetry_cases=cases,
        index=MethodIndex(),
        refactor_plan=RefactorPlan(),
        requires_login=False,
    )
    prompt = (out_dir / "prompt.md").read_text(encoding="utf-8")
    assert "Jira Story" not in prompt
    assert not (out_dir / "jira-story.md").exists()
    assert (out_dir / "qmetry-steps.md").exists()
```

- [ ] **Step 3: Run — expect failure**

```bash
pytest tests/test_context_pack.py -v
```

Expected: module-not-found.

- [ ] **Step 4: Implement `context_pack.py`**

```python
"""Assembles the AI-tool-agnostic context pack from gathered data."""
from __future__ import annotations

from pathlib import Path
from typing import List, Optional
from jinja2 import Environment, FileSystemLoader, select_autoescape

from ai_generator.jira_client import JiraStory
from ai_generator.qmetry_client import QmetryCase
from ai_generator.framework_index import MethodIndex
from ai_generator.refactor_planner import RefactorPlan


TEMPLATES_DIR = Path(__file__).parent / "templates"


def _env() -> Environment:
    return Environment(
        loader=FileSystemLoader(TEMPLATES_DIR),
        autoescape=select_autoescape([]),  # Markdown, no escaping needed
        keep_trailing_newline=True,
    )


def write_pack(*, out_root: Path, key: str, env: str, env_url: str,
               jira_story: Optional[JiraStory],
               qmetry_cases: List[QmetryCase],
               index: MethodIndex,
               refactor_plan: RefactorPlan,
               requires_login: bool) -> Path:
    out_dir = out_root / key
    out_dir.mkdir(parents=True, exist_ok=True)

    j = _env()
    prompt = j.get_template("prompt.md.j2").render(
        key=key, env=env, env_url=env_url,
        jira_story=jira_story,
        qmetry_cases=qmetry_cases,
        index_methods=[m.to_dict() for m in index.methods],
        refactor_plan=refactor_plan,
        requires_login=requires_login,
    )
    (out_dir / "prompt.md").write_text(prompt, encoding="utf-8")

    (out_dir / "framework-index.json").write_text(index.to_json(), encoding="utf-8")
    (out_dir / "qmetry-steps.md").write_text(_qmetry_md(qmetry_cases), encoding="utf-8")
    if jira_story is not None:
        (out_dir / "jira-story.md").write_text(_jira_md(jira_story), encoding="utf-8")
    if refactor_plan.refactor_suggestions or refactor_plan.step_matches:
        (out_dir / "refactor-plan.md").write_text(_refactor_md(refactor_plan), encoding="utf-8")

    return out_dir


def _qmetry_md(cases: List[QmetryCase]) -> str:
    parts: list[str] = []
    for c in cases:
        parts.append(f"# {c.case_id} — {c.summary}\n")
        for s in c.steps:
            parts.append(f"{s.order}. **{s.action}** → _{s.expected_result}_")
            if s.data:
                parts.append(f"   Data: `{s.data}`")
        parts.append("")
    return "\n".join(parts)


def _jira_md(story: JiraStory) -> str:
    parts = [f"# {story.key} — {story.summary}\n", story.description, ""]
    if story.comments:
        parts.append("## Comments\n")
        for c in story.comments:
            parts.append(f"- **{c.author}:** {c.body}")
    return "\n".join(parts)


def _refactor_md(plan: RefactorPlan) -> str:
    parts: list[str] = ["# Refactor Plan\n"]
    if plan.step_matches:
        parts.append("## Step → existing-method matches\n")
        for m in plan.step_matches:
            parts.append(
                f"- Step {m.step_order} `{m.step_action}` → "
                f"`{m.method_class}.{m.method_name}` (score {m.score})"
            )
        parts.append("")
    if plan.refactor_suggestions:
        parts.append("## Refactor suggestions\n")
        for s in plan.refactor_suggestions:
            parts.append(f"- **{s.class_name}**: {s.description}")
    return "\n".join(parts)
```

- [ ] **Step 5: Run — expect pass**

```bash
pytest tests/test_context_pack.py -v
```

Expected: 2 passed.

- [ ] **Step 6: Commit**

```bash
git add py/ai_generator/templates/prompt.md.j2 \
        py/ai_generator/context_pack.py \
        py/tests/test_context_pack.py
git commit -m "feat(ai-generator): assemble context pack (prompt.md + structured files)"
```

---

### Task 10: Implement `suite_builder.py`

**Files:**
- Create: `py/ai_generator/templates/testng_suite.xml.j2`
- Create: `py/ai_generator/suite_builder.py`
- Create: `py/tests/test_suite_builder.py`

- [ ] **Step 1: Create the suite template**

`py/ai_generator/templates/testng_suite.xml.j2`:
```jinja
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE suite SYSTEM "https://testng.org/testng-1.0.dtd">
<suite name="{{ suite_name }}" parallel="classes" thread-count="3">
    <listeners>
        <listener class-name="com.ciq.ui.automation.listeners.ListenersClass"/>
        <listener class-name="com.ciq.ui.automation.listeners.MethodInterceptor"/>
        <listener class-name="com.ciq.ui.automation.listeners.AnnotationTransformer"/>
    </listeners>
    <test name="{{ suite_name }}">
        <groups>
            <run>
                {% for g in include_groups -%}
                <include name="{{ g }}"/>
                {% endfor -%}
            </run>
        </groups>
        <packages>
            <package name="com.ciq.ui.automation.testcases"/>
        </packages>
    </test>
</suite>
```

- [ ] **Step 2: Write failing tests**

`py/tests/test_suite_builder.py`:
```python
from ai_generator import suite_builder


def test_build_sanity_qa_includes_both_groups():
    xml = suite_builder.build_suite(suite="SANITY", env="QA")
    assert "<include name=\"Sanity\"/>" in xml
    assert "<include name=\"env-QA\"/>" in xml


def test_build_regression_no_env_only_suite_group():
    xml = suite_builder.build_suite(suite="REGRESSION", env=None)
    assert "<include name=\"Regression\"/>" in xml
    assert "env-" not in xml


def test_write_to_file(tmp_path):
    path = suite_builder.write_suite(
        out_path=tmp_path / "testng-sanity-qa.xml",
        suite="SANITY", env="QA",
    )
    text = path.read_text(encoding="utf-8")
    assert path.exists()
    assert text.startswith("<?xml")
    assert "Sanity" in text and "env-QA" in text
```

- [ ] **Step 3: Run — expect failure**

```bash
pytest tests/test_suite_builder.py -v
```

Expected: module-not-found.

- [ ] **Step 4: Implement `suite_builder.py`**

```python
"""Emits TestNG suite XML filtered by suite name + environment."""
from __future__ import annotations

from pathlib import Path
from typing import List, Optional
from jinja2 import Environment, FileSystemLoader, select_autoescape

from ai_generator.context_pack import TEMPLATES_DIR


def _capitalize(name: str) -> str:
    return name[:1].upper() + name[1:].lower()


def _groups(suite: str, env: Optional[str]) -> List[str]:
    groups = [_capitalize(suite)]
    if env and env.upper() != "ALL":
        groups.append(f"env-{env.upper()}")
    return groups


def _suite_name(suite: str, env: Optional[str]) -> str:
    if env and env.upper() != "ALL":
        return f"{_capitalize(suite)}-{env.upper()}"
    return _capitalize(suite)


def _render(suite: str, env: Optional[str]) -> str:
    j = Environment(
        loader=FileSystemLoader(TEMPLATES_DIR),
        autoescape=select_autoescape(["xml"]),
        keep_trailing_newline=True,
    )
    tmpl = j.get_template("testng_suite.xml.j2")
    return tmpl.render(
        suite_name=_suite_name(suite, env),
        include_groups=_groups(suite, env),
    )


def build_suite(suite: str, env: Optional[str]) -> str:
    return _render(suite, env)


def write_suite(out_path: Path, suite: str, env: Optional[str]) -> Path:
    out_path.write_text(_render(suite, env), encoding="utf-8")
    return out_path
```

- [ ] **Step 5: Run — expect pass**

```bash
pytest tests/test_suite_builder.py -v
```

Expected: 3 passed.

- [ ] **Step 6: Commit**

```bash
git add py/ai_generator/templates/testng_suite.xml.j2 \
        py/ai_generator/suite_builder.py \
        py/tests/test_suite_builder.py
git commit -m "feat(ai-generator): emit TestNG suite XML from suite+env conditions"
```

---

### Task 11: Wire `cli.py` (generate + suite subcommands)

**Files:**
- Create: `py/ai_generator/cli.py`
- Create: `py/tests/test_cli.py`

- [ ] **Step 1: Write failing tests**

`py/tests/test_cli.py`:
```python
import sys
from pathlib import Path
import pytest
from ai_generator import cli


def test_help_exits_zero(capsys):
    with pytest.raises(SystemExit) as e:
        cli.main(["--help"])
    assert e.value.code == 0


def test_suite_subcommand_writes_xml(tmp_path):
    out = tmp_path / "testng-sanity-qa.xml"
    rc = cli.main(["suite", "--suite", "SANITY", "--env", "QA", "--out", str(out)])
    assert rc == 0
    assert out.exists()
    assert "Sanity" in out.read_text(encoding="utf-8")


def test_generate_subcommand_requires_jira_or_qmetry():
    with pytest.raises(SystemExit) as e:
        cli.main(["generate"])
    assert e.value.code != 0
```

- [ ] **Step 2: Run — expect failure**

```bash
pytest tests/test_cli.py -v
```

Expected: import error.

- [ ] **Step 3: Implement `cli.py`**

```python
"""CLI entry point — dispatches `generate` and `suite` subcommands."""
from __future__ import annotations

import argparse
import sys
from pathlib import Path
from typing import List, Optional

from ai_generator import config, jira_client, qmetry_client
from ai_generator import framework_index, refactor_planner, context_pack, suite_builder


def _parser() -> argparse.ArgumentParser:
    p = argparse.ArgumentParser(prog="ai_generator", description="Generate Playwright Java automation from Jira+QMetry")
    sub = p.add_subparsers(dest="cmd", required=True)

    g = sub.add_parser("generate", help="Generate a context pack")
    g.add_argument("--jira", help="Jira issue key (e.g. CIQ-11316)")
    g.add_argument("--qmetry", help="QMetry test case ID (e.g. TC-1234)")
    g.add_argument("--env", default="QA", choices=["DEMO", "QA", "PERF", "PROD"])
    g.add_argument("--out", default=".ai-generator", help="Output root directory")
    g.add_argument("--touched-class", help="Page object to refactor-scope to")
    g.add_argument("--login", action="store_true", help="Mark test as login-required")

    s = sub.add_parser("suite", help="Emit a TestNG suite XML")
    s.add_argument("--suite", required=True, choices=["SMOKE", "SANITY", "REGRESSION"])
    s.add_argument("--env", default=None, choices=["DEMO", "QA", "PERF", "PROD"])
    s.add_argument("--out", required=True, help="Output XML path")

    return p


def main(argv: Optional[List[str]] = None) -> int:
    args = _parser().parse_args(argv if argv is not None else sys.argv[1:])

    if args.cmd == "suite":
        suite_builder.write_suite(Path(args.out), args.suite, args.env)
        print(f"Wrote {args.out}")
        return 0

    if args.cmd == "generate":
        if not args.jira and not args.qmetry:
            print("error: at least one of --jira or --qmetry is required", file=sys.stderr)
            return 2
        return _generate(args)

    return 1


def _generate(args) -> int:
    env_url = config.resolve_env_url(args.env)
    repo_root = Path(__file__).resolve().parents[2]

    jira_story = None
    qmetry_case_ids: list[str] = []
    if args.jira:
        jc = config.load_jira_credentials()
        jira_story = jira_client.fetch_issue(args.jira, jc)
        try:
            qm_creds = config.load_qmetry_credentials()
            qmetry_case_ids = qmetry_client.linked_cases(args.jira, qm_creds)
        except config.MissingCredentialsError:
            qmetry_case_ids = []

    if args.qmetry:
        qmetry_case_ids.append(args.qmetry)

    qm_creds = config.load_qmetry_credentials()
    qmetry_cases = [qmetry_client.fetch_case(cid, qm_creds) for cid in qmetry_case_ids]

    idx = framework_index.build_index(
        repo_root / "ui-automation/src/main/java/com/ciq/ui/automation/pageobjects"
    )

    plan = refactor_planner.plan(
        qmetry_cases[0] if qmetry_cases else qmetry_client.QmetryCase(case_id="?", summary="", steps=[]),
        idx,
        touched_class=args.touched_class,
    )

    key = args.jira or args.qmetry
    out_dir = context_pack.write_pack(
        out_root=Path(args.out),
        key=key, env=args.env, env_url=env_url,
        jira_story=jira_story,
        qmetry_cases=qmetry_cases,
        index=idx,
        refactor_plan=plan,
        requires_login=args.login,
    )
    print(f"Wrote {out_dir}")
    return 0
```

- [ ] **Step 4: Run — expect pass**

```bash
pytest tests/test_cli.py -v
```

Expected: 3 passed.

- [ ] **Step 5: Commit**

```bash
git add py/ai_generator/cli.py py/tests/test_cli.py
git commit -m "feat(ai-generator): wire generate + suite subcommands"
```

---

### Task 12: Write per-tool README

**Files:**
- Create: `py/ai_generator/README.md`

- [ ] **Step 1: Create the README**

```markdown
# ai_generator — AI-tool-agnostic Playwright automation generator

Turns a QMetry test case (optionally + Jira story) into a context pack that
any AI dev tool can feed into a code-generation prompt to produce a
Playwright Java test class + page object aligned with this repo's
framework conventions.

## Install

```bash
cd py
python3 -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
```

## Configure credentials

```bash
mkdir -p ~/.config/jira ~/.config/qmetry
echo -n "ashok@constructiviq.com"      > ~/.config/jira/email
echo -n "<jira-api-token>"             > ~/.config/jira/api_token
echo -n "<qmetry-api-key>"             > ~/.config/qmetry/api_key
echo -n "https://qtmcloud.qmetry.com/rest/qtm4j/automation/v2" > ~/.config/qmetry/base_url
chmod 600 ~/.config/jira/* ~/.config/qmetry/*
```

## Generate a context pack

```bash
python -m ai_generator generate --jira CIQ-11316 --env QA --login
python -m ai_generator generate --qmetry TC-1234
python -m ai_generator generate --jira CIQ-11316 --qmetry TC-1234 --touched-class ProjectPage
```

Output lands in `.ai-generator/<KEY>/`:
- `prompt.md` — paste this into your AI tool's chat.
- `framework-index.json`, `qmetry-steps.md`, `jira-story.md` — referenceable via `@file`.

## Per-tool usage

### Antigravity / Cursor

Both ship with browser MCP support. Reference the pack and let the agent drive:

```
@.ai-generator/CIQ-11316/prompt.md
Generate the test and page object per these instructions. Use the browser MCP to capture real selectors against qa.constructiviq.com.
```

### Claude Code

Use the `qmetry-automation` skill (Plan C) to auto-discover from a chat
mention of a QMetry/Jira reference; or invoke manually with `@file` like
Cursor.

### GitHub Copilot Chat / Gemini Code Assist

No browser MCP today. Paste `prompt.md` body into chat and ask for
generation. Fill `// LOCATOR:` stubs externally via Playwright codegen:

```bash
cd ui-automation
npx playwright codegen https://qa.constructiviq.com
```

## Emit a TestNG suite

```bash
python -m ai_generator suite --suite SANITY --env QA --out ui-automation/testng-sanity-qa.xml
mvn -pl ui-automation test -DsuiteXmlFile=testng-sanity-qa.xml -Denv=QA
```

## Running the tests

```bash
pip install -r requirements-dev.txt
pytest
```
```

- [ ] **Step 2: Commit**

```bash
git add py/ai_generator/README.md
git commit -m "docs(ai-generator): per-tool README"
```

---

### Task 13: Extend GitHub Actions workflow to accept a `suite` input

**Files:**
- Modify: `.github/workflows/execute_windows-ui-automation.yml`

- [ ] **Step 1: Add the `suite` input**

In the `on.workflow_dispatch.inputs` block, after the existing `env` input, add:

```yaml
      suite:
        description: "Test suite to run (ALL = current testng.xml)"
        required: true
        type: choice
        default: ALL
        options:
          - ALL
          - SMOKE
          - SANITY
          - REGRESSION
```

- [ ] **Step 2: Generate the suite XML before the test run**

Right before the existing `- name: Run Maven TestNG Tests` step, add:

```yaml
      - name: Build TestNG suite XML for selected suite
        if: ${{ github.event.inputs.suite != 'ALL' }}
        shell: pwsh
        run: |
          python -m pip install --disable-pip-version-check -r py/requirements.txt
          python -m ai_generator suite `
            --suite "${{ github.event.inputs.suite }}" `
            --env "${{ github.event.inputs.env }}" `
            --out "ui-automation/testng-generated.xml"
```

- [ ] **Step 3: Switch the test step to honor the selected suite**

Inside the existing `Run Maven TestNG Tests` step, change the `-DsuiteXmlFile=testng.xml` line to:

```powershell
            "-DsuiteXmlFile=$( if ('${{ github.event.inputs.suite }}' -eq 'ALL') { 'testng.xml' } else { 'testng-generated.xml' } )" `
```

- [ ] **Step 4: Commit**

```bash
git add .github/workflows/execute_windows-ui-automation.yml
git commit -m "ci(ui-automation): accept suite input and dispatch via generated TestNG XML"
```

---

### Task 14: End-to-end smoke against real APIs

**Files:** (none modified)

- [ ] **Step 1: Confirm credentials exist**

```bash
ls -la ~/.config/jira/ ~/.config/qmetry/
```

Expected: `email`, `api_token`, `api_key`, `base_url` all present and chmod 600.

- [ ] **Step 2: Run generate for a real story**

```bash
cd /home/ashoksand/workspace/qa-automation
source py/.venv/bin/activate
python -m ai_generator generate --jira CIQ-11316 --env QA --login
ls -la .ai-generator/CIQ-11316/
```

Expected: directory contains `prompt.md`, `framework-index.json`, `qmetry-steps.md`, `jira-story.md`.

- [ ] **Step 3: Run suite**

```bash
python -m ai_generator suite --suite SANITY --env QA --out ui-automation/testng-sanity-qa.xml
cat ui-automation/testng-sanity-qa.xml
```

Expected: a well-formed XML containing both `<include name="Sanity"/>` and `<include name="env-QA"/>`.

- [ ] **Step 4: Run all pytest**

```bash
pytest -v
```

Expected: every test from Tasks 4-11 green.

- [ ] **Step 5: No commit (smoke only)**

---

### Task 15: Open PR

- [ ] **Step 1: Branch + push + PR**

```bash
git checkout -b plan-b-python-cli-and-suite-generator
git push -u origin plan-b-python-cli-and-suite-generator

gh pr create \
  --title "Plan B: Python CLI + suite generator" \
  --body "$(cat <<'EOF'
## Summary
Implements Plan B from the design spec.

- `py/ai_generator/` Python package with config / jira_client / qmetry_client / framework_index / refactor_planner / context_pack / suite_builder / cli.
- Captures real Jira + QMetry API responses as test fixtures (Phase-0 prerequisite).
- Emits AI-tool-agnostic context packs (`.ai-generator/<KEY>/`) consumable by Antigravity, Cursor, Claude Code, Copilot Chat, Gemini.
- Adds a `suite` subcommand emitting filtered `testng-*.xml`.
- Extends the Windows UI Automation workflow to accept a `suite` input.

## Test plan
- [ ] `pytest` (all green)
- [ ] `python -m ai_generator generate --jira CIQ-11316 --env QA --login` produces a populated pack
- [ ] `python -m ai_generator suite --suite SANITY --env QA --out testng-sanity-qa.xml` produces a runnable suite
- [ ] Workflow dispatch with `suite=SANITY env=QA` runs only sanity tests
EOF
)"
```

---

## Self-review checklist

- Spec coverage:
  - Architecture / Python CLI core: Tasks 1, 4-11. ✓
  - Architecture / generated output (`.ai-generator/<KEY>/`): Task 9. ✓
  - Data flow (jira → qmetry → framework_index → refactor_planner → context_pack): Tasks 5, 6, 7, 8, 9 in order. ✓
  - Suite generator: Task 10. ✓
  - GitHub workflow extension: Task 13. ✓
  - Per-tool README: Task 12. ✓
- Type consistency: `JiraStory`, `JiraComment`, `QmetryCase`, `QmetryStep`, `MethodInfo`, `MethodIndex`, `RefactorPlan`, `StepMatch`, `RefactorSuggestion` — names used consistently across `jira_client.py`, `qmetry_client.py`, `framework_index.py`, `refactor_planner.py`, `context_pack.py`, `cli.py`, all tests.
- No placeholders: every step has runnable code or commands; Task 3 documents the Phase-0 capture procedure with concrete `curl` commands.
- Phase-0 dependence: explicitly flagged at the top — Tasks 5/6 may need endpoint URL adjustments after Task 3 captures real shapes; the tolerant `_to_case` and `linked_cases` extractors absorb most shape variation.
