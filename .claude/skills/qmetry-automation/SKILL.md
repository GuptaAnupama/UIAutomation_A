---
name: qmetry-automation
description: Use when the user references a QMetry test case ID (TC-XXXX), a Jira key (CIQ-XXXX), or any constructiviq.atlassian.net Jira/QMetry URL and wants Playwright Java automation generated. Runs the ai_generator CLI and then follows the produced prompt.md to write the test class + page object aligned with this repo's framework conventions.
---

# QMetry → Playwright Automation Generator

You are helping a QA engineer generate Playwright Java automation from a QMetry test case (and optionally a Jira story). This repo has a Python CLI that does the deterministic data fetching; your job is to (1) recognise the reference the user pasted, (2) run the CLI, (3) follow the resulting `prompt.md`, and (4) optionally drive the browser via the MCP servers configured in the user's Claude Code.

## Sub-command routing (read this FIRST)

The user can pass a sub-command keyword as the first token of args. If they do, run the matching Python CLI command and **return its stdout verbatim**, then stop. **Do not proceed to the automation flow described below.**

Always use the repo venv's Python (created by the bootstrap). `<venv-python>` below means, from the repo root:

- macOS / Linux / WSL: `py/.venv/bin/python`
- Windows: `py\.venv\Scripts\python.exe`

| First token of args | What to run | What it does |
|---|---|---|
| `configure` | `<venv-python> -m ai_generator configure` | Interactive setup wizard — walks the user through QMetry + Jira credentials. Idempotent; safe to re-run. |
| `doctor` | `<venv-python> -m ai_generator doctor` | Health check — validates credentials, MCP servers, JDK/Maven/Python. Pass `--offline` to skip live API probes. |
| `show` | `<venv-python> -m ai_generator show` | Display current config (secrets masked). |
| `reset` | `<venv-python> -m ai_generator reset` | Delete credential files after per-file confirmation. |
| `help` | `<venv-python> -m ai_generator help` | Print the end-user sub-command reference. |

For `configure` and `reset`, the CLI is interactive — execute it in a way that lets the user respond (e.g. via the Bash tool without piping; the user types into the prompt).

If the first token is **none of the above** (or there are no args), treat the input as a Jira/QMetry URL or case ID and proceed with the automation flow described in the rest of this document.

Examples:
- `/qmetry-automation configure` → run setup wizard
- `/qmetry-automation doctor --offline` → quick health check, skip live API
- `/qmetry-automation show` → print current config
- `/qmetry-automation CIQ-11523` → automation flow (default)
- `/qmetry-automation https://constructiviq.atlassian.net/browse/CIQ-11523 — upload …` → automation flow (default)

## Prerequisites — check these first, set up any that are missing

Before running the CLI, verify the environment. If something is missing, walk the user through the fix, then continue.

**First-time setup (recommended):** one bootstrap script does steps 1 + 2 below — installs Python if missing, creates the venv, installs requirements, prompts for credentials, writes the credential files with restrictive permissions, and validates them live. Idempotent: safe to re-run.

| Platform | Run |
|---|---|
| Linux / macOS / WSL | `bash py/bootstrap.sh` |
| Windows (PowerShell) | `powershell -ExecutionPolicy Bypass -File py\bootstrap.ps1` |
| Windows (double-click) | `py\bootstrap.cmd` |

Linux/macOS auto-installs Python via the OS package manager (apt / dnf / pacman / zypper / brew). Windows auto-installs via `winget install Python.Python.3.12`. If Python 3.10+ is already present, all scripts detect it and re-use the existing install — no reinstall.

If the user prefers to set things up manually, the two steps it automates are:

**1. Python env (one-time):** from the repo root:
```bash
# macOS / Linux / WSL
python3 -m venv py/.venv
py/.venv/bin/pip install -r py/requirements.txt -e py
```
```powershell
# Windows (PowerShell)
python -m venv py\.venv
py\.venv\Scripts\pip.exe install -r py\requirements.txt -e py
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

**Credentials the tests use:** the Java framework reads everything from `ui-automation/src/test/resources/Config/config.properties` — the `username`, `password`, and `subscription` keys (data-driven tests additionally read `ui-automation/src/test/resources/Excel/testdata.xlsx`). No environment variables are needed locally.

**3. Browser MCP for selector capture (recommended).** The agent needs a browser MCP to inspect `qa.constructiviq.com` and capture real selectors. The repo already commits the wiring:

- **Claude Code (all OSes):** reads `.mcp.json` at the repo root (committed). On first open it asks to enable the `playwright` server — answer Yes. If it was previously declined, run `claude mcp reset-project-choices` inside the repo.
- **Cursor:** reads `.cursor/mcp.json` (project-scoped, committed). Enable the playwright server in Cursor Settings → MCP if prompted.
- **Antigravity:** user-level `~/.gemini/config/mcp_config.json` — the bootstrap script writes/merges it automatically.

All three need Node.js (`npx`) — the bootstrap checks for it and offers to install it. If you cannot enable a browser MCP, you can still generate — just leave `// LOCATOR:` stubs for the developer to fill via `npx playwright codegen`.

## When to trigger

Invoke this skill when the user message contains ANY of:

- A QMetry case ID: regex `TC-?\d+` (e.g. `TC-1234`, `TC1234`).
- A Jira issue key: regex `CIQ-\d+` (e.g. `CIQ-11316`).
- A Jira URL: `https://constructiviq.atlassian.net/browse/CIQ-\d+`.
- A QMetry app URL: `https://constructiviq.atlassian.net/jira/apps/.../Manage/TestCase?...` (the case ID is in the URL's query / path tail; extract it).
- Natural-language asks: "automate CIQ-11316", "build automation for TC-1234", "generate playwright test for ...".

## What to do

### 1. Parse the reference (hybrid: deterministic first, AI fallback)

Run the CLI parser on the user's message first, from the repo root (`<venv-python>` as defined in the routing section above):

```bash
<venv-python> -m ai_generator parse "<the user's full message>"
```

- If it prints flags (e.g. `--qmetry gK9bfoKkCQEjZ2`), use them verbatim in the next `generate` call. Fast and deterministic — done.
- If it exits non-zero with "no parseable Jira/QMetry reference", fall back to your own interpretation using the patterns above, then **confirm the extracted id with the developer** before running `generate`. This keeps common cases deterministic and routes novel inputs through explicit human confirmation.

**Folder URLs route to batch mode.** If `<venv-python> -m ai_generator parse "<message>"`
prints `--folder <id>`, run:

```bash
<venv-python> -m ai_generator generate-folder --folder <id>
```

It writes one shared `_common.md` and a per-case `prompt.md` for every
non-skipped case under `.ai-generator/folder-<id>/`. Walk the per-case
packs one at a time — each still has its **Confirm the mapping first**
gate. Cases marked `Automated?` or with zero steps are skipped (see
`SKIPPED.md`).

### 2. Run the CLI

From the repo root, using the venv python (macOS/Linux/WSL: `py/.venv/bin/python`; Windows: `py\.venv\Scripts\python.exe`):

```bash
# With Jira (auto-discovers linked QMetry):
<venv-python> -m ai_generator generate --jira CIQ-11316 --env QA --login

# QMetry only (legacy test case, no story):
<venv-python> -m ai_generator generate --qmetry TC-1234 --env QA --login

# Both explicit:
<venv-python> -m ai_generator generate --jira CIQ-11316 --qmetry TC-1234 --env QA --login

# If the user identifies a specific page object they expect to touch:
<venv-python> -m ai_generator generate --jira CIQ-11316 --env QA --login --touched-class ProjectPage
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

### 5. Mock feature flags — only the ones the ticket names

The feature flag(s) to mock come from the **Jira ticket / QMetry test case itself** — never from your own judgement. Scan the story and the QMetry steps in the pack for a named flag (upper-snake-case, e.g. `MATERIAL_CSI_CLASSIFICATION`, `EXCEL_EXPORT`).

- **The ticket / case names a flag** that must be on (or off) for the scenario → **mock that flag's API** with `FeatureFlagInterceptor.attach(page, Map.of("FLAG_NAME", true))`, right after the page is created / login completes and before navigating to the feature. Under the hood this is a Playwright API mock: `page.route()` intercepts the `ProductEntitlementsQuery` GraphQL call and flips the flag's `enabled` value for that page only (see `MaterialsPageTest` for the working pattern). Prefer this helper over a raw `page.route(...)` — it already knows the endpoint and response shape. List the detected flag(s) in the confirm-the-mapping step (step 2) so the developer can correct them.
- **The ticket / case names no flag** → add **no** flag mocking at all. Do not invent flag names, do not toggle it through the UI, do not add `FeatureFlagInterceptor` "just in case."

### 6. Capture selectors

If a browser MCP (Playwright MCP, Chrome DevTools MCP) is configured, navigate the env URL from the pack header, then log in: read the values of the `username`, `password`, and `subscription` keys from `ui-automation/src/test/resources/Config/config.properties` and use them — enter the email, enter the password, choose subscription `00_UI_TestAutomation` from the dropdown, click Continue. Then reach the feature, capture selectors, and paste them into the new page object.

If a browser MCP is **not** configured, or you cannot reach or locate an element (element not found, login blocked, feature gated): leave a `// LOCATOR: <element>` stub for that element and **stop there**. Do **not** invent or guess selectors, do **not** hard-code values, and do **not** perform any step the QMetry case / `prompt.md` did not ask for. Tell the developer which stubs to fill via `npx playwright codegen <env-url>`.

### 7. Run and open the PR

From the repo root:

```bash
mvn -pl ui-automation test -Dtest=<NewClassName> -Dbrowser=chrome -Dheadless=true -Denv=QA
```

CI overrides credentials via `-D` flags from GitHub secrets; locally everything comes from `config.properties` / `testdata.xlsx`.

If green, commit (two commits if a refactor was part of the work) and `gh pr create`.

## Boundaries

- **Can't locate a UI element? Leave a `// LOCATOR:` stub and stop — never improvise.** A stub the developer fills is correct; a guessed selector, a hard-coded value, or an extra step the ticket didn't ask for is a silent bug. This applies element-by-element: stub the one you can't find, keep going with the ones you can.
- **Mock only the feature flags the ticket names** (step 5). No flag in the ticket → no `FeatureFlagInterceptor`.
- Never auto-merge.
- Never push to `develop` directly. Branch first.
- If the user provided neither a Jira key nor a QMetry ID, ask once for one.
- If the CLI fails with `MissingCredentialsError`, walk the user through `py/ai_generator/README.md` § "Configure credentials".
