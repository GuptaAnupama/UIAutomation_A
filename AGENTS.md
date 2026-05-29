# Repository Agent Instructions

This file gives agentic AI tools (Antigravity, and any other tool that reads `AGENTS.md`) workspace-level instructions for working in `qa-automation`.

## Project context

`qa-automation` is a Maven-multi-module Playwright Java test framework for the ConstructivIQ web app at `qa.constructiviq.com` (QA env, the default automation target). Key modules:

- `ui-automation` — Playwright UI tests; POM (BasePage/AuthenticatedBaseTest patterns); TestNG.
- `api-automation` — Playwright `APIRequestContext` tests.
- `automation-core` — shared utilities placeholder.
- `perf-automation` — perf tests.
- `py/ai_generator` — Python CLI that turns a Jira story + QMetry test case into a context pack consumable by AI tools for code generation.

## Prerequisites — check first, set up any that are missing

**1. Python env:**
```bash
cd /home/ashoksand/workspace/qa-automation/py
python3 -m venv .venv && source .venv/bin/activate && pip install -r requirements.txt
```

**2. QMetry + Jira credentials:**
```bash
ls ~/.config/qmetry/api_key ~/.config/qmetry/base_url 2>/dev/null || echo "QMETRY CONFIG MISSING"
mkdir -p ~/.config/qmetry ~/.config/jira
printf '%s' '<qmetry-open-api-key>'                       > ~/.config/qmetry/api_key
printf '%s' 'https://qtmcloud.qmetry.com/rest/api/latest' > ~/.config/qmetry/base_url
printf '%s' 'you@constructiviq.com'                       > ~/.config/jira/email   # --jira only
printf '%s' '<jira-api-token>'                            > ~/.config/jira/api_token
chmod 600 ~/.config/qmetry/* ~/.config/jira/*
```

**3. Browser MCP (recommended for selector capture).** Add Chrome DevTools MCP
(or Playwright MCP) via Antigravity's MCP settings (Settings → Tools/MCP), or
its MCP config JSON, with this server block:
```json
{
  "mcpServers": {
    "chrome-devtools": { "command": "npx", "args": ["chrome-devtools-mcp@latest"] }
  }
}
```
After adding, confirm the server shows as connected in Antigravity's MCP panel.
Without a browser MCP you can still generate — leave `// LOCATOR:` stubs and
fill them via `npx playwright codegen https://qa.constructiviq.com`.

## Generation trigger

Activate when the user message references ANY of:

- QMetry case ID: `TC-?\d+`
- Jira issue key: `CIQ-\d+`
- Jira URL: `https://constructiviq.atlassian.net/browse/CIQ-\d+`
- QMetry app URL: `https://constructiviq.atlassian.net/jira/apps/.../Manage/TestCase?...`
- Natural language: "automate CIQ-...", "build automation for TC-...", etc.

## What to do

1. **Hybrid parse — deterministic first.** Run `python -m ai_generator parse "<the user's full message>"`. If it prints flags (e.g. `--qmetry gK9bfoKkCQEjZ2`), use them verbatim in step 2. If it exits non-zero, fall back to interpreting the message yourself using the patterns above and **confirm the extracted id with the developer** before running the CLI.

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
2. Run the CLI:
   ```bash
   cd /home/ashoksand/workspace/qa-automation
   source py/.venv/bin/activate
   python -m ai_generator generate --jira CIQ-11316 --env QA --login
   # or --qmetry TC-1234, or both, or add --touched-class <PageObject>
   ```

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
