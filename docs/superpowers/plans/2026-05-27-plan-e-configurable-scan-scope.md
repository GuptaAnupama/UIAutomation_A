# Plan E — Configurable Scan Scope & Mapping Mode — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Make `generate`'s framework scan scope-selectable (`full` / `framework` / `scoped` / `manual`, default scoped-to-page) to cut tokens, and add a human confirm-mapping step (all modes) before code is written.

**Architecture:** A pure `scope.py` resolver maps a mode → the paths to scan; `framework_index` is widened to accept a `roots: list[Path]`; `generate` gains `--scope`/`--scope-path`; the prompt template gains a confirm-mapping block + a manual-mode branch. `impact` is unchanged in behaviour (it passes the framework dirs).

**Tech Stack:** Python 3.11 + pytest, Jinja2.

**Spec:** `docs/superpowers/specs/2026-05-27-configurable-scan-scope-design.md`

**Branch:** `poc-ai-automation-generator` (already checked out). **Python env:** `cd py && source .venv/bin/activate` before any `pytest`. Do NOT push.

---

## File Structure

**New:** `py/ai_generator/scope.py`, `py/tests/test_scope.py`
**Modified:** `py/ai_generator/framework_index.py` (root→roots), `py/ai_generator/cli.py` (`generate` flags + `_impact` caller), `py/ai_generator/context_pack.py` (+`scope` arg), `py/ai_generator/templates/prompt.md.j2` (confirm block + manual branch), the 3 trigger files, `py/ai_generator/README.md`. Tests updated: `test_framework_index.py`, `test_testgraph_index.py`, `test_context_pack.py`, `test_cli.py`, `test_trigger_files.py`.

---

### Task 1: `scope.py` resolver

**Files:**
- Create: `py/ai_generator/scope.py`
- Create: `py/tests/test_scope.py`

- [ ] **Step 1: Write the failing tests**

`py/tests/test_scope.py`:
```python
from pathlib import Path
import pytest
from ai_generator import scope

PO = "ui-automation/src/main/java/com/ciq/ui/automation/pageobjects"
TC = "ui-automation/src/test/java/com/ciq/ui/automation/testcases"


def _repo(tmp_path):
    (tmp_path / PO).mkdir(parents=True)
    (tmp_path / TC).mkdir(parents=True)
    (tmp_path / PO / "LoginPage.java").write_text("class LoginPage {}")
    (tmp_path / TC / "LoginPageTest.java").write_text("class LoginPageTest {}")
    return tmp_path


def test_manual_returns_empty(tmp_path):
    assert scope.resolve_scan_paths("manual", repo_root=_repo(tmp_path)) == []


def test_framework_returns_two_dirs(tmp_path):
    r = _repo(tmp_path)
    paths = scope.resolve_scan_paths("framework", repo_root=r)
    assert set(paths) == {r / PO, r / TC}


def test_full_returns_main_and_test_roots(tmp_path):
    r = _repo(tmp_path)
    paths = scope.resolve_scan_paths("full", repo_root=r)
    assert r / "ui-automation/src/main/java" in paths
    assert r / "ui-automation/src/test/java" in paths


def test_scoped_returns_given_path(tmp_path):
    r = _repo(tmp_path)
    paths = scope.resolve_scan_paths("scoped", scope_path=PO, repo_root=r)
    assert paths == [r / PO]


def test_scoped_without_path_raises(tmp_path):
    with pytest.raises(ValueError):
        scope.resolve_scan_paths("scoped", repo_root=_repo(tmp_path))


def test_scoped_nonexistent_path_raises(tmp_path):
    with pytest.raises(ValueError):
        scope.resolve_scan_paths("scoped", scope_path="nope/here", repo_root=_repo(tmp_path))


def test_default_with_page_returns_page_files(tmp_path):
    r = _repo(tmp_path)
    paths = scope.resolve_scan_paths(None, page="LoginPage", repo_root=r)
    assert set(paths) == {r / PO / "LoginPage.java", r / TC / "LoginPageTest.java"}


def test_default_without_page_falls_back_to_framework(tmp_path):
    r = _repo(tmp_path)
    paths = scope.resolve_scan_paths(None, repo_root=r)
    assert set(paths) == {r / PO, r / TC}
```

- [ ] **Step 2: Run — expect failure**

```bash
cd /home/ashoksand/workspace/qa-automation/py && source .venv/bin/activate
pytest tests/test_scope.py -v
```
Expected: ModuleNotFoundError (`scope`).

- [ ] **Step 3: Implement `scope.py`**

```python
"""Resolve a scan mode to the exact paths framework_index should scan.

Pure: only Path.exists() checks. Returns directories and/or files.
"""
from __future__ import annotations

from pathlib import Path
from typing import List, Optional

_UI = "ui-automation/src"
_PAGEOBJECTS = _UI + "/main/java/com/ciq/ui/automation/pageobjects"
_TESTCASES = _UI + "/test/java/com/ciq/ui/automation/testcases"


def _framework_dirs(repo_root: Path) -> List[Path]:
    return [repo_root / _PAGEOBJECTS, repo_root / _TESTCASES]


def resolve_scan_paths(mode: Optional[str], *, page: Optional[str] = None,
                       scope_path: Optional[str] = None,
                       repo_root) -> List[Path]:
    repo_root = Path(repo_root)

    if mode == "manual":
        return []
    if mode == "full":
        return [repo_root / _UI / "main/java", repo_root / _UI / "test/java"]
    if mode == "framework":
        return _framework_dirs(repo_root)
    if mode == "scoped":
        if not scope_path:
            raise ValueError("scoped mode requires --scope-path")
        p = Path(scope_path)
        if not p.is_absolute():
            p = repo_root / scope_path
        if not p.exists():
            raise ValueError(f"--scope-path does not exist: {p}")
        return [p]

    # default (mode is None): scope to the page-under-test's files, else framework
    if page:
        po = repo_root / _PAGEOBJECTS / f"{page}.java"
        tc = repo_root / _TESTCASES / f"{page}Test.java"
        hits = [p for p in (po, tc) if p.exists()]
        if hits:
            return hits
    return _framework_dirs(repo_root)
```

- [ ] **Step 4: Run — expect pass**

```bash
pytest tests/test_scope.py -v
```
Expected: 8 passed.

- [ ] **Step 5: Commit**

```bash
git add py/ai_generator/scope.py py/tests/test_scope.py
git commit -m "feat(ai-generator): add scope resolver (full/framework/scoped/manual + default-to-page)"
```

---

### Task 2: `framework_index` — accept `roots: list[Path]`

**Files:**
- Modify: `py/ai_generator/framework_index.py`
- Modify: `py/ai_generator/cli.py` (`_impact` caller)
- Modify: `py/tests/test_framework_index.py`, `py/tests/test_testgraph_index.py`

- [ ] **Step 1: Update the two existing directory tests to pass a list (failing first)**

In `py/tests/test_framework_index.py`, change the `build_index` call:
```python
def test_build_index_walks_directory(tmp_path, fixture_text):
    (tmp_path / "SamplePage.java").write_text(fixture_text("sample_pageobject.java"))

    index = framework_index.build_index([tmp_path])

    assert any(m.name == "clickLogin" for m in index.methods)
    serialized = index.to_dict()
    assert isinstance(serialized, dict)
    assert "methods" in serialized
```
Add a new test in the same file:
```python
def test_build_index_accepts_single_file_and_empty(tmp_path, fixture_text):
    f = tmp_path / "SamplePage.java"
    f.write_text(fixture_text("sample_pageobject.java"))

    by_file = framework_index.build_index([f])
    assert any(m.name == "clickLogin" for m in by_file.methods)

    empty = framework_index.build_index([])
    assert empty.methods == []
```
In `py/tests/test_testgraph_index.py`, change:
```python
def test_build_testgraph_index_walks_directory(tmp_path, fixture_text):
    (tmp_path / "SubmittalsPageTest.java").write_text(fixture_text("sample_testgraph.java"))
    metas = framework_index.build_testgraph_index([tmp_path])
    assert any(m.class_name == "SubmittalsPageTest" for m in metas)
```

- [ ] **Step 2: Run — expect failure**

```bash
pytest tests/test_framework_index.py tests/test_testgraph_index.py -v
```
Expected: failures — `build_index`/`build_testgraph_index` still expect a single `root` with `.rglob`, called with a list.

- [ ] **Step 3: Rewrite the two builders to iterate roots**

In `py/ai_generator/framework_index.py`, replace `build_index` (lines 96-104):
```python
def _iter_java(roots) -> "list[Path]":
    out: list[Path] = []
    for r in roots:
        r = Path(r)
        if r.is_dir():
            out.extend(sorted(r.rglob("*.java")))
        elif r.is_file() and r.suffix == ".java":
            out.append(r)
    return out


def build_index(roots) -> MethodIndex:
    index = MethodIndex()
    for java_file in _iter_java(roots):
        try:
            index.methods.extend(parse_java_file(java_file))
        except Exception:
            continue
    return index
```
And replace `build_testgraph_index` (lines 169-176):
```python
def build_testgraph_index(roots) -> List["TestGraphMeta"]:
    metas: list[TestGraphMeta] = []
    for java_file in _iter_java(roots):
        try:
            metas.extend(parse_testgraph_file(java_file))
        except Exception:
            continue
    return metas
```
(`Path` is already imported at the top of `framework_index.py`.)

- [ ] **Step 4: Update the `_impact` caller in `cli.py`**

In `py/ai_generator/cli.py`, `_impact` (line ~69), change:
```python
    metas = framework_index.build_testgraph_index(scan_dir)
```
to:
```python
    metas = framework_index.build_testgraph_index([scan_dir])
```

- [ ] **Step 5: Run — expect pass (incl. existing cli/testgraph/impact tests)**

```bash
pytest tests/test_framework_index.py tests/test_testgraph_index.py tests/test_cli.py -v
```
Expected: all pass (the `impact` cli tests still work via the `[scan_dir]` list).

- [ ] **Step 6: Commit**

```bash
git add py/ai_generator/framework_index.py py/ai_generator/cli.py \
        py/tests/test_framework_index.py py/tests/test_testgraph_index.py
git commit -m "refactor(ai-generator): framework_index scans a list of roots (dirs or files)"
```

---

### Task 3: `generate` gains `--scope` / `--scope-path` + page derivation

**Files:**
- Modify: `py/ai_generator/cli.py`
- Modify: `py/tests/test_cli.py`

- [ ] **Step 1: Write failing tests**

Append to `py/tests/test_cli.py`:
```python
def test_derive_page_from_touched_class():
    assert cli._derive_page_name("ProjectPageTest", None, []) == "ProjectPage"


def test_derive_page_from_component():
    assert cli._derive_page_name(None, "LoginPage", []) == "LoginPage"


def test_derive_page_from_qmetry_summary():
    from ai_generator.qmetry_client import QmetryCase
    cases = [QmetryCase(case_id="TC-1", summary="Verify the DashboardPage filters", steps=[])]
    assert cli._derive_page_name(None, None, cases) == "DashboardPage"


def test_derive_page_returns_none_when_unknown():
    assert cli._derive_page_name(None, None, []) is None


def test_generate_scoped_without_path_exits_nonzero(tmp_path, monkeypatch):
    monkeypatch.setenv("HOME", str(tmp_path))  # no creds -> but scope check happens first
    rc = cli.main(["generate", "--qmetry", "TC-1", "--scope", "scoped"])
    assert rc != 0
```

- [ ] **Step 2: Run — expect failure**

```bash
pytest tests/test_cli.py -v
```
Expected: `_derive_page_name` missing; scoped-without-path test fails.

- [ ] **Step 3: Add the args, page derivation, and scope wiring**

In `py/ai_generator/cli.py` `_parser()`, in the `generate` subparser block, add:
```python
    g.add_argument("--scope", choices=["full", "framework", "scoped", "manual"], default=None)
    g.add_argument("--scope-path", default=None, help="Path to scan when --scope scoped")
```

Add this helper near the other module functions:
```python
import re as _re
from ai_generator import scope as scope_mod


def _derive_page_name(touched_class, component, qmetry_cases):
    if touched_class:
        return touched_class[:-4] if touched_class.endswith("Test") else touched_class
    if component:
        return component
    for c in qmetry_cases:
        m = _re.search(r"([A-Z][A-Za-z]+Page)", c.summary or "")
        if m:
            return m.group(1)
    return None
```

In `_generate`, replace the index-build block (lines 112-114):
```python
    idx = framework_index.build_index(
        repo_root / "ui-automation/src/main/java/com/ciq/ui/automation/pageobjects"
    )
```
with:
```python
    page = _derive_page_name(args.touched_class, getattr(args, "component", None), qmetry_cases)
    try:
        scan_paths = scope_mod.resolve_scan_paths(
            args.scope, page=page, scope_path=args.scope_path, repo_root=repo_root)
    except ValueError as e:
        print(f"error: {e}", file=sys.stderr)
        return 2
    effective_scope = args.scope or ("scoped-to-page:" + page if page else "framework")
    print(f"Scope: {effective_scope} -> {len(scan_paths)} path(s)")
    idx = framework_index.build_index(scan_paths)
```
Then in the `write_pack(...)` call, add the scope argument:
```python
        requires_login=args.login,
        scope=(args.scope or "default"),
    )
```
(`generate` has no `--component` today; `getattr(..., "component", None)` keeps it None-safe.)

- [ ] **Step 4: Run — expect pass**

```bash
pytest tests/test_cli.py -v
```
Expected: all pass. (The `write_pack` `scope=` kwarg is added in Task 4; until then `test_cli`'s generate tests that actually write a pack would fail — so run only the new unit tests now: `pytest tests/test_cli.py -k "derive_page or scoped_without_path" -v` → these 5 pass. The full-pack generate tests are exercised after Task 4.)

- [ ] **Step 5: Commit**

```bash
git add py/ai_generator/cli.py py/tests/test_cli.py
git commit -m "feat(ai-generator): generate --scope/--scope-path + page derivation"
```

---

### Task 4: `context_pack` `scope` arg + prompt manual/confirm blocks

**Files:**
- Modify: `py/ai_generator/context_pack.py`
- Modify: `py/ai_generator/templates/prompt.md.j2`
- Modify: `py/tests/test_context_pack.py`

- [ ] **Step 1: Write failing tests**

Append to `py/tests/test_context_pack.py`:
```python
def test_manual_scope_omits_inventory_and_adds_manual_block(tmp_path):
    from ai_generator.qmetry_client import QmetryCase, QmetryStep
    from ai_generator.framework_index import MethodIndex
    from ai_generator.refactor_planner import RefactorPlan
    cases = [QmetryCase(case_id="TC-1", summary="x",
                        steps=[QmetryStep(order=1, action="do", expected_result="ok")])]
    out_dir = context_pack.write_pack(
        out_root=tmp_path, key="TC-1", env="QA",
        env_url="https://qa.constructiviq.com",
        jira_story=None, qmetry_cases=cases,
        index=MethodIndex(), refactor_plan=RefactorPlan(),
        requires_login=False, scope="manual",
    )
    prompt = (out_dir / "prompt.md").read_text(encoding="utf-8")
    assert "**Scope:** manual" in prompt
    assert "ask the developer" in prompt.lower()
    assert "Reuse First" not in prompt  # inventory section suppressed in manual mode


def test_confirm_mapping_block_present_in_all_modes(tmp_path):
    from ai_generator.qmetry_client import QmetryCase
    from ai_generator.framework_index import MethodIndex
    from ai_generator.refactor_planner import RefactorPlan
    out_dir = context_pack.write_pack(
        out_root=tmp_path, key="TC-1", env="QA",
        env_url="https://qa.constructiviq.com",
        jira_story=None, qmetry_cases=[QmetryCase(case_id="TC-1", summary="x", steps=[])],
        index=MethodIndex(), refactor_plan=RefactorPlan(),
        requires_login=False, scope="framework",
    )
    prompt = (out_dir / "prompt.md").read_text(encoding="utf-8")
    assert "Confirm the mapping" in prompt
```

- [ ] **Step 2: Run — expect failure**

```bash
pytest tests/test_context_pack.py -v
```
Expected: `write_pack()` got an unexpected keyword `scope`.

- [ ] **Step 3: Add `scope` to `write_pack` and pass it to the template**

In `py/ai_generator/context_pack.py`, change the signature (line 25-30) to add `scope`:
```python
def write_pack(*, out_root: Path, key: str, env: str, env_url: str,
               jira_story: Optional[JiraStory],
               qmetry_cases: List[QmetryCase],
               index: MethodIndex,
               refactor_plan: RefactorPlan,
               requires_login: bool,
               scope: str = "default") -> Path:
```
And add `scope=scope,` to the `.render(...)` call (after `requires_login=requires_login,`).

- [ ] **Step 4: Update `prompt.md.j2`**

Add the scope line under the title (after the `**Target env:**` line):
```jinja
**Scope:** {{ scope }}
```

Wrap the existing "Reuse First" + "Pre-Computed Step Matches" sections so they only render in non-manual modes, and add a manual block. Replace from `## Reuse First` through the end of the `## Pre-Computed Step Matches` block with:
```jinja
{% if scope == "manual" %}
## Manual Mapping (no scan performed)

No framework scan was done (manual scope). Ask the developer which existing
`BasePage` / page-object methods map to each QMetry step, build the mapping
together, then confirm it (see "Confirm the mapping first" below) before coding.
{% else %}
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
{% endif %}
```

Add a confirm-mapping block immediately before `## Generation Instructions`:
```jinja
## Confirm the mapping first

Before writing ANY code, present to the developer your proposed:
- step → existing-method mapping, and
- `@TestGraph` edges (pageUnderTest, pagesTouched, produces, consumes).

Wait for their confirmation or correction. Their corrections win. Only after
they confirm should you generate the test class and page object.
```

- [ ] **Step 5: Run — expect pass**

```bash
pytest tests/test_context_pack.py -v
```
Expected: all pass (incl. the earlier grouped-methods + @TestGraph assertions).

- [ ] **Step 6: Commit**

```bash
git add py/ai_generator/context_pack.py py/ai_generator/templates/prompt.md.j2 py/tests/test_context_pack.py
git commit -m "feat(ai-generator): scope-aware pack (manual block + confirm-mapping in all modes)"
```

---

### Task 5: Trigger files — ask scope + confirm mapping

**Files:**
- Modify: `.claude/skills/qmetry-automation/SKILL.md`, `.cursor/rules/qmetry-automation.mdc`, `AGENTS.md`
- Modify: `py/tests/test_trigger_files.py`

- [ ] **Step 1: Add a failing sync assertion**

Append to `py/tests/test_trigger_files.py`:
```python
def test_all_three_mention_scope_and_confirm_mapping():
    for path in ALL_TRIGGER_FILES:
        text = path.read_text(encoding="utf-8")
        assert "--scope" in text, f"{path.name} must mention --scope"
        assert "confirm" in text.lower(), f"{path.name} must mention the confirm-mapping step"
```

- [ ] **Step 2: Run — expect failure**

```bash
pytest tests/test_trigger_files.py -v
```
Expected: the new test fails (files don't mention `--scope`/confirm yet).

- [ ] **Step 3: Add the two steps to each trigger file**

In EACH of the three files, add this block to the workflow (e.g. right after the "run the CLI" step). Use the same text in all three so the sync test passes:
```markdown
**Before running the CLI — ask the scope.** Ask the developer which scan scope to use:
`full` / `framework` / `scoped <path>` / `manual` (default: scoped-to-page). Narrower
scopes mean smaller packs and fewer tokens — prefer the default unless the developer
needs wider reuse. Then run the CLI with `--scope <mode>` (and `--scope-path` if scoped).

**Before writing code — confirm the mapping.** Present the proposed step→method mapping
and `@TestGraph` edges (pageUnderTest, pagesTouched, produces, consumes) to the developer
and wait for their confirm/correction. Their corrections win.
```

- [ ] **Step 4: Run — expect pass**

```bash
pytest tests/test_trigger_files.py -v
```
Expected: 7 passed.

- [ ] **Step 5: Commit**

```bash
git add .claude/skills/qmetry-automation/SKILL.md .cursor/rules/qmetry-automation.mdc AGENTS.md py/tests/test_trigger_files.py
git commit -m "docs(trigger-layer): ask scope + confirm mapping steps"
```

---

### Task 6: README

**Files:**
- Modify: `py/ai_generator/README.md`

- [ ] **Step 1: Append a Scope modes section**

Append to `py/ai_generator/README.md`:
```markdown
## Scan scope (token control)

`generate` only scans as much of the framework as you ask, so the context pack
stays small. Pick a mode with `--scope`:

| `--scope` | Scans | When |
|---|---|---|
| (omitted) | the page-under-test's files, else framework dirs | default — token-frugal |
| `framework` | `pageobjects/` + `testcases/` | full reuse within the framework |
| `scoped` | the `--scope-path` you give | a specific package/folder/file |
| `full` | all of `main/java` + `test/java` | rare; biggest pack |
| `manual` | nothing | you map steps to methods by hand (the AI asks you) |

```bash
python -m ai_generator generate --qmetry TC-1234 --scope framework
python -m ai_generator generate --qmetry TC-1234 --scope scoped --scope-path ui-automation/src/main/java/com/ciq/ui/automation/pageobjects
python -m ai_generator generate --qmetry TC-1234 --scope manual
```

In every mode the AI tool confirms the proposed step→method mapping with you before writing code.
```

- [ ] **Step 2: Commit**

```bash
git add py/ai_generator/README.md
git commit -m "docs(ai-generator): document scan scope modes"
```

---

## Self-Review

- **Spec coverage:** scope.py resolver (Task 1) ✓; framework_index roots + impact caller (Task 2) ✓; `generate --scope/--scope-path` + default page derivation + scope print (Task 3) ✓; context_pack `scope` + manual block + confirm block (Task 4) ✓; trigger files ask-scope + confirm + sync test (Task 5) ✓; README (Task 6) ✓. Decision #5 (impact unaffected) honoured — `_impact` only changes its call to pass `[scan_dir]`, behaviour identical.
- **Type consistency:** `resolve_scan_paths(mode, *, page, scope_path, repo_root)` signature matches the Task 3 caller; `build_index(roots)` / `build_testgraph_index(roots)` match callers in Task 2/3 and `_impact`; `write_pack(..., scope=...)` matches the Task 3 caller and Task 4 definition; `_derive_page_name(touched_class, component, qmetry_cases)` matches its tests and caller.
- **No placeholders:** every step has real code/commands.
- **Ordering note:** Task 3's full-pack cli tests depend on Task 4's `scope=` kwarg — Step 4 of Task 3 calls out running only the new unit tests until Task 4 lands; the full suite is green after Task 4.
