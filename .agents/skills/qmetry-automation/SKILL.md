---
name: qmetry-automation
description: Use when the user references a QMetry test case ID (TC-XXXX), a Jira key (CIQ-XXXX), or any constructiviq.atlassian.net Jira/QMetry URL and wants Playwright Java automation generated. Runs the ai_generator CLI and then follows the produced prompt.md to write the test class + page object aligned with this repo's framework conventions.
---

# QMetry → Playwright Automation Generator

You are helping a QA engineer generate Playwright Java automation from a QMetry test case (and optionally a Jira story). This repo has a Python CLI that does the deterministic data fetching; your job is to (1) recognise the reference the user pasted, (2) run the CLI, (3) follow the resulting `prompt.md`, and (4) optionally drive the browser via the MCP servers configured in the user's Antigravity workspace.

## Prerequisites — check these first, set up any that are missing

Before running the CLI, verify the environment. If something is missing, walk the user through the fix, then continue.

**1. Python env (one-time):**
```bash
cd /home/ashoksand/workspace/qa-automation/py
python3 -m venv .venv && source .venv/bin/activate && pip install -r requirements.txt
```

**2. QMetry + Jira credentials (one-time):** check the files exist; if not, create them.
```bash
ls ~/.config/qmetry/api_key ~/.config/qmetry/base_url 2>/dev/null || echo "QMETRY CONFIG MISSING"
# Create if missing (QTM4J Cloud Open API key from Jira → QMetry → Configuration → Open API):
mkdir -p ~/.config/qmetry ~/.config/jira
printf '%s' '<qmetry-open-api-key>'                       > ~/.config/qmetry/api_key
printf '%s' 'https://qtmcloud.qmetry.com/rest/api/latest' > ~/.config/qmetry/base_url
# Jira creds only needed for the --jira enrichment flow:
printf '%s' 'you@constructiviq.com'                       > ~/.config/jira/email
printf '%s' '<jira-api-token>'                            > ~/.config/jira/api_token
chmod 600 ~/.config/qmetry/* ~/.config/jira/*
```
(US server shown; for Australia use `https://syd-qtmcloud.qmetry.com/rest/api/latest`.)

On Windows the same files live under `C:\Users\<you>\.config\{jira,qmetry}\` — use the
PowerShell snippet in `py/ai_generator/README.md` § "Configure credentials" (the
`-NoNewline` flag matters; Notepad will corrupt the token with a BOM + trailing newline).

**3. Browser MCP for selector capture (recommended).** Antigravity needs a browser MCP
to inspect `qa.constructiviq.com` and capture real selectors. Add one via
**Settings → MCP Servers** in Antigravity (or by editing the MCP config file
Antigravity surfaces in that panel) with one of:

```json
{
  "mcpServers": {
    "chrome-devtools": { "command": "npx", "args": ["chrome-devtools-mcp@latest"] }
  }
}
```

```json
{
  "mcpServers": {
    "playwright": { "command": "npx", "args": ["@playwright/mcp@latest"] }
  }
}
```

After adding, restart the Antigravity workspace and verify the server appears
green in the MCP Servers panel. If you cannot add one, you can still generate —
just leave `// LOCATOR:` stubs for the developer to fill via `npx playwright codegen`.

## When to trigger

Invoke this skill when the user message contains ANY of:

- A QMetry case ID: regex `TC-?\d+` (e.g. `TC-1234`, `TC1234`).
- A Jira issue key: regex `CIQ-\d+` (e.g. `CIQ-11316`).
- A Jira URL: `https://constructiviq.atlassian.net/browse/CIQ-\d+`.
- A QMetry app URL: `https://constructiviq.atlassian.net/jira/apps/.../Manage/TestCase?...` (the case ID is in the URL's query / path tail; extract it).
- Natural-language asks: "automate CIQ-11316", "build automation for TC-1234", "generate playwright test for ...".

## What to do

### 1. Parse the reference (hybrid: deterministic first, AI fallback)

Run the CLI parser on the user's message first:

```bash
python -m ai_generator parse "<the user's full message>"
```

- If it prints flags (e.g. `--qmetry gK9bfoKkCQEjZ2`), use them verbatim in the next `generate` call. Fast and deterministic — done.
- If it exits non-zero with "no parseable Jira/QMetry reference", fall back to your own interpretation using the patterns above, then **confirm the extracted id with the developer** before running `generate`. This keeps common cases deterministic and routes novel inputs through explicit human confirmation.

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

**Before running the CLI — ask the scope.** Ask the developer which scan scope to use:
`full` / `framework` / `scoped <path>` / `manual` (default: scoped-to-page). Narrower
scopes mean smaller packs and fewer tokens — prefer the default unless the developer
needs wider reuse. Then run the CLI with `--scope <mode>` (and `--scope-path` if scoped).

**Before writing code — confirm the mapping.** Present the proposed step→method mapping
and `@TestGraph` edges (pageUnderTest, pagesTouched, produces, consumes) to the developer
and wait for their confirm/correction. Their corrections win.

Also ask the developer the graph-metadata follow-ups — **Produces / Consumes /
Depends On / extra Pages Touched** — suggesting from the vocabulary listed in the
pack (a new tag is fine). Write the confirmed values into the class-level `@TestGraph`.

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
