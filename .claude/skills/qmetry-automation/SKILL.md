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
