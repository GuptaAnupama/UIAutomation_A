# AI Automation Generator — KT Handbook

A guide for QA engineers and developers on what the `ai_generator` skill does, how to set it up, how to use it day-to-day, and how it works under the hood.

> **POC status:** This is the CIQ-11316 POC. All work lives on the local branch `poc-ai-automation-generator` and is **not** pushed. Nothing merges to `develop` yet.

---

## 1. What this skill does — in one paragraph

You point any AI dev tool (Antigravity, Cursor, Claude Code, …) at a QMetry test case (and optionally a Jira story). A small Python CLI in this repo (`ai_generator`) fetches the case, scans the existing Java framework for reuse, and writes a **context pack** the AI tool consumes to generate a convention-following Playwright Java test class — with you confirming the reuse mapping before any code is written. A second command, `impact`, walks a dependency graph built from the generated tests' `@TestGraph` annotations to tell you *which tests must run* when a page/component/Jira issue changes.

In short: **two flows, one repo, no QMetry writes.**

---

## 2. The two flows at a glance

```
            ┌─────────── EXTERNAL ────────────┐
            │  QMetry (QTM4J Open API)         │
            │  Jira (Atlassian REST)           │
            └───────────┬──────────────────────┘
                        │  fetch (read-only)
   ╔════════════════════╪════════════════════════════════════════════╗
   ║  FLOW 1 — GENERATE     python -m ai_generator generate           ║
   ║                        │                                          ║
   ║   qmetry_client + jira_client (fetch steps + story)              ║
   ║         │                                                          ║
   ║   framework_index    (scope-limited reuse scan, Plan E)           ║
   ║         │                                                          ║
   ║   refactor_planner   (step → existing-method match)               ║
   ║         │                                                          ║
   ║   vocab.derive       (full-testcases scan for suggestions)        ║
   ║         │                                                          ║
   ║   context_pack.write_pack                                          ║
   ║         │                                                          ║
   ║   .ai-generator/<KEY>/prompt.md   (the AI-tool-agnostic pack)     ║
   ╚══════════════════════════════════════════════════╪════════════════╝
                                                       │
                  ┌────────────────────────────────────▼──────────────┐
                  │  AI tool (Antigravity / Cursor / Claude Code)      │
                  │  reads prompt.md + browser MCP                      │
                  │  asks graph-metadata follow-ups (Produces/Consumes) │
                  │  confirms mapping with you → writes Java code       │
                  └────────────────────────────────────┬──────────────┘
                                                       ▼
                                Java test class (with @TestGraph)
                                ui-automation/.../testcases/<X>Test.java
                                                       │
   ╔═══════════════════════════════════════════════════╪════════════════╗
   ║  FLOW 2 — IMPACT       python -m ai_generator impact                ║
   ║                                                   │                  ║
   ║   framework_index.build_testgraph_index (scan @TestGraph)            ║
   ║         │                                                            ║
   ║   dependency_graph   (nodes: TestCase/Page/Data/Requirement)         ║
   ║         │                                                            ║
   ║   impact            (resolve seed + reverse-BFS over predecessors)   ║
   ║         │                                                            ║
   ║   suite_builder     (explicit-class TestNG XML)                      ║
   ║         │                                                            ║
   ║   testng-impact.xml ──►  mvn -pl ui-automation test                   ║
   ╚══════════════════════════════════════════════════════════════════════╝
```

The **Python tooling never writes a test** and **never writes to QMetry.** It reads + assembles + emits XML. The AI tool writes the Java; humans review the PR.

---

## 3. Installation — from zero to working in 6 steps

**The "skill" is the repo.** The trigger files for Claude Code / Cursor / Antigravity ship inside `qa-automation` and are auto-discovered when you open the cloned folder in your AI tool. There is no separate install.

```bash
# 1. Clone the repo (the skill IS the repo)
git clone git@github.com:ConstructivIQ/qa-automation.git
cd qa-automation
git checkout poc-ai-automation-generator       # the POC branch with all this work

# 2. System toolchain (one-time, needs sudo)
sudo apt-get install -y openjdk-17-jdk maven python3-pip python3-venv python3.12-venv

# 3. Python env + deps (run from the repo root; or just run the bootstrap: bash py/bootstrap.sh / py\bootstrap.cmd)
python3 -m venv py/.venv
py/.venv/bin/python -m pip install -r py/requirements-dev.txt -e py
# Windows: py\.venv\Scripts\python.exe -m pip install -r py\requirements-dev.txt -e py

# 4. Credentials (kept outside the repo)
mkdir -p ~/.config/jira ~/.config/qmetry
printf '%s' 'you@constructiviq.com'                            > ~/.config/jira/email
printf '%s' '<atlassian-api-token>'                            > ~/.config/jira/api_token
printf '%s' '<qmetry-open-api-key>'                            > ~/.config/qmetry/api_key
printf '%s' 'https://qtmcloud.qmetry.com/rest/api/latest'      > ~/.config/qmetry/base_url
chmod 600 ~/.config/jira/* ~/.config/qmetry/*

# 5. Bootstrap Java framework + Playwright browsers (one-time)
mvn -DskipTests install
mvn -pl ui-automation exec:java -Dexec.args=install            # Playwright browsers

# 6. Verify EVERYTHING with the health check (see §3a)
py/.venv/bin/python -m ai_generator doctor
# Windows: py\.venv\Scripts\python.exe -m ai_generator doctor
# expect 0 FAIL · 1 WARN · 9 OK → exit 0
```

If step 5 reports missing system libs for Playwright (gstreamer/gtk/etc.), run the captured `apt-get install` list from the QMetry trigger files / boot history.

### How your AI tool picks up the skill (no install step)

Opening `qa-automation/` in your editor activates the trigger:

| Tool | Auto-picks up |
|---|---|
| **Claude Code** | `.claude/skills/qmetry-automation/SKILL.md` |
| **Cursor** | `.cursor/rules/qmetry-automation.mdc` |
| **Antigravity** | `AGENTS.md` (always-on router, since v1.20.3) **+** `.agents/skills/qmetry-automation/SKILL.md` (on-demand skill) |
| Any other tool that reads `AGENTS.md` (Aider, Cline, Codex) | `AGENTS.md` at the repo root |

Reload the project after clone and the trigger is live. No copy-paste, no config import.

### Browser MCP — wired up for you

Each AI tool needs the Playwright MCP for live selector capture. The wiring ships with the repo / bootstrap:

| Tool | How |
|---|---|
| **Claude Code** | reads the committed `.mcp.json` at the repo root — on first open, answer **Yes** when asked to enable the `playwright` server (declined earlier? run `claude mcp reset-project-choices` inside the repo) |
| **Cursor** | reads the committed `.cursor/mcp.json` (project-scoped) — enable the `playwright` server in Cursor Settings → MCP if prompted |
| **Antigravity** | user-level `~/.gemini/config/mcp_config.json` — the bootstrap script writes/merges it automatically |

All three need Node.js (`npx`) — the bootstrap checks for it and offers to install it.

Without it you can still generate — the AI tool will leave `// LOCATOR:` stubs and you'll fill them via `npx playwright codegen https://qa.constructiviq.com`.

---

## 3 (reference). Prerequisites — set these up once

### Toolchain (WSL2 Ubuntu 24.04 here)
- **JDK 17** + **Maven 3.8** (apt: `openjdk-17-jdk maven`)
- **Node 22 / npm 10** (already present in this env)
- **Playwright browsers + system libs** (run `mvn ... exec.args="install"` for the browsers; system libs via the captured `apt-get install -y libasound2t64 …` list)
- **Python 3.11** + **pip + venv** (apt: `python3-pip python3-venv python3.12-venv`)

### Python env (one-time)
```bash
# from the repo root
python3 -m venv py/.venv

# macOS/Linux/WSL:
py/.venv/bin/python -m pip install -r py/requirements.txt -e py
# or, for development with tests:
py/.venv/bin/python -m pip install -r py/requirements-dev.txt -e py

# Windows:
py\.venv\Scripts\python.exe -m pip install -r py\requirements-dev.txt -e py
```

### Credentials (one-time, kept outside the repo)
```bash
mkdir -p ~/.config/jira ~/.config/qmetry

# Jira (only needed for the --jira enrichment flow)
printf '%s' 'you@constructiviq.com'          > ~/.config/jira/email
printf '%s' '<jira-api-token>'                > ~/.config/jira/api_token

# QMetry — QTM4J Open API key (Jira → QMetry → Configuration → Open API)
printf '%s' '<qmetry-open-api-key>'           > ~/.config/qmetry/api_key
# Confirmed live base URL for this tenant:
printf '%s' 'https://qtmcloud.qmetry.com/rest/api/latest' > ~/.config/qmetry/base_url

chmod 600 ~/.config/jira/* ~/.config/qmetry/*
```

**Key gotcha:** the QMetry API host is **`qtmcloud.qmetry.com`** (QTM4J, the Jira app), **not** `testmanagement.qmetry.com` (the standalone product, wrong tenant).

### Browser MCP (recommended for accurate selectors)
Each AI tool needs a browser MCP so the agent can navigate `qa.constructiviq.com` and capture real selectors. The wiring is already handled:

| Tool | How |
|---|---|
| **Antigravity** | user-level `~/.gemini/config/mcp_config.json` — written/merged automatically by the bootstrap script |
| **Cursor** | committed `.cursor/mcp.json` (project-scoped) — enable the `playwright` server in Cursor Settings → MCP if prompted |
| **Claude Code** | committed `.mcp.json` at the repo root — answer **Yes** when asked to enable the `playwright` server (or run `claude mcp reset-project-choices` inside the repo) |

All three need Node.js (`npx`) — the bootstrap checks for it and offers to install it.

Without a browser MCP you can still generate — you'll just need to fill `// LOCATOR:` stubs via `npx playwright codegen` externally.

---

## 3a. Health check — run this first

Before anything else, verify every prerequisite is in place with the built-in pre-flight check:

```bash
# from the repo root
py/.venv/bin/python -m ai_generator doctor
# Windows: py\.venv\Scripts\python.exe -m ai_generator doctor
```

You'll get a per-check table like:
```
Health check — ai_generator
  ✓ Python deps            requests, jinja2, lxml importable
  ✓ Jira creds             present at ~/.config/jira/{email,api_token}
  ✓ QMetry creds           present at ~/.config/qmetry/{api_key,base_url}
  ✓ QMetry live            GET /testcases/gK9bfoKkCQEjZ2 → 200
  ✓ Jira live              GET /rest/api/3/issue/CIQ-11316 → 200
  ✓ JDK                    openjdk version "17.0.18"
  ✓ Maven                  Apache Maven 3.8.7
  ✓ Repo layout            all expected files present
  ✓ Playwright browsers    chromium-1208, firefox-1466, webkit-2104
  ⚠ Browser MCP            can't auto-check from Python
                            → verify in your AI tool's MCP settings
0 FAIL · 1 WARN · 9 OK   →   exit 0
```

What each check verifies:

| Check | Verifies |
|---|---|
| Python deps | `requests`, `jinja2`, `lxml` importable |
| Jira / QMetry creds | the cred files exist at the right paths |
| QMetry live | live `GET /testcases/<id>` returns 200 (probes the real API with your key) |
| Jira live | live `GET /rest/api/3/issue/CIQ-11316` returns 200 (probes Atlassian with your token) |
| JDK | `java -version` ≥ 17 |
| Maven | `mvn -v` parses |
| Repo layout | `ui-automation/pom.xml`, `py/ai_generator/`, `testcases/` dir, `@TestGraph.java` present |
| Playwright browsers | `~/.cache/ms-playwright/chromium*` cached |
| Browser MCP | informational only — Python can't see per-AI-tool MCP config |

**Flags**
- `--offline` — skip the two live API probes (good for CI hot paths; ~20s faster)
- `--json` — machine-readable output for CI gates

**Exit code:** `0` if no FAILs (WARNs are allowed); non-zero otherwise. Wire it into your CI before any other `ai_generator` command.

When a check fails, the line has a `hint:` underneath pointing to the fix (e.g. `re-run the printf lines in §3 Credentials`, `apt install openjdk-17-jdk`, `regenerate the Open API key`).

---

## 4. Daily workflow — the end-to-end happy path

Imagine QMetry has a test case **CIQ-TC-1234**: "Verify Submittal bulk-edit Status filter."

### Step 1 — paste a reference in your AI tool's chat
```
Please automate CIQ-TC-1234
```
The trigger layer (`.claude/skills/qmetry-automation/SKILL.md` / `.cursor/rules/qmetry-automation.mdc` / `AGENTS.md`) recognises the QMetry reference and asks you:

> "Which scan scope? (full / framework / **scoped-to-page** / manual) — default scoped-to-page."

Pick `framework` for full reuse coverage, `manual` to skip the scan entirely (you'll map by hand).

### Step 2 — the AI tool runs the CLI
```bash
# from the repo root
py/.venv/bin/python -m ai_generator generate --qmetry CIQ-TC-1234 --env QA --scope framework --login
# Windows: py\.venv\Scripts\python.exe -m ai_generator generate --qmetry CIQ-TC-1234 --env QA --scope framework --login
```
Output:
```
Scope: framework -> 2 path(s)
Wrote .ai-generator/CIQ-TC-1234
```

### Step 3 — the pack
`.ai-generator/CIQ-TC-1234/prompt.md` now contains:
- Target env (`qa.constructiviq.com` resolved from `--env QA`)
- The fetched QMetry steps + Sanity/Regression flags + Linked Requirements
- The reuse-first method inventory (grouped by page object — `BasePage.doClick`, `LoginPage.doLogin`, …)
- Pre-computed step→method matches (the planner's best guesses)
- Page-object refactor plan (if any duplication detected in a touched file)
- Locator strategy (test-id first via `getByTestId`, XPath fallback)
- Action-vs-verification guidance (prerequisite *action* flow goes in `@BeforeMethod`, assertions only in `@Test`)
- **Graph metadata for @TestGraph** — pre-filled `pageUnderTest` + `requirementLinks`, and the AI is told to **ask you** for `Produces`/`Consumes`/`Depends On`/extra `Pages Touched`, suggesting from the auto-derived vocabulary
- **Confirm the mapping first** — explicit gate before any code is written

### Step 4 — the AI tool drives a browser, asks you, writes code
With a browser MCP wired in, the AI navigates `qa.constructiviq.com`, logs in — reading the `username`, `password`, and `subscription` values from `ui-automation/src/test/resources/Config/config.properties` (email → password → choose subscription "00_UI_TestAutomation" from the dropdown → Continue) — reaches the feature under test, and captures real `data-testid` selectors. It then asks you:
- "Page under test = `SubmittalsPage`?" (pre-filled, confirm)
- "Produces? suggested: project, submittal, materialPlan, schedule" → you pick / add
- "Consumes? suggested: project, …"
- "Depends On? suggested: ProjectPageTest, …"
- "Extra Pages Touched?"

You confirm the step→method reuse mapping too. Only after your confirmation does it write the test class + page object.

### Step 5 — run, branch, PR
```bash
mvn -pl ui-automation test -Dtest=SubmittalsStatusFilterTest -Dbrowser=chrome -Dheadless=true -Denv=QA
```
CI overrides credentials via `-D` flags from GitHub secrets; locally everything comes from `config.properties` / `testdata.xlsx`.

Green → branch (`git checkout -b feature/CIQ-TC-1234`), commit, `gh pr create`. **Never push to develop directly. Never auto-merge.**

---

## 5. CLI reference

All commands run from the repo root via the venv's Python — `py/.venv/bin/python` on macOS/Linux/WSL, `py\.venv\Scripts\python.exe` on Windows. The snippets below abbreviate it as `python`.

### `doctor` — pre-flight health check (run first!)

```bash
python -m ai_generator doctor               # human-readable, runs live probes
python -m ai_generator doctor --offline     # skip live API probes (CI)
python -m ai_generator doctor --json        # machine output for CI gates
```
Exit `0` if no FAILs. See §3a for the full check list.

### `generate` — produce a context pack

```bash
python -m ai_generator generate \
  --qmetry CIQ-TC-1234          # or --jira CIQ-11316, or both
  --env QA                      # QA (default) / DEMO / PERF / PROD
  --login                       # test runs behind login (extends AuthenticatedBaseTest)
  --touched-class ProjectPage   # optional: name a page being touched (drives default scope)
  --scope framework             # full / framework / scoped / manual (omit for default scoped-to-page)
  --scope-path ui-automation/src/main/java/.../pageobjects   # required with --scope scoped
  --out .ai-generator           # output root (gitignored)
```

### `suite` — emit a TestNG suite filtered by suite + env groups

```bash
python -m ai_generator suite --suite SANITY --env QA --out ui-automation/testng-sanity-qa.xml
mvn -pl ui-automation test -DsuiteXmlFile=testng-sanity-qa.xml -Denv=QA
```

### `impact` — emit a TestNG suite of tests impacted by a change

```bash
python -m ai_generator impact --component LoginPage --out testng-impact.xml
python -m ai_generator impact --jira CIQ-11316 --out testng-impact.xml
python -m ai_generator impact --changed-components LoginPage,DashboardPage --out testng-impact.xml
python -m ai_generator impact --component ProjectPage --print
```
Non-zero exit when the change resolves to no graph node (e.g. unknown component).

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

---

## 6. Framework conventions (what the generated code must follow)

These are the rails the pack tells the AI tool to stay on. Knowing them helps QA review generated PRs.

### Test class
- **Pre-login screens** (Login itself): `extends BaseTest`.
- **Post-login screens** (everything else): `extends AuthenticatedBaseTest` (logs in once in `@BeforeMethod` using `LoginPage.doLogin(...)` — no assertion).
- Every `@Test` method takes `Map<String, String> data` (filled by the Excel-backed DataProvider via the framework's `AnnotationTransformer`).

### Annotations on every test method
```java
@FrameworkAnnotations(
    author       = {"<you>"},
    category     = { CategoryType.Submittals },
    suites       = { TestSuite.SANITY, TestSuite.REGRESSION },
    environments = { Environment.QA }
)
@Test(priority = 1, groups = { "UITest" })
```
The `AnnotationTransformer` listener translates `suites`/`environments` into TestNG groups (`Sanity`, `env-QA`) and **disables** a test if `-Denv=<X>` doesn't match its `environments`.

### Class-level @TestGraph (joins the dependency graph)
```java
@TestGraph(
    pageUnderTest    = "SubmittalsPage",
    pagesTouched     = {"LoginPage", "ProjectPage", "DashboardPage", "SubmittalsPage"},
    produces         = {"submittal"},
    consumes         = {"project"},
    requirementLinks = {"CIQ-11316"},
    precondition     = "",
    postcondition    = ""
)
```
`produces`/`consumes` are the **machine edges** for impact ripples. They are also the *postcondition*/*precondition* in structured form — there is no separate postcondition field anywhere.

### Page objects
- Always `extends BasePage`. Reuse the existing **action verbs** (`doClick`, `doInputWithClear`, `selectDropdownOption`, `hoverElement`, etc.) — never write raw `page.locator(...)` in tests.
- **Locator strategy: test-id first, XPath fallback.** Playwright is configured with `selectors().setTestIdAttribute(<from config.properties testidattribute, default data-testid>)`, so `page.getByTestId("xxx")` honors the configured attribute. Don't hardcode the literal `data-testid` string in Java.

### Login = action, never assertion
Dependencies are on a test's **action/state**, never its verification. The pattern: a prerequisite's *action flow* is invoked in `@BeforeMethod` (state setup); the prerequisite's *assertions* never gate the dependent. This is enforced *by construction* — `@TestGraph` has no verification field.

### Configuration & runtime — the `automation_dev_env` knob

The single config file is `ui-automation/src/test/resources/Config/config.properties`. It owns env URLs, default credentials, browser, headless mode, screenshot policy, test-id attribute, and the **pinned dev env** so you don't have to remember `-Denv` every time.

Resolution chain (Java framework AND Python generator — same answer either side):

```
1. -Denv / --env             ← CI + explicit override (wins)
2. automation_dev_env        ← config.properties (pinned dev env)
3. fail loudly               ← clear error pointing at the fix
```

Example `config.properties` slice:
```properties
qa_url=https://qa.constructiviq.com/
demo_url=https://demo.constructiviq.com/
perf_url=https://perf.constructiviq.com/
prod_url=https://app.constructiviq.com/
automation_dev_env=qa          # ← pinned dev env; change to demo/perf/prod when needed
testidattribute=data-testid
browser=chrome
headmode=true
```

**End-to-end behaviour:**

| Command | What env it targets | Why |
|---|---|---|
| `mvn -pl ui-automation test -Denv=PROD …` | PROD | `-Denv` wins |
| `mvn -pl ui-automation test …` (no `-Denv`) | whatever `automation_dev_env` says | step 2 |
| `python -m ai_generator generate --qmetry X --env demo` | DEMO | `--env` wins |
| `python -m ai_generator generate --qmetry X` | whatever `automation_dev_env` says | step 2 |
| Either command, with `automation_dev_env` also unset | **error**: "No env configured. Pass -Denv / --env, or set automation_dev_env in config.properties" | fail loud |

**Test data + credentials** (separate from env):
- **Per-iteration data** comes from `ui-automation/src/test/resources/Excel/testdata.xlsx` — sheet `DATA` rows where `TestName == method.name()` and `Execute == "yes"`. Each row → one `Map<String, String> data` argument to the `@Test` method, accessed with `data.get("Username")`, `data.get("Password")`, etc.
- **Default creds** sit in `config.properties` (`username` / `password` / `subscription=00_UI_TestAutomation`) — the single source of truth for local use; the Excel `data.get(...)` columns are the primary path in tests today.
- **Sheet `RUNNERMANAGER`** in the same workbook controls which tests are active.

A new team member typically does **only** this: set `automation_dev_env` to the env they actually develop against, fill their row in `testdata.xlsx` if it doesn't already cover them, and run `doctor`.

---

## 7. QMetry integration — what's read, what's never written

### Read from QMetry
- **Steps** (`POST /testcases/{id}/versions/{no}/teststeps/search`): action + expected per row.
- **Detail** (`GET /testcases/{id}/versions/{no}`): summary, priority, status, native precondition.
- **Versions** (`GET /testcases/{id}`): used to pick the latest version.
- **Sanity Suite** / **Regression Suite** custom fields (checkboxes) — if populated, drive `suites` on the generated test.
- **Linked Requirements** (Jira keys) — flow into `requirementLinks`.

### Never written by the skill
- **`Automated?` custom field** — QA marks this manually after they verify the automation works. The skill is read-only against QMetry.
- Any other QMetry data.

### What's *not* a QMetry field (and why)
Page Under Test, Pages Touched, Produces, Consumes, Depends On — these are **not** QMetry custom fields. They live only as `@TestGraph` annotations on the generated Java tests, gathered at generation time via follow-up questions (Plan F). The skill **derives a vocabulary live from existing annotations** to suggest consistent tags — no separate vocab file.

This avoids: creating new QMetry fields, back-filling 4,500+ existing cases, ongoing QA discipline to keep them populated.

---

## 8. The dependency graph & impact engine

The `impact` command builds an in-memory directed graph from `@TestGraph` annotations and reverse-traverses it to find the tests affected by a change.

```
TestCase --touches--> Page
TestCase --dependsOn--> TestCase
TestCase --produces--> DataArtifact
DataArtifact --consumedBy--> TestCase     (built from `consumes`)
TestCase --covers--> Requirement(Jira)
```

Edge convention: **X → Y means "X depends on / is affected by changes to Y."** Impact = reverse-BFS from the seed (the changed node).

**Three entry points** (use any):
- `--component LoginPage` → seed `Page("LoginPage")`. Engine pulls every test that `touches LoginPage`, transitively through `dependsOn` and the `produces/consumes` chain.
- `--jira CIQ-11316` → seed `Requirement("CIQ-11316")`. Engine pulls every test that `covers` it + transitive.
- `--changed-components A,B` → multiple Page seeds (this is how the product repo's CI can integrate later — pass the changed components).

**Verified discriminating example:** on the backfilled tests, `--component SchedulePage` pulls only `SchedulePageTest + DateBlockTest` (DateBlock `consumes schedule`); `--component ProjectPage` pulls all 8 (everyone is project-scoped); `--component LoginPage` pulls all 9 (incl. the generated PasswordFieldPresenceTest, since everything touches Login).

A **verification-only change** to a test does NOT ripple — `@TestGraph` carries no verification field, so no edge can be derived from an assertion change.

---

## 9. Scope modes — keep the pack small

The full method inventory is ~197 KB. Plan E makes the scan **scope-selectable** so the pack stays small.

| `--scope` | Scans | When to use |
|---|---|---|
| *(omitted)* | the page-under-test's files (`<Page>.java` + `<Page>Test.java`), else framework dirs | default — token-frugal |
| `framework` | `pageobjects/` + `testcases/` | full reuse within the framework |
| `scoped` | the `--scope-path` you give | targeted package/folder/file |
| `full` | all of `main/java` + `test/java` | rare; biggest pack |
| `manual` | nothing | you map steps to methods by hand (AI asks you) |

**Measured (CIQ-TC-27):** manual = 4.8 KB · framework = 34 KB · old always-full = ~197 KB.

The **vocabulary scan is always full** (only parses `@TestGraph` blocks, cheap) — your vocab suggestions stay complete regardless of `--scope`. That's the **two-scan rule**.

---

## 10. Vocabulary — auto-derived, self-healing

The dropdown of suggestions for `Produces`/`Consumes`/`Depends On`/`Pages Touched` comes from a **live scan of existing `@TestGraph` annotations**. No file. The first time you introduce `"submittalNote"`, it lands in one annotation and shows up as a suggestion the next run.

Trade-off: a typo creates a phantom tag in one test until corrected — the suggestion list nudges reuse, and the confirm-mapping step is a human check. There's no persistent vocab file to clean up.

---

## 11. Where things live (file map)

```
ui-automation/
  pom.xml                                       # Java deps, suiteXmlFile property
  src/main/java/com/ciq/ui/automation/
    enums/   CategoryType, TestSuite, Environment, ConfigProperties
    frameworkannotation/   FrameworkAnnotations, TestGraph, FrameworkConfig, RuntimeConfig
    listeners/   AnnotationTransformer (extended), ListenersClass, MethodInterceptor, RetryFailedTests
    driver/   PlaywrightManager (configures setTestIdAttribute)
    pageobjects/   BasePage + LoginPage / DashboardPage / SubmittalsPage / ...
    constants/   URLConstants, FrameworkConstants
    reports/   ExtentManager / ExtentReport / ExtentLogger
    utils/   PropertyUtils / WaitUtils / ScreenshotUtils / Excel/CSV utils
  src/test/java/com/ciq/ui/automation/testcases/
    BaseTest, AuthenticatedBaseTest
    LoginPageTest, ProjectPageTest, DashboardPageTest, ... (8 backfilled with @TestGraph)
    PasswordFieldPresenceTest                   # generated demo from CIQ-TC-27
    ... AnnotationTransformerTest, TestIdAttributeConfigTest
  src/test/resources/
    Config/config.properties                    # testidattribute, env URLs, browser, …
    testng.xml                                  # main suite
    testng-unit.xml                             # listener+config unit suite

py/
  ai_generator/
    cli.py                                      # generate / suite / impact
    config.py                                   # creds + env URL resolution
    jira_client.py                              # Atlassian REST (read-only)
    qmetry_client.py                            # QTM4J Open API (read-only)
    framework_index.py                          # Java scan (methods + @TestGraph)
    refactor_planner.py                         # step→method matcher
    scope.py                                    # Plan E scope resolver
    vocab.py                                    # Plan F vocabulary derivation
    dependency_graph.py                         # Plan D graph
    impact.py                                   # Plan D reverse-BFS
    context_pack.py                             # writes prompt.md + artifacts
    suite_builder.py                            # TestNG XML (groups & explicit-class)
    templates/   prompt.md.j2, testng_suite.xml.j2, testng_suite_classes.xml.j2
    README.md
  tests/                                        # 70 pytest tests (and growing)

.claude/skills/qmetry-automation/SKILL.md       # Claude Code trigger layer
.cursor/rules/qmetry-automation.mdc             # Cursor trigger layer
AGENTS.md                                       # Antigravity (cross-tool) trigger layer

docs/
  ai-generator-handbook.md                      # this document
  superpowers/specs/                            # design specs A–F
  superpowers/plans/                            # implementation plans A–F

.github/workflows/
  execute_windows-ui-automation.yml             # accepts env + suite inputs
```

---

## 12. Troubleshooting — common errors and fixes

| Symptom | Likely cause | Fix |
|---|---|---|
| `MissingCredentialsError` at startup | `~/.config/jira/*` or `~/.config/qmetry/*` missing | re-run the `printf` lines in §3 Credentials |
| QMetry returns `403 CO.INVALID_API_KEY` | wrong key OR wrong host | confirm `~/.config/qmetry/base_url` is `https://qtmcloud.qmetry.com/rest/api/latest`; regenerate the QMetry **Open API** key (not Automation API) and re-`printf` it (no trailing newline) |
| QMetry returns `400 CO.GENERAL_EXCEPTION` | hit the wrong host / wrong API surface | you're talking to the standalone product host. Use the QTM4J Cloud host above |
| Steps come back `total: 0` | the QMetry case has no steps (27% of one folder in this repo) | nothing to automate — flag the QMetry author |
| Generator pack is huge (~200 KB) | `--scope full` or default fell back to framework | use `--scope scoped --scope-path …` or just `--scope manual` |
| `impact` exits with `error: change did not resolve to any known graph node` | seed (component / Jira key) doesn't match any `@TestGraph` | check the spelling; widen with `--changed-components`; confirm the test you expect carries a `@TestGraph` annotation |
| `--scope scoped` exits with `error: scoped mode requires --scope-path` | the early guard | add `--scope-path <package or file>` |
| `mvn -pl ui-automation test -DsuiteXmlFile=…` runs the wrong suite | `suiteXmlFile` not parameterized | the `pom.xml` should have `<suiteXmlFile>${suiteXmlFile}</suiteXmlFile>` (added in Plan A) |
| Push fails with `Permission denied (publickey)` | remote is SSH-only, no key | run `gh auth setup-git` to install the gh credential helper for HTTPS pushes |

---

## 13. Limitations & known future work

- **`Automated?` not auto-set** by design — QA marks it after verifying the automation works.
- **`linked_cases` (Jira→QMetry auto-discovery)** returns `[]` for now (best-effort; needs a live linked example to verify the requirement-id mapping). Use `--qmetry <id>` explicitly.
- **No product-repo bridge yet** — impact entry points are component / Jira / explicit `--changed-components`. A future plan can have the product repo's CI POST changed components automatically.
- **No path resolution / loop execution / visualization** — deferred plans.
- **`config.resolve_env_url` uses a hardcoded fallback** — the real `URLConstants.java` has only `CIQ_BASEURL`, no per-env constants. Output is correct for QA today; revisit at Phase-4 pilot.
- **QMetry Sanity/Regression** custom fields exist but are **unpopulated** on the cases I sampled — QA populates them; the skill reads them when present.
- **`@TestGraph` parsing is class-level only** today (despite the annotation's `@Target METHOD` allowing methods) — fine for the POC; widen if you start annotating per-method.

---

## 14. Where the docs are

| Topic | Where |
|---|---|
| This handbook | `docs/ai-generator-handbook.md` |
| Design specs (A–F) | `docs/superpowers/specs/2026-05-*-*-design.md` |
| Implementation plans (A–F) | `docs/superpowers/plans/2026-05-*-*.md` |
| Per-tool quick reference | `py/ai_generator/README.md` |
| Trigger files | `.claude/skills/qmetry-automation/SKILL.md`, `.cursor/rules/qmetry-automation.mdc`, `AGENTS.md` |

---

## 15. Plans landed so far (one-line each)

- **Plan A** — Java framework: `AuthenticatedBaseTest`, `TestSuite`/`Environment` enums, extended `@FrameworkAnnotations` + `AnnotationTransformer`.
- **Plan B** — Python CLI: config + jira_client + qmetry_client (QTM4J) + framework_index + refactor_planner + context_pack + suite_builder + cli.
- **Plan C** — Trigger layer: Claude Code skill + Cursor rule + `AGENTS.md`, with prerequisites + browser MCP setup.
- **Plan D** — Dependency graph + impact engine: `@TestGraph` annotation, `dependency_graph.py`, `impact.py`, suite_builder explicit-class mode, `cli impact`.
- **Plan E** — Configurable scan scope (`--scope` full/framework/scoped/manual + default-to-page) + confirm-mapping in all modes.
- **Plan F** — Prompt-driven graph metadata + auto-derived vocabulary (no QMetry custom fields, no vocab file).

Plus: configurable test-id attribute (`config.properties → testidattribute`), QMetry rewire to the real QTM4J Cloud API, `@TestGraph` backfilled on the 8 existing test classes, one worked example (`PasswordFieldPresenceTest`).

---

## 16. Glossary

- **Pack / Context Pack** — `.ai-generator/<KEY>/prompt.md` + structured siblings. What the AI tool consumes.
- **Reuse-first** — the AI must call an existing method when one matches, before creating a new one.
- **Action vs verification** — action steps establish state (and can be depended on); verification asserts. Dependencies are only on actions.
- **State / data artifact** — a label like `project` or `submittal` representing a state the app is in. Joined by string equality across `Produces`/`Consumes`.
- **Two-scan rule** — reuse inventory is scope-limited (Plan E); vocabulary scan is always the full `testcases/` dir (Plan F). Cheap because vocab parses only `@TestGraph` blocks.
- **Confirm-mapping gate** — before any code is written, the AI presents its proposed step→method mapping + `@TestGraph` edges and waits for your confirm/correction. Your corrections win.
