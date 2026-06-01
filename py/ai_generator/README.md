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

Four small files under `~/.config/{jira,qmetry}/`. The CLI reads them lazily —
nothing is read at import time, so commands that don't hit Jira/QMetry work
without them.

**Linux / macOS / WSL / Git Bash:**

```bash
mkdir -p ~/.config/jira ~/.config/qmetry
echo -n "ashok@constructiviq.com"      > ~/.config/jira/email
echo -n "<jira-api-token>"             > ~/.config/jira/api_token
echo -n "<qmetry-api-key>"             > ~/.config/qmetry/api_key
echo -n "https://qtmcloud.qmetry.com/rest/qtm4j/automation/v2" > ~/.config/qmetry/base_url
chmod 600 ~/.config/jira/* ~/.config/qmetry/*
```

**Windows (PowerShell):** files land at `C:\Users\<you>\.config\{jira,qmetry}\`.
`-NoNewline` is the equivalent of `echo -n` — without it Jira/QMetry will reject
the token with a 401.

```powershell
New-Item -ItemType Directory -Force "$HOME\.config\jira","$HOME\.config\qmetry" | Out-Null

Set-Content -NoNewline -Encoding ascii "$HOME\.config\jira\email"      "ashok@constructiviq.com"
Set-Content -NoNewline -Encoding ascii "$HOME\.config\jira\api_token"  "<jira-api-token>"
Set-Content -NoNewline -Encoding ascii "$HOME\.config\qmetry\api_key"  "<qmetry-api-key>"
Set-Content -NoNewline -Encoding ascii "$HOME\.config\qmetry\base_url" "https://qtmcloud.qmetry.com/rest/qtm4j/automation/v2"
```

Don't edit these with Notepad — it adds a BOM and a trailing newline that
breaks the API token. Use PowerShell, VS Code (LF, no final newline), or
Git Bash.

> The QMetry base URL above is the common QTM4J Cloud shape — replace it with
> the exact value from your QMetry config screen ("Sample request" / "Base URL").

Run `python -m ai_generator doctor` to verify all four files are detected.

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

## How auto-discovery works

When the Plan C trigger files are installed, pasting a QMetry/Jira reference into your AI tool's chat causes the tool to run the CLI automatically — no `@file` referencing needed.

| Tool | Trigger file | Where it lives |
|---|---|---|
| Claude Code | `qmetry-automation` skill | `.claude/skills/qmetry-automation/SKILL.md` |
| Cursor | `qmetry-automation` rule | `.cursor/rules/qmetry-automation.mdc` |
| Antigravity | `qmetry-automation` skill (on-demand auto-load) | `.agents/skills/qmetry-automation/SKILL.md` |
| Any other agent that reads `AGENTS.md` (Aider, Cline, Codex, generic) | Workspace agent instructions | `AGENTS.md` (repo root) |

Antigravity also reads root `AGENTS.md` as an always-on rules file (since
v1.20.3, March 2026), so it gets both the always-on baseline from `AGENTS.md`
**and** the on-demand `qmetry-automation` skill activation — same UX as Claude
Code.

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

## Running the tests

```bash
pip install -r requirements-dev.txt
pytest
```

## Impact selection (Plan D)

Given a change, emit a TestNG suite of the tests it impacts. The engine reads
`@TestGraph` annotations from the test classes — no product-repo access; you
tell it what changed.

```bash
# A changed page/component:
python -m ai_generator impact --component LoginPage --out ui-automation/testng-impact.xml

# A Jira issue (tests that cover it + their dependents):
python -m ai_generator impact --jira CIQ-11316 --out ui-automation/testng-impact.xml

# An explicit changed-component list (e.g. from the product repo's CI):
python -m ai_generator impact --changed-components LoginPage,DashboardPage --out ui-automation/testng-impact.xml

# Just list what's impacted (no XML):
python -m ai_generator impact --component ProjectPage --print
```

Run the emitted suite:
```bash
mvn -pl ui-automation test -DsuiteXmlFile=testng-impact.xml -Denv=QA
```

Dependencies ripple along **action/state** edges (`dependsOn`, `produces`/`consumes`)
— a change to a test's verification only does not pull its dependents. Exit code
is non-zero if the change resolves to no known node (CI can flag "unknown component").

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
