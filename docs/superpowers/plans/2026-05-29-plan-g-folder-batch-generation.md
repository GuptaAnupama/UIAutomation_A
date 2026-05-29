# Plan G — Folder / Batch Generation — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add a `generate-folder` subcommand that enumerates a QMetry folder, writes one shared `_common.md` (reuse inventory + framework conventions) and per-case `prompt.md` packs under `.ai-generator/folder-<id>/`, skips stepless + already-automated cases, and reports a run summary. `parse` learns to extract folder ids from URLs and emit `--folder <id>`.

**Architecture:** New `batch_generator.py` orchestrator reuses `framework_index`, `scope`, `vocab`, `refactor_planner`, `qmetry_client`. Two new Jinja templates split shared from per-case content. Trigger files route folder ids → `generate-folder`; single ids continue to use `generate`. Single-case `generate` is untouched.

**Tech Stack:** Python 3.11 + pytest, Jinja2.

**Spec:** `docs/superpowers/specs/2026-05-29-folder-batch-generation-design.md`

**Branch:** `poc-ai-automation-generator` (already checked out). **Python env:** `cd py && source .venv/bin/activate` before pytest. Do NOT push.

---

## File Structure

**New:**
- `py/ai_generator/batch_generator.py` — orchestrator
- `py/ai_generator/templates/prompt_batch_common.md.j2` — shared content per batch
- `py/ai_generator/templates/prompt_batch_case.md.j2` — per-case content (references `_common.md`)
- `py/tests/test_batch_generator.py`

**Modified:**
- `py/ai_generator/qmetry_client.py` — add `list_folder_cases`
- `py/ai_generator/parse_ref.py` — recognise folder URLs; `--folder` flag
- `py/ai_generator/cli.py` — `generate-folder` subcommand
- `.claude/skills/qmetry-automation/SKILL.md`, `.cursor/rules/qmetry-automation.mdc`, `AGENTS.md` — routing
- `py/tests/test_qmetry_client.py`, `py/tests/test_parse_ref.py`, `py/tests/test_cli.py`, `py/tests/test_trigger_files.py` — extend
- `py/ai_generator/README.md` and `docs/ai-generator-handbook.md` — docs

---

### Task 1: `qmetry_client.list_folder_cases` (paginated search)

**Files:**
- Modify: `py/ai_generator/qmetry_client.py`
- Modify: `py/tests/test_qmetry_client.py`

- [ ] **Step 1: Write failing tests**

Append to `py/tests/test_qmetry_client.py`:
```python
@responses.activate
def test_list_folder_cases_single_page(qm_creds):
    responses.add(
        responses.POST, f"{BASE}/testcases/search",
        json={"total": 2, "startAt": 0, "maxResults": 50, "data": [
            {"id": "id1", "key": "CIQ-TC-100", "summary": "first",  "isAutomated": False},
            {"id": "id2", "key": "CIQ-TC-101", "summary": "second", "isAutomated": True},
        ]}, status=200)
    rows = qmetry_client.list_folder_cases(1500150, 10000, qm_creds)
    assert [r["key"] for r in rows] == ["CIQ-TC-100", "CIQ-TC-101"]
    assert rows[0]["is_automated"] is False
    assert rows[1]["is_automated"] is True


@responses.activate
def test_list_folder_cases_paginates(qm_creds):
    responses.add(responses.POST, f"{BASE}/testcases/search",
                  json={"total": 3, "startAt": 0, "maxResults": 2, "data": [
                      {"id": "a", "key": "CIQ-TC-1", "summary": "x"},
                      {"id": "b", "key": "CIQ-TC-2", "summary": "y"},
                  ]}, status=200)
    responses.add(responses.POST, f"{BASE}/testcases/search",
                  json={"total": 3, "startAt": 2, "maxResults": 2, "data": [
                      {"id": "c", "key": "CIQ-TC-3", "summary": "z"},
                  ]}, status=200)
    rows = qmetry_client.list_folder_cases(1500150, 10000, qm_creds, page_size=2)
    assert [r["key"] for r in rows] == ["CIQ-TC-1", "CIQ-TC-2", "CIQ-TC-3"]


@responses.activate
def test_list_folder_cases_empty(qm_creds):
    responses.add(responses.POST, f"{BASE}/testcases/search",
                  json={"total": 0, "startAt": 0, "maxResults": 50, "data": []}, status=200)
    assert qmetry_client.list_folder_cases(1500150, 10000, qm_creds) == []


@responses.activate
def test_list_folder_cases_respects_max_cap(qm_creds):
    responses.add(responses.POST, f"{BASE}/testcases/search",
                  json={"total": 999, "startAt": 0, "maxResults": 50,
                        "data": [{"id": f"i{n}", "key": f"CIQ-TC-{n}", "summary": "x"} for n in range(50)]},
                  status=200)
    rows = qmetry_client.list_folder_cases(1500150, 10000, qm_creds, page_size=50, max_cases=50)
    assert len(rows) == 50  # stops at the cap; doesn't request more
```

- [ ] **Step 2: Run — expect failure**

```bash
cd /home/ashoksand/workspace/qa-automation/py && source .venv/bin/activate
pytest tests/test_qmetry_client.py -v
```
Expected: AttributeError (`list_folder_cases` missing).

- [ ] **Step 3: Implement `list_folder_cases`**

Add to `py/ai_generator/qmetry_client.py` (after `linked_cases`):
```python
def list_folder_cases(folder_id: int, project_id: int, creds: QmetryCredentials,
                      *, include_child: bool = True,
                      page_size: int = 50, max_cases: int = 500) -> list[dict]:
    """List light-weight test-case rows in a QMetry folder.

    Paginates `POST /testcases/search` until `total` or `max_cases` reached.
    Returns dicts with keys: id, key, summary, is_automated.
    """
    base = creds.base_url
    start = 0
    rows: list[dict] = []
    while True:
        resp = _request(
            "POST",
            f"{base}/testcases/search?startAt={start}&maxResults={page_size}"
            "&fields=key,summary,id,isAutomated,customFields",
            creds,
            json_body={"filter": {
                "projectId": project_id,
                "folderId": folder_id,
                "withChild": include_child,
            }},
        )
        if not isinstance(resp, dict):
            break
        for raw in (resp.get("data") or []):
            if not isinstance(raw, dict):
                continue
            rows.append({
                "id": str(raw.get("id") or ""),
                "key": str(raw.get("key") or ""),
                "summary": str(raw.get("summary") or ""),
                "is_automated": bool(raw.get("isAutomated")),
            })
            if len(rows) >= max_cases:
                return rows
        total = int(resp.get("total") or 0)
        start += int(resp.get("maxResults") or page_size)
        if start >= total or not (resp.get("data") or []):
            break
    return rows
```

- [ ] **Step 4: Run — expect pass**

```bash
pytest tests/test_qmetry_client.py -v
```
Expected: all pass (existing + 4 new).

- [ ] **Step 5: Commit**

```bash
git add py/ai_generator/qmetry_client.py py/tests/test_qmetry_client.py
git commit -m "feat(ai-generator): list_folder_cases for QMetry folder enumeration"
```

---

### Task 2: `parse_ref` recognises folder URLs + `--folder` flag

**Files:**
- Modify: `py/ai_generator/parse_ref.py`
- Modify: `py/tests/test_parse_ref.py`

- [ ] **Step 1: Write failing tests**

Append to `py/tests/test_parse_ref.py`:
```python
def test_folder_url_extracts_folder_id():
    url = ("https://constructiviq.atlassian.net/jira/apps/x/y/Manage/TestCase"
           "?folderId=1500150&projectId=10000&projectKey=CIQ")
    r = parse_ref.parse(url)
    assert r.folder == "1500150"
    assert r.qmetry is None and r.jira is None


def test_to_flags_emits_folder_flag():
    r = parse_ref.ParsedRef(folder="1500150")
    assert r.to_flags() == "--folder 1500150"


def test_to_flags_combines_folder_with_other_refs():
    r = parse_ref.ParsedRef(jira="CIQ-11316", folder="1500150")
    # folder + jira allowed; order: jira, qmetry, folder
    assert r.to_flags() == "--jira CIQ-11316 --folder 1500150"


def test_is_empty_with_only_folder_is_false():
    assert not parse_ref.ParsedRef(folder="1500150").is_empty()
```

- [ ] **Step 2: Run — expect failure**

```bash
pytest tests/test_parse_ref.py -v
```
Expected: AttributeError (`folder` missing on `ParsedRef`).

- [ ] **Step 3: Extend `parse_ref`**

In `py/ai_generator/parse_ref.py`:

(a) Add the regex near the other URL forms:
```python
_FOLDER_URL = re.compile(r"folderId=(\d+)")
```

(b) Extend `ParsedRef`:
```python
@dataclass
class ParsedRef:
    jira: Optional[str] = None
    qmetry: Optional[str] = None
    folder: Optional[str] = None

    def is_empty(self) -> bool:
        return not self.jira and not self.qmetry and not self.folder

    def to_flags(self) -> str:
        parts = []
        if self.jira:
            parts.append(f"--jira {self.jira}")
        if self.qmetry:
            parts.append(f"--qmetry {self.qmetry}")
        if self.folder:
            parts.append(f"--folder {self.folder}")
        return " ".join(parts)

    def to_dict(self) -> dict:
        return asdict(self)
```

(c) Extend `parse()` (after the QMetry+Jira blocks, before `return ref`):
```python
    m = _FOLDER_URL.search(text)
    if m:
        ref.folder = m.group(1)
```

- [ ] **Step 4: Run — expect pass**

```bash
pytest tests/test_parse_ref.py -v
```
Expected: all pass.

- [ ] **Step 5: Commit**

```bash
git add py/ai_generator/parse_ref.py py/tests/test_parse_ref.py
git commit -m "feat(ai-generator): parse_ref recognises folder URLs (--folder flag)"
```

---

### Task 3: Two new templates (shared + per-case)

**Files:**
- Create: `py/ai_generator/templates/prompt_batch_common.md.j2`
- Create: `py/ai_generator/templates/prompt_batch_case.md.j2`

- [ ] **Step 1: Create shared template**

`py/ai_generator/templates/prompt_batch_common.md.j2`:
```jinja
# AI-Generation Common Pack — folder {{ folder_id }}

**Target env:** {{ env }} → `{{ env_url }}`
**Scope:** {{ scope }}

This file is the shared half of a batch generation: it carries the framework
conventions, the reuse-first method inventory, and the locator + dependency
rules. Each per-case `prompt.md` in this folder links here as
`../_common.md` — read this once, then process each per-case pack.

## Framework conventions

- Test class: `extends BaseTest` (pre-login screens) or `extends AuthenticatedBaseTest` (post-login).
- Page object: `extends BasePage`; use existing action verbs only (doClick, doInput, hover, dropdown, etc.).
- Annotate every `@Test` with `@FrameworkAnnotations(author, category, suites, environments)` and `@Test(priority, groups={"UITest"})`.
- Add a class-level `@TestGraph(...)` so the test joins the dependency graph (see per-case packs).
- Reuse existing methods listed below before creating new ones.

## Reuse First — Existing Framework Methods

The AI tool MUST scan this list before writing any new method. If a QMetry
step semantically matches an entry, call the existing method instead of
re-implementing.

{% for cls, methods in index_methods | groupby("class") %}
**{{ cls }}**
{% for m in methods -%}
- `{{ m.name }}({{ m.params }})` — logs: {{ m.log_messages | join("; ") }}
{% endfor %}
{% endfor %}

## Locator Strategy

**Prefer the configured test-id attribute first; fall back to XPath.**
The framework configures Playwright's test-id attribute via
`config.properties` → `testidattribute` (default `data-testid`), applied in
`PlaywrightManager` with `selectors().setTestIdAttribute(...)`. So:

1. **First choice — test id.** If the element exposes the configured test-id
   attribute (`data-testid` by default), locate it with
   `page.getByTestId("<value>")`. Most stable; survives markup/styling changes.
2. **Fallback — XPath.** Only when an element has no test id, use an XPath
   (or role/text) locator via the existing `BasePage` helpers (`doClick`,
   `doInput`, etc.), exactly as the existing page objects do.

Do not hardcode the literal `data-testid` string in Java — use
`getByTestId(...)` so the configurable attribute name is honoured.

### Capturing selectors

If a browser MCP (Playwright MCP / Chrome DevTools MCP) is configured in your
AI tool, navigate to `{{ env_url }}`, log in with the QA credentials
(`UI_AUTOMATION_USERNAME` / `UI_AUTOMATION_PASSWORD` env vars), reach the
feature under test, and inspect each element: record its `data-testid` if
present, otherwise derive a robust XPath. If no browser MCP is available,
leave `// LOCATOR: <element name>` stubs in the new page object (noting
"test-id preferred") and notify the developer to fill them via Playwright
codegen externally.

## Dependencies & setup (action vs verification)

If a test requires state from another test (a prerequisite), depend on that
test's **action/execution steps**, NEVER its verification:
- Put the prerequisite's **action flow** in a `@BeforeMethod` (reach the required
  state, e.g. log in, create a project). Do NOT use TestNG `dependsOnMethods` —
  it skips the test when the prerequisite's *assertion* fails, which is the
  coupling we reject.
- Keep all **assertions only inside `@Test`** methods, never in the setup path.

## Generation Instructions (shared)

For each per-case `prompt.md` in this folder:

1. Read the per-case pack and follow the steps + pre-filled metadata.
2. Confirm the proposed step → method mapping + `@TestGraph` edges with the
   developer (each per-case pack states the question — do NOT write code
   until the developer confirms).
3. Create `ui-automation/src/main/java/com/ciq/ui/automation/pageobjects/<Feature>Page.java` extending `BasePage`.
4. Create `ui-automation/src/test/java/com/ciq/ui/automation/testcases/<Feature>PageTest.java` extending the right base (per-case states which).
5. Add the class-level `@TestGraph` using the confirmed values from the per-case Graph-metadata section.
6. Add the test class to `ui-automation/testng.xml`.
7. Run `mvn -pl ui-automation test -Dtest=<Feature>PageTest`; if green, commit and `gh pr create`.
```

- [ ] **Step 2: Create per-case template**

`py/ai_generator/templates/prompt_batch_case.md.j2`:
```jinja
# AI-Generation Per-Case Pack — {{ case.case_id }}

**See [`_common.md`](../_common.md) for shared framework conventions, reuse
inventory, locator strategy, and the generation instructions. Read it once
per batch; this file only carries case-specific content.**

**Target env:** {{ env }} → `{{ env_url }}`
**Scope:** {{ scope }}

## QMetry Test Case

### {{ case.case_id }} — {{ case.summary }}
{% if case.precondition %}
**Precondition:** {{ case.precondition }}
{% endif %}
{% if case.postcondition %}
**Postcondition:** {{ case.postcondition }}
{% endif %}

| # | Action | Expected | Data |
|---|---|---|---|
{% for step in case.steps -%}
| {{ step.order }} | {{ step.action }} | {{ step.expected_result }} | {{ step.data }} |
{% endfor %}

## Pre-Computed Step Matches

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
_No duplication detected._
{% endif %}

## Graph metadata for @TestGraph

Pre-filled by the generator (verify these):
- **pageUnderTest:** {{ prefilled_page or "(unknown — set the page under test)" }}
- **requirementLinks:** {{ prefilled_requirements | join(", ") if prefilled_requirements else "(none)" }}

Ask the developer (suggest from the vocabulary; a new tag is fine and becomes
vocabulary once this test is committed):
- **Produces?** existing tags: {{ vocab.produces | join(", ") if vocab.produces else "(none yet)" }}
- **Consumes?** existing tags: {{ vocab.consumes | join(", ") if vocab.consumes else "(none yet)" }}
- **Depends On?** existing tests: {{ vocab.depends_on | join(", ") if vocab.depends_on else "(none yet)" }}
- **Extra Pages Touched?** existing pages: {{ vocab.pages | join(", ") if vocab.pages else "(none yet)" }}

## Confirm the mapping first

Before writing ANY code for this case, present to the developer your proposed:
- step → existing-method mapping, and
- `@TestGraph` edges (pageUnderTest, pagesTouched, produces, consumes).

Wait for their confirmation or correction. Their corrections win. Only after
they confirm should you generate the test class and page object.

## Generation reminder

Use the class-level `@TestGraph` from above; the test class extends
`{{ "AuthenticatedBaseTest" if requires_login else "BaseTest" }}`. Follow the
shared generation instructions in `../_common.md` for the rest.
```

- [ ] **Step 3: Commit (no tests yet; templates are exercised in Task 4)**

```bash
git add py/ai_generator/templates/prompt_batch_common.md.j2 py/ai_generator/templates/prompt_batch_case.md.j2
git commit -m "feat(ai-generator): batch templates split shared from per-case content"
```

---

### Task 4: `batch_generator.py` orchestrator

**Files:**
- Create: `py/ai_generator/batch_generator.py`
- Create: `py/tests/test_batch_generator.py`

- [ ] **Step 1: Write failing tests**

`py/tests/test_batch_generator.py`:
```python
import json
import responses
import pytest
from pathlib import Path
from ai_generator import batch_generator, config


@pytest.fixture
def qm_creds(monkeypatch, tmp_path):
    monkeypatch.setenv("HOME", str(tmp_path))
    (tmp_path / ".config" / "qmetry").mkdir(parents=True)
    (tmp_path / ".config" / "qmetry" / "api_key").write_text("k")
    (tmp_path / ".config" / "qmetry" / "base_url").write_text("https://qtm/v2")
    return config.load_qmetry_credentials()


def _seed_repo(tmp_path):
    """Minimal repo layout so framework_index/scope work."""
    po = tmp_path / "ui-automation/src/main/java/com/ciq/ui/automation/pageobjects"
    tc = tmp_path / "ui-automation/src/test/java/com/ciq/ui/automation/testcases"
    po.mkdir(parents=True); tc.mkdir(parents=True)
    return tmp_path


def _mock_list(folder_id, rows):
    responses.add(
        responses.POST, "https://qtm/v2/testcases/search",
        json={"total": len(rows), "startAt": 0, "maxResults": 50, "data": rows},
        status=200,
    )


def _mock_fetch_case(case_id, *, steps_total):
    """Mock fetch_case's 3 calls."""
    responses.add(responses.GET, f"https://qtm/v2/testcases/{case_id}",
                  json=[{"versionNo": 1, "isLatestVersion": True}], status=200)
    responses.add(responses.GET, f"https://qtm/v2/testcases/{case_id}/versions/1",
                  json={"data": {"id": case_id, "key": case_id, "summary": "sum"}}, status=200)
    steps = [{"seqNo": i+1, "stepDetails": f"do{i}", "expectedResult": "ok"}
             for i in range(steps_total)]
    responses.add(responses.POST,
                  f"https://qtm/v2/testcases/{case_id}/versions/1/teststeps/search",
                  json={"total": steps_total, "data": steps}, status=200)


@responses.activate
def test_skips_already_automated_and_stepless(qm_creds, tmp_path, monkeypatch):
    repo = _seed_repo(tmp_path)
    _mock_list(1500150, [
        {"id": "auto1", "key": "CIQ-TC-1", "isAutomated": True,  "summary": "auto"},
        {"id": "good1", "key": "CIQ-TC-2", "isAutomated": False, "summary": "good"},
        {"id": "empty1","key": "CIQ-TC-3", "isAutomated": False, "summary": "empty"},
    ])
    _mock_fetch_case("good1",  steps_total=2)
    _mock_fetch_case("empty1", steps_total=0)

    summary = batch_generator.batch_generate(
        folder_id=1500150, project_id=10000, creds=qm_creds,
        env="QA", env_url="https://qa.constructiviq.com",
        scope="framework", scope_path=None,
        requires_login=False, out_root=tmp_path / "out", repo_root=repo,
    )
    assert summary.counts == {"generated": 1, "no_steps": 1,
                              "already_automated": 1, "errors": 0}
    out = tmp_path / "out" / "folder-1500150"
    assert (out / "_common.md").exists()                      # shared, written once
    assert (out / "CIQ-TC-2" / "prompt.md").exists()           # generated case
    assert not (out / "CIQ-TC-1").exists()                     # auto -> skipped
    assert not (out / "CIQ-TC-3").exists()                     # stepless -> skipped
    sk = (out / "SKIPPED.md").read_text(encoding="utf-8")
    assert "CIQ-TC-1" in sk and "already automated" in sk
    assert "CIQ-TC-3" in sk and "no steps" in sk
    s = json.loads((out / "summary.json").read_text(encoding="utf-8"))
    assert s["counts"]["generated"] == 1


@responses.activate
def test_per_case_pack_references_common(qm_creds, tmp_path):
    repo = _seed_repo(tmp_path)
    _mock_list(1500150, [
        {"id": "g1", "key": "CIQ-TC-9", "isAutomated": False, "summary": "x"},
    ])
    _mock_fetch_case("g1", steps_total=1)
    batch_generator.batch_generate(
        folder_id=1500150, project_id=10000, creds=qm_creds,
        env="QA", env_url="https://qa.constructiviq.com",
        scope="framework", scope_path=None,
        requires_login=True, out_root=tmp_path / "out", repo_root=repo,
    )
    pack = (tmp_path / "out" / "folder-1500150" / "CIQ-TC-9" / "prompt.md").read_text(encoding="utf-8")
    assert "../_common.md" in pack            # link back
    assert "AuthenticatedBaseTest" in pack    # requires_login path
    assert "Confirm the mapping first" in pack


@responses.activate
def test_one_bad_case_does_not_abort_loop(qm_creds, tmp_path):
    repo = _seed_repo(tmp_path)
    _mock_list(1500150, [
        {"id": "ok",  "key": "CIQ-TC-1", "isAutomated": False, "summary": "ok"},
        {"id": "bad", "key": "CIQ-TC-2", "isAutomated": False, "summary": "bad"},
    ])
    _mock_fetch_case("ok", steps_total=1)
    # 'bad' GET versions returns 500 → _request raises → recorded as error
    responses.add(responses.GET, "https://qtm/v2/testcases/bad",
                  json={"e": "boom"}, status=500)
    summary = batch_generator.batch_generate(
        folder_id=1500150, project_id=10000, creds=qm_creds,
        env="QA", env_url="https://qa.constructiviq.com",
        scope="framework", scope_path=None,
        requires_login=False, out_root=tmp_path / "out", repo_root=repo,
    )
    assert summary.counts["generated"] == 1
    assert summary.counts["errors"] == 1
    sk = (tmp_path / "out" / "folder-1500150" / "SKIPPED.md").read_text(encoding="utf-8")
    assert "CIQ-TC-2" in sk and "error" in sk.lower()


@responses.activate
def test_all_skipped_returns_zero_generated(qm_creds, tmp_path):
    repo = _seed_repo(tmp_path)
    _mock_list(1500150, [
        {"id": "a", "key": "CIQ-TC-1", "isAutomated": True, "summary": "x"},
    ])
    summary = batch_generator.batch_generate(
        folder_id=1500150, project_id=10000, creds=qm_creds,
        env="QA", env_url="https://qa.constructiviq.com",
        scope="framework", scope_path=None,
        requires_login=False, out_root=tmp_path / "out", repo_root=repo,
    )
    assert summary.counts["generated"] == 0
```

- [ ] **Step 2: Run — expect failure**

```bash
pytest tests/test_batch_generator.py -v
```
Expected: ModuleNotFoundError.

- [ ] **Step 3: Implement `batch_generator.py`**

```python
"""Folder-level orchestrator: enumerate a QMetry folder, write one shared
`_common.md` and per-case `prompt.md` packs. Skip rules + summary per spec.
"""
from __future__ import annotations

import json
import re
from dataclasses import dataclass, field
from pathlib import Path
from typing import Optional

from jinja2 import Environment, FileSystemLoader, select_autoescape

from ai_generator import framework_index, refactor_planner, scope as scope_mod, vocab
from ai_generator import qmetry_client
from ai_generator.context_pack import TEMPLATES_DIR
from ai_generator.qmetry_client import QmetryCredentials


@dataclass
class BatchSummary:
    counts: dict = field(default_factory=lambda: {
        "generated": 0, "no_steps": 0, "already_automated": 0, "errors": 0,
    })
    out_dir: Path = Path(".")


_PAGE_RE = re.compile(r"([A-Z][A-Za-z]+Page)")


def _derive_page(summary: str) -> Optional[str]:
    m = _PAGE_RE.search(summary or "")
    return m.group(1) if m else None


def _env() -> Environment:
    return Environment(
        loader=FileSystemLoader(TEMPLATES_DIR),
        autoescape=select_autoescape([]),
        keep_trailing_newline=True,
    )


def _testcases_dir(repo_root: Path) -> Path:
    return repo_root / "ui-automation/src/test/java/com/ciq/ui/automation/testcases"


def batch_generate(*, folder_id: int, project_id: int, creds: QmetryCredentials,
                   env: str, env_url: str,
                   scope: Optional[str], scope_path: Optional[str],
                   requires_login: bool,
                   out_root: Path, repo_root: Path) -> BatchSummary:
    out_root = Path(out_root)
    repo_root = Path(repo_root)
    folder_out = out_root / f"folder-{folder_id}"
    folder_out.mkdir(parents=True, exist_ok=True)

    # Shared work — ONCE per batch.
    paths = scope_mod.resolve_scan_paths(scope, page=None, scope_path=scope_path,
                                         repo_root=repo_root)
    index = framework_index.build_index(paths)
    metas = framework_index.build_testgraph_index([_testcases_dir(repo_root)])
    vocabulary = vocab.derive_vocabulary(metas)

    jenv = _env()
    common = jenv.get_template("prompt_batch_common.md.j2").render(
        folder_id=folder_id, env=env, env_url=env_url,
        scope=(scope or "default"),
        index_methods=[m.to_dict() for m in index.methods],
    )
    (folder_out / "_common.md").write_text(common, encoding="utf-8")
    (folder_out / "framework-index.json").write_text(index.to_json(), encoding="utf-8")

    summary = BatchSummary(out_dir=folder_out)
    skipped: list[tuple[dict, str]] = []
    rows = qmetry_client.list_folder_cases(folder_id, project_id, creds)

    case_tmpl = jenv.get_template("prompt_batch_case.md.j2")
    for row in rows:
        if row.get("is_automated"):
            skipped.append((row, "already automated"))
            summary.counts["already_automated"] += 1
            continue
        try:
            case = qmetry_client.fetch_case(row["id"], creds)
            if not case.steps:
                skipped.append((row, "no steps"))
                summary.counts["no_steps"] += 1
                continue
            plan = refactor_planner.plan(case, index, touched_class=None)
            case_dir = folder_out / case.case_id
            case_dir.mkdir(parents=True, exist_ok=True)
            page = _derive_page(row.get("summary") or case.summary)
            rendered = case_tmpl.render(
                case=case, refactor_plan=plan,
                env=env, env_url=env_url, scope=(scope or "default"),
                requires_login=requires_login,
                vocab=vocabulary,
                prefilled_page=page,
                prefilled_requirements=[],
            )
            (case_dir / "prompt.md").write_text(rendered, encoding="utf-8")
            # Tiny QMetry-steps sidecar (mirrors single-case generate).
            steps_md = [f"# {case.case_id} — {case.summary}\n"]
            for s in case.steps:
                steps_md.append(f"{s.order}. **{s.action}** → _{s.expected_result}_")
            (case_dir / "qmetry-steps.md").write_text("\n".join(steps_md), encoding="utf-8")
            summary.counts["generated"] += 1
        except Exception as e:  # one bad case must not abort the loop
            skipped.append((row, f"error: {e.__class__.__name__}: {e}"))
            summary.counts["errors"] += 1

    # SKIPPED.md
    lines = ["# Skipped cases", ""]
    for row, reason in skipped:
        lines.append(f"- {row.get('key', '?')} — {reason}")
    (folder_out / "SKIPPED.md").write_text("\n".join(lines) + "\n", encoding="utf-8")

    # summary.json
    (folder_out / "summary.json").write_text(json.dumps({
        "folder_id": folder_id, "project_id": project_id,
        "counts": summary.counts,
        "skipped": [{"key": r.get("key"), "reason": reason} for r, reason in skipped],
    }, indent=2), encoding="utf-8")

    return summary
```

- [ ] **Step 4: Run — expect pass**

```bash
pytest tests/test_batch_generator.py -v
```
Expected: 4 passed.

- [ ] **Step 5: Commit**

```bash
git add py/ai_generator/batch_generator.py py/tests/test_batch_generator.py
git commit -m "feat(ai-generator): batch_generator orchestrator (shared common + per-case packs)"
```

---

### Task 5: `cli generate-folder` subcommand

**Files:**
- Modify: `py/ai_generator/cli.py`
- Modify: `py/tests/test_cli.py`

- [ ] **Step 1: Write failing tests**

Append to `py/tests/test_cli.py`:
```python
def test_generate_folder_requires_folder_flag(capsys):
    with pytest.raises(SystemExit):
        cli.main(["generate-folder"])


def test_generate_folder_exit_2_when_zero_generated(monkeypatch, tmp_path):
    # Patch batch_generate to return zero-generated summary
    from ai_generator import batch_generator
    def _fake(**kwargs):
        return batch_generator.BatchSummary(
            counts={"generated": 0, "no_steps": 0, "already_automated": 0, "errors": 0},
            out_dir=tmp_path,
        )
    monkeypatch.setattr(batch_generator, "batch_generate", _fake)
    # avoid hitting real credentials
    from ai_generator import config
    class _C:
        api_key = "k"; base_url = "https://x"
    monkeypatch.setattr(config, "load_qmetry_credentials", lambda: _C())
    rc = cli.main(["generate-folder", "--folder", "1500150", "--env", "qa",
                   "--out", str(tmp_path)])
    assert rc == 2


def test_generate_folder_exit_0_when_some_generated(monkeypatch, tmp_path):
    from ai_generator import batch_generator
    def _fake(**kwargs):
        return batch_generator.BatchSummary(
            counts={"generated": 3, "no_steps": 1, "already_automated": 0, "errors": 0},
            out_dir=tmp_path,
        )
    monkeypatch.setattr(batch_generator, "batch_generate", _fake)
    from ai_generator import config
    class _C:
        api_key = "k"; base_url = "https://x"
    monkeypatch.setattr(config, "load_qmetry_credentials", lambda: _C())
    rc = cli.main(["generate-folder", "--folder", "1500150", "--env", "qa",
                   "--out", str(tmp_path)])
    assert rc == 0
```

- [ ] **Step 2: Run — expect failure**

```bash
pytest tests/test_cli.py -k generate_folder -v
```
Expected: `argument cmd: invalid choice 'generate-folder'`.

- [ ] **Step 3: Add the subparser + dispatch**

In `py/ai_generator/cli.py` `_parser()`, after the `parse` subparser block (just before `return p`), add:
```python
    gf = sub.add_parser("generate-folder",
                        help="Generate per-case packs for every case in a QMetry folder")
    gf.add_argument("--folder", required=True, type=int,
                    help="QMetry folder id (e.g. 1500150)")
    gf.add_argument("--project-id", type=int, default=10000)
    gf.add_argument("--env", default=None,
                    choices=["DEMO", "QA", "PERF", "PROD", "demo", "qa", "perf", "prod"],
                    help="Override env; if omitted, read automation_dev_env")
    gf.add_argument("--scope", choices=["full", "framework", "scoped", "manual"], default=None)
    gf.add_argument("--scope-path", default=None)
    gf.add_argument("--login", action="store_true")
    gf.add_argument("--out", default=".ai-generator")
```

In `main()`, add the dispatch (right after the `parse` block, before `return 1`):
```python
    if args.cmd == "generate-folder":
        return _generate_folder(args)
```

Add the handler near the other private functions:
```python
def _generate_folder(args) -> int:
    env = (args.env or config.read_automation_dev_env())
    if not env:
        print("error: no env configured. Pass --env qa|demo|perf|prod, or set "
              "'automation_dev_env=<env>' in ui-automation/src/test/resources/Config/config.properties",
              file=sys.stderr)
        return 2
    env = env.upper()
    env_url = config.resolve_env_url(env)
    repo_root = Path(__file__).resolve().parents[2]
    if args.scope == "scoped" and not args.scope_path:
        print("error: scoped mode requires --scope-path", file=sys.stderr)
        return 2

    from ai_generator import batch_generator
    creds = config.load_qmetry_credentials()
    summary = batch_generator.batch_generate(
        folder_id=args.folder, project_id=args.project_id, creds=creds,
        env=env, env_url=env_url,
        scope=args.scope, scope_path=args.scope_path,
        requires_login=args.login,
        out_root=Path(args.out), repo_root=repo_root,
    )
    c = summary.counts
    print(f"Folder {args.folder} (project {args.project_id}):")
    print(f"  Generated:                {c['generated']}  ->  {summary.out_dir}")
    print(f"  Skipped (no steps):        {c['no_steps']}  (see SKIPPED.md)")
    print(f"  Skipped (already auto):    {c['already_automated']}")
    print(f"  Errors:                    {c['errors']}")
    print(f"Common pack: {summary.out_dir / '_common.md'} (written once)")
    return 0 if c["generated"] > 0 else 2
```

- [ ] **Step 4: Run — expect pass**

```bash
pytest tests/test_cli.py -v
```
Expected: all pass.

- [ ] **Step 5: Full suite check**

```bash
pytest -q
```
Expected: all green.

- [ ] **Step 6: Commit**

```bash
git add py/ai_generator/cli.py py/tests/test_cli.py
git commit -m "feat(ai-generator): cli generate-folder subcommand"
```

---

### Task 6: Trigger files — route folder ids to `generate-folder`

**Files:**
- Modify: `.claude/skills/qmetry-automation/SKILL.md`, `.cursor/rules/qmetry-automation.mdc`, `AGENTS.md`
- Modify: `py/tests/test_trigger_files.py`

- [ ] **Step 1: Add a failing sync assertion**

Append to `py/tests/test_trigger_files.py`:
```python
def test_all_three_route_folder_to_batch():
    for path in ALL_TRIGGER_FILES:
        text = path.read_text(encoding="utf-8")
        assert "generate-folder" in text, \
            f"{path.name} must route folder ids to generate-folder"
```

- [ ] **Step 2: Run — expect failure**

```bash
pytest tests/test_trigger_files.py -v
```
Expected: the new test fails.

- [ ] **Step 3: Add the routing block to each trigger file**

Append identical wording to each of the three files (near the parse step):

```markdown
**Folder URLs route to batch mode.** If `python -m ai_generator parse "<message>"`
prints `--folder <id>`, run:

```bash
python -m ai_generator generate-folder --folder <id>
```

It writes one shared `_common.md` and a per-case `prompt.md` for every
non-skipped case under `.ai-generator/folder-<id>/`. Walk the per-case
packs one at a time — each still has its **Confirm the mapping first**
gate. Cases marked `Automated?` or with zero steps are skipped (see
`SKIPPED.md`).
```

- [ ] **Step 4: Run — expect pass**

```bash
pytest tests/test_trigger_files.py -v
```
Expected: all pass.

- [ ] **Step 5: Commit**

```bash
git add .claude/skills/qmetry-automation/SKILL.md .cursor/rules/qmetry-automation.mdc AGENTS.md py/tests/test_trigger_files.py
git commit -m "docs(trigger-layer): route folder URLs to generate-folder"
```

---

### Task 7: README + handbook + end-to-end smoke

**Files:**
- Modify: `py/ai_generator/README.md`
- Modify: `docs/ai-generator-handbook.md`

- [ ] **Step 1: README — add `generate-folder` section**

Append to `py/ai_generator/README.md`:
```markdown
## Folder/batch generation

For a whole QMetry folder, one command writes a per-case pack for every
non-skipped case plus a shared `_common.md` carrying the heavy reuse
inventory and framework conventions (written once per batch):

```bash
python -m ai_generator generate-folder --folder 1500150 --env qa --scope framework
```

Output:
```
.ai-generator/folder-1500150/
  _common.md
  framework-index.json
  CIQ-TC-XXXX/prompt.md
  CIQ-TC-YYYY/prompt.md
  SKIPPED.md
  summary.json
```

Each per-case `prompt.md` links to `../_common.md`. Stepless cases and cases
where `Automated?` is `true` are skipped (recorded in `SKIPPED.md` +
`summary.json`). Exit code is `0` when at least one case was generated, `2`
otherwise.
```

- [ ] **Step 2: Handbook §5 — add `generate-folder` to CLI reference**

In `docs/ai-generator-handbook.md`, in §5 CLI reference, append after the
`impact` entry:
```markdown
### `generate-folder` — batch a whole QMetry folder

```bash
python -m ai_generator generate-folder --folder 1500150 \
  --project-id 10000 --env qa --scope framework --login \
  --out .ai-generator
```

Writes `.ai-generator/folder-<id>/_common.md` once (heavy content), then a
per-case `prompt.md` for every non-skipped case (stepless + already-automated
are skipped). Output includes `SKIPPED.md` and `summary.json`. Exit `0` if
any case generated, `2` if all skipped.
```

- [ ] **Step 3: Smoke**

```bash
cd /home/ashoksand/workspace/qa-automation && source py/.venv/bin/activate
PYTHONPATH=py python -m ai_generator generate-folder --folder 1500150 --env qa --scope framework
ls .ai-generator/folder-1500150 | head
```
Expected: the directory exists with `_common.md`, `SKIPPED.md`, `summary.json`, and per-case directories.

- [ ] **Step 4: Commit**

```bash
git add py/ai_generator/README.md docs/ai-generator-handbook.md
git commit -m "docs(ai-generator): document folder/batch generation"
```

---

## Self-Review

- **Spec coverage:** `list_folder_cases` (Task 1) ✓; `parse_ref` folder URL + `--folder` flag (Task 2) ✓; two batch templates (Task 3) ✓; `batch_generator` orchestrator with skip rules + summary + error handling (Task 4) ✓; `cli generate-folder` (Task 5) ✓; trigger-file routing + sync (Task 6) ✓; README + handbook + smoke (Task 7) ✓. The locked decision #6 (`_common.md` reflects this run's `--scope`) is honoured by Task 4 passing `scope` to the template + running scope.resolve_scan_paths.
- **Type consistency:** `list_folder_cases` returns dicts with keys `id, key, summary, is_automated` — Task 4 reads exactly those keys. `BatchSummary(counts, out_dir)` shape is consistent between Task 4 def and Task 5 caller. `parse_ref.ParsedRef.folder` matches between Task 2 def and Task 6 trigger files. Template variable names (`case`, `refactor_plan`, `env`, `env_url`, `scope`, `vocab`, `prefilled_page`, `prefilled_requirements`, `requires_login`, `index_methods`, `folder_id`) match between Task 3 templates and Task 4 render calls.
- **No placeholders:** every step has real code or exact commands.
