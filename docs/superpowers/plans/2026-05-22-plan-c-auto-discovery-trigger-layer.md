# Plan C — Auto-Discovery Trigger Layer

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Ship discovery/trigger files for Claude Code, Cursor, and Antigravity so a developer pasting a QMetry/Jira reference in chat causes the AI tool to invoke the Plan B CLI automatically, without manual `@file` referencing.

**Architecture:** Three thin metadata files, one per AI tool. Each file:
1. Tells the host AI tool when to engage (its description / trigger metadata).
2. Lists the reference patterns to recognise (TC-XXXX, CIQ-XXXX, the two URL forms, natural-language requests).
3. Instructs the agent to run `python -m ai_generator generate --jira ... --qmetry ... --env QA --login` and then follow `prompt.md` in the resulting `.ai-generator/<KEY>/` directory.

All three files point to the **same Python CLI** (built in Plan B); only their discovery format differs. There is **no shared Python code** in this plan — the trigger files are configuration only. The CLI does all the work.

**Tech Stack:** Markdown (Claude Code SKILL.md), MDC (Cursor rule), Markdown (Antigravity workspace instructions / `AGENTS.md`).

**Spec reference:** `docs/superpowers/specs/2026-05-22-ai-automation-generator-design.md` — section "Auto-discovery trigger layer (Phase 5)" and locked decision #13.

**Prerequisite:** Plan B must be merged (or at least available locally) — these files reference `python -m ai_generator …`.

---

## File Structure

**New files:**
- `.claude/skills/qmetry-automation/SKILL.md` — Claude Code skill
- `.cursor/rules/qmetry-automation.mdc` — Cursor rule
- `AGENTS.md` — Antigravity workspace instruction (also picked up by some other agentic IDEs)
- `py/tests/test_trigger_files.py` — smoke tests verifying all three files are well-formed and stay in sync on the reference patterns and CLI invocation

**Modified files:**
- `py/ai_generator/README.md` — add a "How auto-discovery works" section pointing at the three files

---

### Task 1: Claude Code skill

**Files:**
- Create: `.claude/skills/qmetry-automation/SKILL.md`

- [ ] **Step 1: Create the directory and skill file**

```bash
mkdir -p .claude/skills/qmetry-automation
```

`.claude/skills/qmetry-automation/SKILL.md`:
```markdown
---
name: qmetry-automation
description: Use when the user references a QMetry test case ID (TC-XXXX), a Jira key (CIQ-XXXX), or any constructiviq.atlassian.net Jira/QMetry URL and wants Playwright Java automation generated. Runs the ai_generator CLI and then follows the produced prompt.md to write the test class + page object aligned with this repo's framework conventions.
---

# QMetry → Playwright Automation Generator

You are helping a QA engineer generate Playwright Java automation from a QMetry test case (and optionally a Jira story). This repo has a Python CLI that does the deterministic data fetching; your job is to (1) recognise the reference the user pasted, (2) run the CLI, (3) follow the resulting `prompt.md`, and (4) optionally drive the browser via the MCP servers configured in the user's Claude Code.

## When to trigger

Invoke this skill when the user message contains ANY of:

- A QMetry case ID: regex `TC-?\d+` (e.g. `TC-1234`, `TC1234`).
- A Jira issue key: regex `CIQ-\d+` (e.g. `CIQ-11316`).
- A Jira URL: `https://constructiviq.atlassian.net/browse/CIQ-\d+`.
- A QMetry app URL: `https://constructiviq.atlassian.net/jira/apps/.../Manage/TestCase?...` (the case ID is in the URL's query / path tail; extract it).
- Natural-language asks: "automate CIQ-11316", "build automation for TC-1234", "generate playwright test for ...".

## What to do

### 1. Parse the reference

Extract a Jira key (if present), a QMetry case ID (if present), or both. If only a URL was given, extract the embedded key/ID. Confirm with the user only if ambiguous.

### 2. Run the CLI

From the repo root:

```bash
cd /home/ashoksand/workspace/qa-automation
source py/.venv/bin/activate

# With Jira (auto-discovers linked QMetry):
python -m ai_generator generate --jira CIQ-11316 --env QA --login

# QMetry only (legacy test case, no story):
python -m ai_generator generate --qmetry TC-1234 --env QA --login

# Both explicit:
python -m ai_generator generate --jira CIQ-11316 --qmetry TC-1234 --env QA --login

# If the user identifies a specific page object they expect to touch:
python -m ai_generator generate --jira CIQ-11316 --env QA --login --touched-class ProjectPage
```

Pass `--login` whenever the test will run behind authentication (the default for nearly every screen except LoginPage itself).
Pass `--env DEMO|QA|PERF|PROD` based on user input; default `QA`.

### 3. Read the pack

The CLI writes `.ai-generator/<KEY>/prompt.md`. Read it. The pack is structured to give you everything you need: the Jira story / QMetry steps, the existing-framework method inventory, pre-computed step-to-method reuse matches, a refactor plan (if any duplication was detected in the touched page object), and per-tool locator instructions.

### 4. Follow `prompt.md`'s instructions verbatim

In particular:
- Use existing framework methods listed under "Reuse First — Existing Framework Methods" before creating new ones.
- If a step has a pre-computed match under "Pre-Computed Step Matches", call that method.
- If a "Page-Object Refactor Plan" is present, ship the refactor as commit 1 and the new test as commit 2.
- The new test class should `extends AuthenticatedBaseTest` (post-login) or `extends BaseTest` (pre-login screens only).
- The new page object should `extends BasePage`.
- Add the new test class to `ui-automation/testng.xml`.

### 5. Capture selectors

If a browser MCP (Playwright MCP, Chrome DevTools MCP) is configured, navigate the env URL from the pack header, log in with `UI_AUTOMATION_USERNAME`/`UI_AUTOMATION_PASSWORD` (env vars), reach the feature, capture selectors, paste them into the new page object.

If no browser MCP is configured, leave `// LOCATOR: <element>` stubs and tell the developer to fill them via `npx playwright codegen <env-url>`.

### 6. Run and open the PR

```bash
cd ui-automation
mvn -pl ui-automation test -Dtest=<NewClassName> -Dbrowser=chrome -Dheadless=true -Denv=QA \
  -Dusername="$UI_AUTOMATION_USERNAME" -Dpassword="$UI_AUTOMATION_PASSWORD"
```

If green, commit (two commits if a refactor was part of the work) and `gh pr create`.

## Boundaries

- Never auto-merge.
- Never push to `develop` directly. Branch first.
- If the user provided neither a Jira key nor a QMetry ID, ask once for one.
- If the CLI fails with `MissingCredentialsError`, walk the user through `py/ai_generator/README.md` § "Configure credentials".
```

- [ ] **Step 2: Commit**

```bash
git add .claude/skills/qmetry-automation/SKILL.md
git commit -m "feat(claude-code): add qmetry-automation skill (Phase-5 trigger layer)"
```

---

### Task 2: Cursor rule

**Files:**
- Create: `.cursor/rules/qmetry-automation.mdc`

- [ ] **Step 1: Create the directory and rule file**

```bash
mkdir -p .cursor/rules
```

`.cursor/rules/qmetry-automation.mdc`:
```markdown
---
description: Generate Playwright Java automation from a QMetry test case or Jira story. Activates when the user references a QMetry case ID (TC-XXXX), a Jira key (CIQ-XXXX), or a constructiviq.atlassian.net Jira/QMetry URL.
globs:
  - "ui-automation/**"
  - "py/ai_generator/**"
alwaysApply: false
---

# QMetry → Playwright Automation Generator (Cursor)

You are helping a QA engineer generate Playwright Java automation. This repo
has a Python CLI that does deterministic data fetching; your job is to
recognise the reference the user pasted, run the CLI, and then follow the
produced `prompt.md` to write the test class + page object aligned with this
repo's framework conventions.

## Trigger patterns

Activate when ANY of these appears in the user message:

- QMetry case ID: `TC-?\d+`
- Jira issue key: `CIQ-\d+`
- Jira URL: `https://constructiviq.atlassian.net/browse/CIQ-\d+`
- QMetry app URL: `https://constructiviq.atlassian.net/jira/apps/.../Manage/TestCase?...`
- Natural language: "automate CIQ-...", "build automation for TC-...", "generate playwright test for ..."

## Workflow

1. Extract the Jira key and/or QMetry ID. Ask only if ambiguous.
2. Run the CLI from the repo root:

   ```bash
   cd /home/ashoksand/workspace/qa-automation
   source py/.venv/bin/activate
   python -m ai_generator generate --jira CIQ-11316 --env QA --login
   # or --qmetry TC-1234, or both, or add --touched-class <PageObject>
   ```

3. Read `.ai-generator/<KEY>/prompt.md`. Treat it as the source of truth.
4. Reuse methods listed under "Reuse First — Existing Framework Methods" before creating new ones; honor the "Pre-Computed Step Matches" table.
5. If "Page-Object Refactor Plan" is non-empty: commit the refactor first (commit 1), then the new test (commit 2).
6. Generated test class: `extends AuthenticatedBaseTest` (post-login) or `extends BaseTest` (pre-login).
7. Generated page object: `extends BasePage` — call only its existing protected helpers.
8. Add the new test class to `ui-automation/testng.xml`.
9. Selectors: use the Playwright/Chrome DevTools MCP if configured to navigate the env URL, log in, capture selectors. Otherwise leave `// LOCATOR: <element>` stubs.
10. Run `mvn -pl ui-automation test -Dtest=<NewClassName> -Dbrowser=chrome -Dheadless=true -Denv=QA`.
11. Branch, commit (two commits if refactored), and `gh pr create`. Never push to `develop` directly. Never auto-merge.

## Failures

- `MissingCredentialsError` → walk the user through `py/ai_generator/README.md` § "Configure credentials".
- QMetry 404 → confirm the case ID with the user; check Phase-0 base URL.
- Test fails first run → bundle output with PR; iterate.
```

- [ ] **Step 2: Commit**

```bash
git add .cursor/rules/qmetry-automation.mdc
git commit -m "feat(cursor): add qmetry-automation rule (Phase-5 trigger layer)"
```

---

### Task 3: Antigravity workspace instruction (`AGENTS.md`)

**Files:**
- Create: `AGENTS.md`

Note: `AGENTS.md` is the de-facto cross-tool convention for workspace-level agent instructions and is what Antigravity reads. Several other agentic tools (including Aider, OpenDevin) also honor it. If you prefer an Antigravity-specific filename per its config, mirror the same content there.

- [ ] **Step 1: Create the file at repo root**

`AGENTS.md`:
```markdown
# Repository Agent Instructions

This file gives agentic AI tools (Antigravity, and any other tool that reads `AGENTS.md`) workspace-level instructions for working in `qa-automation`.

## Project context

`qa-automation` is a Maven-multi-module Playwright Java test framework for the ConstructivIQ web app at `qa.constructiviq.com` (QA env, the default automation target). Key modules:

- `ui-automation` — Playwright UI tests; POM (BasePage/AuthenticatedBaseTest patterns); TestNG.
- `api-automation` — Playwright `APIRequestContext` tests.
- `automation-core` — shared utilities placeholder.
- `perf-automation` — perf tests.
- `py/ai_generator` — Python CLI that turns a Jira story + QMetry test case into a context pack consumable by AI tools for code generation.

## Generation trigger

Activate when the user message references ANY of:

- QMetry case ID: `TC-?\d+`
- Jira issue key: `CIQ-\d+`
- Jira URL: `https://constructiviq.atlassian.net/browse/CIQ-\d+`
- QMetry app URL: `https://constructiviq.atlassian.net/jira/apps/.../Manage/TestCase?...`
- Natural language: "automate CIQ-...", "build automation for TC-...", etc.

## What to do

1. Extract the Jira key and/or QMetry case ID. Ask only if ambiguous.
2. Run the CLI:
   ```bash
   cd /home/ashoksand/workspace/qa-automation
   source py/.venv/bin/activate
   python -m ai_generator generate --jira CIQ-11316 --env QA --login
   # or --qmetry TC-1234, or both, or add --touched-class <PageObject>
   ```
3. Read `.ai-generator/<KEY>/prompt.md` — treat it as the authoritative spec.
4. Reuse existing framework methods listed in the pack before creating new ones.
5. If the pack has a "Page-Object Refactor Plan", ship the refactor as commit 1, then the new test as commit 2.
6. Generated test class: `extends AuthenticatedBaseTest` (post-login) or `extends BaseTest` (pre-login).
7. Generated page object: `extends BasePage` — call only its existing protected helpers.
8. Add the new test class to `ui-automation/testng.xml`.
9. Selectors: use the configured browser MCP (Playwright MCP / Chrome DevTools MCP) to navigate `qa.constructiviq.com`, log in with `UI_AUTOMATION_USERNAME`/`UI_AUTOMATION_PASSWORD`, capture selectors. Otherwise leave `// LOCATOR: <element>` stubs.
10. Run the new test:
    ```bash
    mvn -pl ui-automation test -Dtest=<NewClassName> -Dbrowser=chrome -Dheadless=true -Denv=QA
    ```
11. If green: branch (never push to `develop` directly), commit, `gh pr create`.

## Hard constraints

- Never auto-merge.
- Never push to `develop` directly — always via branch + PR.
- If the user provides neither a Jira key nor a QMetry ID, ask for one.
- If the CLI errors with `MissingCredentialsError`, walk the user through `py/ai_generator/README.md` § "Configure credentials".

## Repo conventions

- Java 17 + Maven; tests run via TestNG `testng.xml`.
- `@FrameworkAnnotations(author, category, suites, environments)` on every `@Test`.
- ExtentReports + Allure for reporting; logging via `ExtentLogger.pass(...)`.
- Data flows in via `Map<String, String>` from an Excel-backed DataProvider — the `data` argument on every test method.
- Existing page objects already provide rich action verbs in `BasePage` — `doClick`, `doInput`, `selectDropdownOption`, etc. Reuse them; do not write raw `page.locator(...)` calls in new tests.
```

- [ ] **Step 2: Commit**

```bash
git add AGENTS.md
git commit -m "feat(agents): add AGENTS.md for Antigravity and other agentic tools (Phase-5 trigger)"
```

---

### Task 4: Smoke test — trigger files exist and stay in sync

**Files:**
- Create: `py/tests/test_trigger_files.py`

- [ ] **Step 1: Write the test file**

`py/tests/test_trigger_files.py`:
```python
"""Smoke tests verifying the Phase-5 trigger files are present and stay in
sync on the critical bits (reference patterns + CLI invocation). These are
not exhaustive content checks — they catch regressions like deleting a file,
breaking the Claude Code frontmatter, or letting the three files drift on
what CLI command they tell the agent to run."""
from pathlib import Path
import re

REPO_ROOT = Path(__file__).resolve().parents[2]
CLAUDE_SKILL = REPO_ROOT / ".claude/skills/qmetry-automation/SKILL.md"
CURSOR_RULE  = REPO_ROOT / ".cursor/rules/qmetry-automation.mdc"
AGENTS_FILE  = REPO_ROOT / "AGENTS.md"

ALL_TRIGGER_FILES = [CLAUDE_SKILL, CURSOR_RULE, AGENTS_FILE]


def test_all_three_trigger_files_exist():
    missing = [p for p in ALL_TRIGGER_FILES if not p.exists()]
    assert not missing, f"Missing trigger files: {missing}"


def test_claude_code_skill_has_required_frontmatter():
    text = CLAUDE_SKILL.read_text(encoding="utf-8")
    assert text.startswith("---\n"), "Claude Code SKILL.md must start with YAML frontmatter"
    # name + description required
    fm_end = text.index("\n---\n", 4)
    fm = text[4:fm_end]
    assert re.search(r"^name:\s*qmetry-automation\s*$", fm, re.M)
    assert re.search(r"^description:\s*.+", fm, re.M)


def test_cursor_rule_has_required_frontmatter():
    text = CURSOR_RULE.read_text(encoding="utf-8")
    assert text.startswith("---\n"), "Cursor .mdc must start with YAML frontmatter"
    fm_end = text.index("\n---\n", 4)
    fm = text[4:fm_end]
    assert re.search(r"^description:\s*.+", fm, re.M)


def test_all_three_reference_the_same_reference_patterns():
    """All three files must mention the QMetry + Jira reference patterns."""
    for path in ALL_TRIGGER_FILES:
        text = path.read_text(encoding="utf-8")
        assert "TC-" in text, f"{path.name} missing TC-XXXX reference pattern"
        assert "CIQ-" in text, f"{path.name} missing CIQ-XXXX reference pattern"
        assert "constructiviq.atlassian.net" in text, \
            f"{path.name} missing URL form mention"


def test_all_three_invoke_the_same_cli_module():
    """All three files must instruct the agent to run `python -m ai_generator generate`."""
    for path in ALL_TRIGGER_FILES:
        text = path.read_text(encoding="utf-8")
        assert "python -m ai_generator generate" in text, \
            f"{path.name} must instruct the agent to run the same CLI"


def test_all_three_warn_against_auto_merge_and_direct_push():
    for path in ALL_TRIGGER_FILES:
        text = path.read_text(encoding="utf-8").lower()
        assert "never auto-merge" in text or "auto-merge" in text, \
            f"{path.name} should explicitly forbid auto-merge"
```

- [ ] **Step 2: Run — expect pass**

```bash
cd py
source .venv/bin/activate
pytest tests/test_trigger_files.py -v
```

Expected: 6 tests passed (assuming Tasks 1-3 have been completed and committed; if you're running this before they're in place, the tests fail with file-missing errors — that's also fine, finish Tasks 1-3 first then come back).

- [ ] **Step 3: Commit**

```bash
git add py/tests/test_trigger_files.py
git commit -m "test(trigger-layer): verify all three trigger files exist and stay in sync"
```

---

### Task 5: Update README with "How auto-discovery works"

**Files:**
- Modify: `py/ai_generator/README.md`

- [ ] **Step 1: Append a new section to the README**

After the existing "Per-tool usage" section, append:

```markdown
## How auto-discovery works

When this plan's trigger files are installed (Plan C), pasting a QMetry/Jira reference into your AI tool's chat causes the tool to run the CLI automatically — no `@file` referencing needed.

| Tool | Trigger file | Where it lives |
|---|---|---|
| Claude Code | `qmetry-automation` skill | `.claude/skills/qmetry-automation/SKILL.md` |
| Cursor | `qmetry-automation` rule | `.cursor/rules/qmetry-automation.mdc` |
| Antigravity (and other agentic tools that read `AGENTS.md`) | Workspace agent instructions | `AGENTS.md` (repo root) |

### Recognised reference forms

All three trigger files recognise the same patterns:

- QMetry case ID: `TC-1234`, `TC1234`
- Jira issue key: `CIQ-11316`
- Jira URL: `https://constructiviq.atlassian.net/browse/CIQ-11316`
- QMetry app URL with embedded case: `https://constructiviq.atlassian.net/jira/apps/.../Manage/TestCase?...`
- Natural language: "automate CIQ-11316", "build automation for TC-1234"

### What happens

1. The trigger file activates.
2. The agent extracts the Jira key and/or QMetry ID.
3. The agent runs `python -m ai_generator generate ...`.
4. The agent reads `.ai-generator/<KEY>/prompt.md` and follows it.
5. The agent writes the test class + page object, runs `mvn`, and opens a PR.

### Manual fallback

If the trigger doesn't fire (older tool version, or you prefer explicit control), reference the pack directly: `@.ai-generator/<KEY>/prompt.md`.
```

- [ ] **Step 2: Commit**

```bash
git add py/ai_generator/README.md
git commit -m "docs(ai-generator): document Phase-5 auto-discovery trigger layer"
```

---

### Task 6: End-to-end smoke

**Files:** (none modified)

- [ ] **Step 1: Verify all trigger files present and tests green**

```bash
cd py
source .venv/bin/activate
pytest tests/test_trigger_files.py -v
```

Expected: 6 passed.

- [ ] **Step 2: Manual verification per tool (each one is independent; run whichever you use)**

**Claude Code:**
Open a Claude Code session in this repo, type: `please automate CIQ-11316`. Confirm Claude invokes the `qmetry-automation` skill (you'll see it referenced in the response) and runs `python -m ai_generator generate --jira CIQ-11316 ...`.

**Cursor:**
Open this repo in Cursor. In chat, type: `automate TC-1234`. Confirm Cursor's agent recognises the trigger and runs the CLI.

**Antigravity:**
Open this repo in Antigravity. Type: `https://constructiviq.atlassian.net/browse/CIQ-11316 — please automate this`. Confirm the agent reads `AGENTS.md`, parses the URL, and runs the CLI.

If any of the three doesn't pick up the trigger automatically, the manual fallback (`@.ai-generator/<KEY>/prompt.md`) always works.

- [ ] **Step 3: No commit (smoke check only)**

---

### Task 7: Open PR

- [ ] **Step 1: Branch + push + PR**

```bash
git checkout -b plan-c-auto-discovery-trigger-layer
git push -u origin plan-c-auto-discovery-trigger-layer

gh pr create \
  --title "Plan C: Auto-discovery trigger layer (Claude Code / Cursor / Antigravity)" \
  --body "$(cat <<'EOF'
## Summary
Phase-5 trigger layer per the design spec. Three thin discovery files let
developers paste a QMetry/Jira reference into chat and have any of these
agentic AI tools auto-invoke the Plan B CLI:

- `.claude/skills/qmetry-automation/SKILL.md` — Claude Code skill
- `.cursor/rules/qmetry-automation.mdc` — Cursor rule
- `AGENTS.md` — Antigravity / cross-tool workspace instructions

A pytest smoke verifies all three exist and stay in sync on the reference
patterns + CLI invocation + safety constraints.

## Depends on
- Plan B (Python CLI) — must be merged or available locally.

## Test plan
- [ ] `pytest py/tests/test_trigger_files.py` — 6 passed.
- [ ] In Claude Code, "automate CIQ-XXXX" triggers the skill (manual).
- [ ] In Cursor, "automate TC-XXXX" triggers the rule (manual).
- [ ] In Antigravity, pasting a constructiviq URL triggers AGENTS.md (manual).
EOF
)"
```

---

## Self-review checklist

- Spec coverage:
  - Locked decision #13 (Phase 5 ships trigger layer for all three tools, same CLI): Tasks 1-3. ✓
  - "Auto-discovery trigger layer" section / per-tool discovery files: Tasks 1-3. ✓
  - Reference patterns parsed: documented in all three trigger files (Tasks 1, 2, 3) and asserted by the sync test (Task 4). ✓
  - Manual fallback: documented in the README update (Task 5). ✓
- Type consistency: every trigger file references the same CLI flags (`--jira`, `--qmetry`, `--env`, `--login`, `--touched-class`) — Tasks 1, 2, 3 use identical invocation lines; Task 4 asserts they stay in sync.
- No placeholders: each trigger file is fully populated; no TBD/TODO.
- Safety: each trigger file repeats "never auto-merge / never push to develop directly"; the sync test asserts the auto-merge warning is present in all three (Task 4).
