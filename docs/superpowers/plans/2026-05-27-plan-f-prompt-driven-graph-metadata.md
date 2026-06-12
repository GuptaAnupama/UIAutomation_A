# Plan F — Prompt-Driven Graph Metadata + Auto-Derived Vocabulary — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Pre-fill `pageUnderTest`/`requirementLinks` in the pack and ask the developer for `produces`/`consumes`/`dependsOn`/extra `pagesTouched` as follow-ups, suggesting from a vocabulary auto-derived from existing `@TestGraph` annotations — no QMetry custom fields, no vocab file.

**Architecture:** New pure `vocab.py` derives a `Vocabulary` from `TestGraphMeta` list. `generate` derives it by scanning the whole `testcases/` dir (independent of `--scope`), pre-fills page + requirement, and passes both into the pack. `prompt.md.j2` renders a "Graph metadata for @TestGraph" section (pre-filled values + vocabulary-suggested follow-ups); the existing Plan E confirm-mapping gate persists the answers into `@TestGraph`.

**Tech Stack:** Python 3.11 + pytest, Jinja2.

**Spec:** `docs/superpowers/specs/2026-05-27-prompt-driven-graph-metadata-design.md`

**Branch:** `poc-ai-automation-generator` (already checked out). **Python env:** `cd py && source .venv/bin/activate` before pytest. Do NOT push.

---

## File Structure

**New:** `py/ai_generator/vocab.py`, `py/tests/test_vocab.py`
**Modified:** `py/ai_generator/cli.py` (derive vocab + pre-fill requirement + pass to pack), `py/ai_generator/context_pack.py` (new args), `py/ai_generator/templates/prompt.md.j2` (Graph-metadata section), the 3 trigger files, `py/ai_generator/README.md`. Tests updated: `test_context_pack.py`, `test_cli.py`, `test_trigger_files.py`.

---

### Task 1: `vocab.py` — derive vocabulary from `@TestGraph`

**Files:**
- Create: `py/ai_generator/vocab.py`
- Create: `py/tests/test_vocab.py`

- [ ] **Step 1: Write the failing tests**

`py/tests/test_vocab.py`:
```python
from ai_generator.framework_index import TestGraphMeta
from ai_generator import vocab


def test_derive_unions_dedups_and_sorts():
    metas = [
        TestGraphMeta(file="P.java", class_name="ProjectPageTest",
                      page_under_test="ProjectPage", pages_touched=["LoginPage", "ProjectPage"],
                      produces=["project"]),
        TestGraphMeta(file="S.java", class_name="SubmittalsPageTest",
                      page_under_test="SubmittalsPage",
                      pages_touched=["LoginPage", "SubmittalsPage"],
                      produces=["submittal"], consumes=["project"],
                      depends_on=["ProjectPageTest"]),
    ]
    v = vocab.derive_vocabulary(metas)
    assert v.pages == ["LoginPage", "ProjectPage", "SubmittalsPage"]
    assert v.produces == ["project", "submittal"]
    assert v.consumes == ["project"]
    assert v.depends_on == ["ProjectPageTest"]
    assert v.to_dict()["pages"] == ["LoginPage", "ProjectPage", "SubmittalsPage"]


def test_derive_empty():
    v = vocab.derive_vocabulary([])
    assert v.pages == [] and v.produces == [] and v.consumes == [] and v.depends_on == []
```

- [ ] **Step 2: Run — expect failure**

```bash
cd /home/ashoksand/workspace/qa-automation/py && source .venv/bin/activate
pytest tests/test_vocab.py -v
```
Expected: ModuleNotFoundError (`vocab`).

- [ ] **Step 3: Implement `vocab.py`**

```python
"""Derive a suggestion vocabulary from existing @TestGraph annotations.

Pure: operates on TestGraphMeta objects (from framework_index). The set of
values already in use across the suite IS the vocabulary — no separate file.
"""
from __future__ import annotations

from dataclasses import dataclass, field
from typing import List

from ai_generator.framework_index import TestGraphMeta


@dataclass
class Vocabulary:
    pages: List[str] = field(default_factory=list)
    produces: List[str] = field(default_factory=list)
    consumes: List[str] = field(default_factory=list)
    depends_on: List[str] = field(default_factory=list)

    def to_dict(self) -> dict:
        return {
            "pages": self.pages, "produces": self.produces,
            "consumes": self.consumes, "depends_on": self.depends_on,
        }


def derive_vocabulary(metas: List[TestGraphMeta]) -> Vocabulary:
    pages, produces, consumes, depends = set(), set(), set(), set()
    for m in metas:
        if m.page_under_test:
            pages.add(m.page_under_test)
        pages.update(m.pages_touched)
        produces.update(m.produces)
        consumes.update(m.consumes)
        depends.update(m.depends_on)
    return Vocabulary(
        pages=sorted(pages), produces=sorted(produces),
        consumes=sorted(consumes), depends_on=sorted(depends),
    )
```

- [ ] **Step 4: Run — expect pass**

```bash
pytest tests/test_vocab.py -v
```
Expected: 2 passed.

- [ ] **Step 5: Commit**

```bash
git add py/ai_generator/vocab.py py/tests/test_vocab.py
git commit -m "feat(ai-generator): derive @TestGraph vocabulary from existing annotations"
```

---

### Task 2: `generate` pre-fills requirement + derives & passes vocabulary

**Files:**
- Modify: `py/ai_generator/cli.py`
- Modify: `py/tests/test_cli.py`

- [ ] **Step 1: Write a failing test for the requirement pre-fill helper**

Append to `py/tests/test_cli.py`:
```python
def test_requirement_links_from_jira():
    assert cli._requirement_links("CIQ-11316") == ["CIQ-11316"]


def test_requirement_links_empty_without_jira():
    assert cli._requirement_links(None) == []
```

- [ ] **Step 2: Run — expect failure**

```bash
pytest tests/test_cli.py -k requirement_links -v
```
Expected: `AttributeError: module 'ai_generator.cli' has no attribute '_requirement_links'`.

- [ ] **Step 3: Add the helper, vocab derivation, and pass-through**

In `py/ai_generator/cli.py`, add the import near the other `from ai_generator import ...` lines:
```python
from ai_generator import vocab as vocab_mod
```

Add the helper next to `_derive_page_name`:
```python
def _requirement_links(jira):
    return [jira] if jira else []
```

In `_generate`, right after `idx = framework_index.build_index(scan_paths)` (line ~143), add:
```python
    vocab_metas = framework_index.build_testgraph_index([TESTCASES_DIR])
    vocabulary = vocab_mod.derive_vocabulary(vocab_metas)
    prefilled_requirements = _requirement_links(args.jira)
```

Then in the `context_pack.write_pack(...)` call, add three kwargs (after `scope=(args.scope or "default"),`):
```python
        prefilled_page=page,
        prefilled_requirements=prefilled_requirements,
        vocab=vocabulary,
    )
```
(`TESTCASES_DIR` already exists at module level; `page` is already computed above.)

- [ ] **Step 4: Run — expect pass**

```bash
pytest tests/test_cli.py -k requirement_links -v
```
Expected: 2 passed. (Full `test_cli.py` run waits until Task 3 adds the `write_pack` kwargs; until then the full-pack generate path would error on unknown kwargs — that's why Task 3 follows immediately.)

- [ ] **Step 5: Commit**

```bash
git add py/ai_generator/cli.py py/tests/test_cli.py
git commit -m "feat(ai-generator): generate derives vocabulary + pre-fills requirementLinks"
```

---

### Task 3: `context_pack` + template — Graph-metadata section

**Files:**
- Modify: `py/ai_generator/context_pack.py`
- Modify: `py/ai_generator/templates/prompt.md.j2`
- Modify: `py/tests/test_context_pack.py`

- [ ] **Step 1: Write failing tests**

Append to `py/tests/test_context_pack.py`:
```python
def test_graph_metadata_section_renders_prefill_and_vocab(tmp_path):
    from ai_generator.qmetry_client import QmetryCase
    from ai_generator.framework_index import MethodIndex
    from ai_generator.refactor_planner import RefactorPlan
    from ai_generator.vocab import Vocabulary
    out_dir = context_pack.write_pack(
        out_root=tmp_path, key="TC-1", env="QA",
        env_url="https://qa.constructiviq.com",
        jira_story=None, qmetry_cases=[QmetryCase(case_id="TC-1", summary="x", steps=[])],
        index=MethodIndex(), refactor_plan=RefactorPlan(),
        requires_login=False, scope="framework",
        prefilled_page="DashboardPage",
        prefilled_requirements=["CIQ-3370"],
        vocab=Vocabulary(pages=["LoginPage"], produces=["project"],
                         consumes=["project"], depends_on=[]),
    )
    prompt = (out_dir / "prompt.md").read_text(encoding="utf-8")
    assert "Graph metadata for @TestGraph" in prompt
    assert "DashboardPage" in prompt           # pre-filled page
    assert "CIQ-3370" in prompt                # pre-filled requirement
    assert "Produces?" in prompt and "Consumes?" in prompt
    assert "project" in prompt                 # vocab suggestion


def test_graph_metadata_renders_with_empty_vocab(tmp_path):
    from ai_generator.qmetry_client import QmetryCase
    from ai_generator.framework_index import MethodIndex
    from ai_generator.refactor_planner import RefactorPlan
    out_dir = context_pack.write_pack(
        out_root=tmp_path, key="TC-1", env="QA",
        env_url="https://qa.constructiviq.com",
        jira_story=None, qmetry_cases=[QmetryCase(case_id="TC-1", summary="x", steps=[])],
        index=MethodIndex(), refactor_plan=RefactorPlan(),
        requires_login=False, scope="manual",
    )
    prompt = (out_dir / "prompt.md").read_text(encoding="utf-8")
    assert "Produces?" in prompt
    assert "(none yet)" in prompt              # empty vocab still asks
```

- [ ] **Step 2: Run — expect failure**

```bash
pytest tests/test_context_pack.py -v
```
Expected: `write_pack() got an unexpected keyword 'prefilled_page'`.

- [ ] **Step 3: Add the new args to `write_pack`**

In `py/ai_generator/context_pack.py`, extend the signature (after `scope: str = "default"`):
```python
def write_pack(*, out_root: Path, key: str, env: str, env_url: str,
               jira_story: Optional[JiraStory],
               qmetry_cases: List[QmetryCase],
               index: MethodIndex,
               refactor_plan: RefactorPlan,
               requires_login: bool,
               scope: str = "default",
               prefilled_page: Optional[str] = None,
               prefilled_requirements: Optional[List[str]] = None,
               vocab=None) -> Path:
```
At the top of the function body (before `j = _env()`), add:
```python
    from ai_generator.vocab import Vocabulary
    if vocab is None:
        vocab = Vocabulary()
    if prefilled_requirements is None:
        prefilled_requirements = []
```
And add these to the `.render(...)` call (after `scope=scope,`):
```python
        prefilled_page=prefilled_page,
        prefilled_requirements=prefilled_requirements,
        vocab=vocab,
    )
```

- [ ] **Step 4: Add the Graph-metadata section to `prompt.md.j2`**

Insert this block immediately **before** the `## Confirm the mapping first` line:
```jinja
## Graph metadata for @TestGraph

Pre-filled by the generator (verify these):
- **pageUnderTest:** {{ prefilled_page or "(unknown — set the page under test)" }}
- **requirementLinks:** {{ prefilled_requirements }}

Ask the developer (suggest from the vocabulary below; a new tag is fine and
becomes vocabulary once this test is committed):
- **Produces?** existing tags: {{ vocab.produces | join(", ") if vocab.produces else "(none yet)" }}
- **Consumes?** existing tags: {{ vocab.consumes | join(", ") if vocab.consumes else "(none yet)" }}
- **Depends On?** existing tests: {{ vocab.depends_on | join(", ") if vocab.depends_on else "(none yet)" }}
- **Extra Pages Touched?** existing pages: {{ vocab.pages | join(", ") if vocab.pages else "(none yet)" }}

```

Then simplify Generation Instructions step 3 (lines 147-151) to:
```jinja
3. Add the **class-level `@TestGraph`** using the confirmed values from the
   "Graph metadata for @TestGraph" section above (pageUnderTest, pagesTouched,
   produces, consumes, requirementLinks; leave dependsOn empty unless this test
   invokes another test's flow).
```

- [ ] **Step 5: Run — expect pass**

```bash
pytest tests/test_context_pack.py -v
```
Expected: all pass (incl. the earlier @TestGraph + grouped-method assertions).

- [ ] **Step 6: Full suite check**

```bash
pytest -q
```
Expected: all green (Task 2's full-pack cli path now works with the new kwargs).

- [ ] **Step 7: Commit**

```bash
git add py/ai_generator/context_pack.py py/ai_generator/templates/prompt.md.j2 py/tests/test_context_pack.py
git commit -m "feat(ai-generator): pack renders Graph-metadata section (pre-fill + vocab follow-ups)"
```

---

### Task 4: Trigger files — graph follow-up in the confirm step

**Files:**
- Modify: `.claude/skills/qmetry-automation/SKILL.md`, `.cursor/rules/qmetry-automation.mdc`, `AGENTS.md`
- Modify: `py/tests/test_trigger_files.py`

- [ ] **Step 1: Add a failing sync assertion**

Append to `py/tests/test_trigger_files.py`:
```python
def test_all_three_mention_graph_followups():
    for path in ALL_TRIGGER_FILES:
        text = path.read_text(encoding="utf-8")
        assert "Produces" in text, f"{path.name} must mention the graph follow-ups (Produces/Consumes/...)"
```

- [ ] **Step 2: Run — expect failure**

```bash
pytest tests/test_trigger_files.py -v
```
Expected: the new test fails (files don't mention "Produces" yet).

- [ ] **Step 3: Extend the confirm step in each trigger file**

In EACH of the three files, add this sentence to the confirm-mapping step (identical text in all three so the sync test passes):
```markdown
Also ask the developer the graph-metadata follow-ups — **Produces / Consumes /
Depends On / extra Pages Touched** — suggesting from the vocabulary listed in the
pack (a new tag is fine). Write the confirmed values into the class-level `@TestGraph`.
```

- [ ] **Step 4: Run — expect pass**

```bash
pytest tests/test_trigger_files.py -v
```
Expected: all pass (existing + new).

- [ ] **Step 5: Commit**

```bash
git add .claude/skills/qmetry-automation/SKILL.md .cursor/rules/qmetry-automation.mdc AGENTS.md py/tests/test_trigger_files.py
git commit -m "docs(trigger-layer): ask graph-metadata follow-ups from vocabulary"
```

---

### Task 5: README note

**Files:**
- Modify: `py/ai_generator/README.md`

- [ ] **Step 1: Append a section**

Append to `py/ai_generator/README.md`:
```markdown
## Graph metadata — prompted, not stored in QMetry

The dependency-graph fields (`produces`, `consumes`, `dependsOn`, extra
`pagesTouched`) are **not** QMetry custom fields. The generator pre-fills
`pageUnderTest` and `requirementLinks`, and the AI tool asks you for the rest as
follow-up questions, suggesting from a vocabulary **auto-derived from existing
`@TestGraph` annotations** (no vocab file — the annotations are the vocabulary).
Your confirmed answers are written into the new test's `@TestGraph`, and become
part of the vocabulary once committed.

QMetry stays the source of truth only for **steps**, **Sanity/Regression Suite**,
and **Linked Requirements**; the generator never writes back to QMetry (e.g.
`Automated?` stays a QA-only gate).
```

- [ ] **Step 2: Commit**

```bash
git add py/ai_generator/README.md
git commit -m "docs(ai-generator): document prompt-driven graph metadata + auto vocabulary"
```

---

## Self-Review

- **Spec coverage:** `vocab.py` derive (Task 1) ✓; CLI pre-fill requirement + derive/pass vocab from full testcases dir = the two-scan rule, decision #5 (Task 2) ✓; pack Graph-metadata section pre-fill + vocab follow-ups, replacing the old @TestGraph instruction (Task 3) ✓; trigger files graph follow-up + sync test (Task 4) ✓; README incl. "never write back to QMetry / Automated? QA-only" decision #4 (Task 5) ✓. Confirm-mapping persistence (decision #3) reuses the Plan E block already in the template — no new task needed.
- **Type consistency:** `Vocabulary(pages, produces, consumes, depends_on)` + `derive_vocabulary(metas)` match between Task 1 def and Task 2/3 callers; `write_pack(..., prefilled_page, prefilled_requirements, vocab)` matches Task 2 caller and Task 3 definition; template uses `vocab.produces/consumes/depends_on/pages` (attrs present on the dataclass); `_requirement_links(jira)` matches its test and caller.
- **No placeholders:** every step has real code/commands.
- **Ordering note:** Task 2's full-pack cli path depends on Task 3's `write_pack` kwargs — Task 2 Step 4 runs only the `-k requirement_links` unit tests; the full suite is green after Task 3 Step 6.
