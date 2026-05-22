# AI-Driven Playwright Automation Generator — Design Spec

**Date:** 2026-05-22
**Ticket:** CIQ-11316 — POC: Agentic AI based Playwright Automation Generation using Claude for Jira & QMetry Test Cases
**Author:** Ashok Kumar Sand
**Status:** Brainstorming approved — awaiting implementation plan via `writing-plans`

## Objective

Build a developer-driven, IDE/AI-tool-agnostic generator that turns QMetry test cases (and optional Jira stories) into Playwright Java automation in the existing `qa-automation` framework, with minimum code duplication and faster automation. QA reviews via PR before merge.

This is the chosen alternative to a fully autonomous CI-driven agentic flow: lighter, tool-agnostic, human-in-the-loop by default. Any developer using Antigravity, Cursor, Claude Code, or another AI tool with browser MCP support should be able to drive it.

## Locked-in decisions

| # | Decision | Rationale |
|---|---|---|
| 1 | Trigger = developer running the CLI keyed by Jira story or QMetry case | An autonomous CI flow is too heavy for a POC; developer review stays in the loop |
| 2 | Approval = PR + auto test-run; QA reviews code AND evidence | Matches CIQ-11316's "no auto-merge, manual QA review" constraint |
| 3 | Input priority = QMetry-first; Jira story is optional enrichment | Older test cases lack stories; QMetry is the durable input |
| 4 | Selector strategy = live browser exploration via browser MCP; fallback = `// LOCATOR:` stubs filled by Playwright codegen | Determinism over inference |
| 5 | Form = Python CLI core; optional Claude Code skill is one front door among equals | Tool-agnostic by default |
| 6 | Language = Python in `py/ai_generator/` | Fast iteration; no Maven reactor pollution |
| 7 | Refactor blast radius = page-object-wide, only on files the generator touches | Predictable QA review; bounded risk |
| 8 | Login inheritance = new `AuthenticatedBaseTest extends BaseTest` | Login becomes inherited, never repeated; `BaseTest` unchanged |
| 9 | Labeling = extend `@FrameworkAnnotations` with `suites` + `environments`; `AnnotationTransformer` bridges to TestNG groups | Single source of truth; native TestNG filtering |
| 10 | `suite` subcommand emits `testng-*.xml` from suite + env conditions | On-demand suites without hand-editing XML |
| 11 | Primary AI consumers = Antigravity + Cursor (both browser-MCP-capable). Claude Code is an equal third. Copilot Chat / Gemini work in degraded mode (no browser MCP) | Matches the user's actual tool population |
| 12 | Target host = read from `URLConstants` via existing `-Denv=QA\|DEMO\|PERF\|PROD`; default `QA` → `qa.constructiviq.com` | One source of truth for env URLs |
| 13 | Phase 5 ships a **per-tool trigger layer** for Claude Code, Cursor, and Antigravity. All three discovery files point to the same Python CLI | Developer pastes a QMetry/Jira reference in chat → AI tool auto-invokes the CLI without manual `@file` reference |

## Architecture

### Two repo additions

**1. Python CLI — `py/ai_generator/`**

```
py/ai_generator/
  __init__.py
  cli.py                  # Entry: `python -m ai_generator ...`
  jira_client.py          # Atlassian Jira REST (Bearer token from ~/.config/jira/api_token)
  qmetry_client.py        # QMetry Open API REST (apiKey header from ~/.config/qmetry/api_key)
  framework_index.py      # Walks pageobjects/ + testcases/, builds reusable-method inventory
  context_pack.py         # Assembles prompt.md + structured per-file artifacts
  refactor_planner.py     # Page-object-wide refactor suggestions for touched files
  suite_builder.py        # Generates testng-*.xml from suite+env conditions
  requirements.txt        # requests, jinja2, pytest, responses
  README.md               # "Using this with Antigravity / Cursor / Claude Code / Copilot / Gemini"
tests/                    # pytest with responses-mocked HTTP
```

CLI invocations:
```
python -m ai_generator generate --qmetry TC-1234                    # QMetry-only (legacy)
python -m ai_generator generate --jira CIQ-11316                    # Jira; auto-discovers linked QMetry
python -m ai_generator generate --jira CIQ-11316 --qmetry TC-1234 --env QA
python -m ai_generator suite --suite SANITY --env QA --out testng-sanity-qa.xml
python -m ai_generator suite --suite REGRESSION                     # all envs
```

**2. Generated output — `.ai-generator/<KEY>/`** (gitignored)

```
.ai-generator/CIQ-11316/
  prompt.md                  # Monolithic paste-friendly pack
  framework-index.json       # Machine-readable inventory
  qmetry-steps.md            # QMetry cases (always present)
  jira-story.md              # Story + AC + comments (omitted if --jira absent)
  exemplar.md                # One similar existing test class + page object
  refactor-plan.md           # Proposed page-object-wide refactor (if any)
```

### Data flow (`generate` subcommand)

1. **`jira_client`** — fetches the story via Atlassian REST `/rest/api/3/issue/<KEY>` with API token from `~/.config/jira/api_token`. Captures summary, description (AC), comments, linked QMetry case IDs. Skipped entirely if `--jira` omitted.
2. **`qmetry_client`** — fetches linked QMetry test cases via the QMetry Open API using header `apiKey: <key>` from `~/.config/qmetry/api_key`. Captures each step's action + expected result.
3. **`framework_index`** — scans `ui-automation/src/main/java/.../pageobjects/*.java` and `testcases/*.java`. For each public method, captures: signature + source body + the `ExtentLogger.pass("...")` log text (semantic anchor for matching). Output is the reusable-method inventory the AI tool uses to choose reuse over recreation.
4. **`refactor_planner`** — matches QMetry steps against the inventory:
   - If a step semantically matches an existing method → instructs the AI to reuse it.
   - If a touched page object has ≥2 near-duplicate code blocks → proposes extracting a private helper *inside that same file*. No other page objects touched.
5. **`context_pack`** — resolves the env URL from `URLConstants` (default `QA`), then writes both the monolithic `prompt.md` (paste-into-anything) and the structured directory (for `@file` references).

### How developers consume the pack

| AI tool | Browser MCP capable? | Phase-5 trigger layer | Workflow |
|---|---|---|---|
| Antigravity | Yes (Playwright MCP / Chrome DevTools MCP) | Workspace instruction | Dev pastes QMetry/Jira reference → trigger layer invokes CLI → agent navigates `qa.constructiviq.com`, logs in, captures selectors live, writes test + page object, runs `mvn`, opens PR |
| Cursor | Yes | `.cursor/rules/qmetry-automation.mdc` | Same as Antigravity |
| Claude Code | Yes | `.claude/skills/qmetry-automation/SKILL.md` | Same as Antigravity |
| Copilot Chat | No (today) | None — manual fallback | Paste `prompt.md`; dev fills `// LOCATOR:` stubs via Playwright codegen externally |
| Gemini Code Assist | No (today) | None — manual fallback | Same as Copilot |

The pack is **capability-conditional** — its instructions explicitly say "if a browser MCP is configured, capture selectors live; otherwise leave LOCATOR stubs."

## Auto-discovery trigger layer (Phase 5)

The Python CLI is a script — it doesn't auto-discover. To let a developer paste a QMetry/Jira reference in chat and have the AI tool start working without manual `@file` referencing, Phase 5 ships a thin **trigger layer per AI tool**. All three discovery files point to the same CLI underneath; only the metadata format differs.

| Tool | Discovery file | Trigger mechanism |
|---|---|---|
| Claude Code | `.claude/skills/qmetry-automation/SKILL.md` with frontmatter `description: Use when the user references a QMetry case ID (TC-XXXX), a Jira key (CIQ-XXXX), or a constructiviq.atlassian.net Jira/QMetry URL` | Claude reads the frontmatter `description` to decide when to invoke |
| Cursor | `.cursor/rules/qmetry-automation.mdc` with description + trigger globs | Cursor scans rule descriptions when an agent task begins |
| Antigravity | Workspace instruction / Knowledge file declaring the trigger pattern | Antigravity's agent loop reads workspace instructions per turn |

### Reference patterns the trigger parses

The trigger layer recognizes any of:

- `TC-1234`, `TC1234` — QMetry case ID (regex `TC-?\d+`)
- `CIQ-11316` — Jira issue key (regex `CIQ-\d+`)
- `https://constructiviq.atlassian.net/browse/CIQ-XXXX` — Jira URL
- `https://constructiviq.atlassian.net/jira/apps/<uuid>/<uuid>/Manage/TestCase?...projectKey=CIQ&...TC-1234` — QMetry app URL with embedded case ID
- Natural language: "automate CIQ-11316", "build automation for TC-1234"

Parsed reference maps to CLI flags: `--jira CIQ-XXXX`, `--qmetry TC-XXXX`, or both when both are present.

### Behavior after trigger

1. Trigger layer parses the reference and runs the CLI:
   `python -m ai_generator generate --jira CIQ-11316 --env QA` (or `--qmetry TC-1234`).
2. CLI writes `.ai-generator/<KEY>/` (`prompt.md` + structured artifacts).
3. AI tool loads `prompt.md` and follows its capability-conditional instructions — uses browser MCP if available, leaves LOCATOR stubs otherwise.
4. AI tool writes test class + page object, runs `mvn`, opens PR.

### Manual fallback

`@.ai-generator/<KEY>/prompt.md` always works for AI tools that don't pick up the trigger automatically, or when a developer wants explicit control.

## Framework changes (Java)

All changes are **additive** — existing tests compile unchanged.

### New files

**`ui-automation/src/test/java/com/ciq/ui/automation/testcases/AuthenticatedBaseTest.java`**

```java
package com.ciq.ui.automation.testcases;

import java.util.Map;
import org.testng.annotations.BeforeMethod;
import com.ciq.ui.automation.pageobjects.LoginPage;

/**
 * Parent for tests that require an authenticated session.
 * Logs in after BaseTest.setUp has initialized Playwright + page.
 * Pre-login tests (e.g. LoginPageTest) keep extending BaseTest directly.
 */
public class AuthenticatedBaseTest extends BaseTest {

    @SuppressWarnings("unchecked")
    @BeforeMethod(dependsOnMethods = "setUp", alwaysRun = true)
    protected void doLogin(Object[] data) {
        if (data == null || data.length == 0) return;
        Map<String, String> map = (Map<String, String>) data[0];
        new LoginPage()
            .doLogin(map.get("Username"), map.get("Password"), map.get("Subscription"))
            .clickContinueBtn();
    }
}
```

**`ui-automation/src/main/java/com/ciq/ui/automation/enums/TestSuite.java`**

```java
package com.ciq.ui.automation.enums;
public enum TestSuite { SMOKE, SANITY, REGRESSION }
```

**`ui-automation/src/main/java/com/ciq/ui/automation/enums/Environment.java`**

```java
package com.ciq.ui.automation.enums;
public enum Environment { ALL, DEMO, QA, PERF, PROD }
```

### Modified files

**`FrameworkAnnotations.java`** — two new fields with safe defaults:

```java
public @interface FrameworkAnnotations {
    String[] author();
    CategoryType[] category();
    TestSuite[] suites()         default {};
    Environment[] environments() default { Environment.ALL };
}
```

**`AnnotationTransformer.java`** — extended `transform` reads the new fields off the test method and:

- Adds TestNG groups for each suite (`"Sanity"`, `"Regression"`, …) and each env (`"env-QA"`, `"env-DEMO"`, …).
- If `-Denv=<X>` is set at runtime and the method's `environments` array doesn't include `<X>` or `ALL`, sets `annotation.setEnabled(false)` so it's skipped.

Net effect: developers declare suite/env once on `@FrameworkAnnotations`; the listener wires TestNG groups + env-skip behavior automatically.

### Example generated test

```java
@FrameworkAnnotations(
    author       = {"Ashok"},
    category     = { CategoryType.Submittals },
    suites       = { TestSuite.SANITY, TestSuite.REGRESSION },
    environments = { Environment.QA, Environment.DEMO }
)
@Test(priority = 1, groups = { "UITest" })
public void verifyStatusFilterApplies(Map<String, String> data) { ... }
```

## Refactor policy

Page-object-wide, scoped to files the generator touches:

| Trigger | Action | Constraint |
|---|---|---|
| New test needs a step that already exists in a touched page object | Reuse, do NOT duplicate | — |
| Touched page object has ≥2 near-duplicate blocks | Extract a private helper in the same file; route duplicates through it | Helper stays local |
| Untouched page objects | No changes | Future, separate PRs |
| Unused methods in a touched page object | Leave alone | No deletions |

**PR layout: two commits** — (1) refactor of touched page object; (2) new test class + new page object (if any). QA reviews each diff separately. Auto test-run covers both.

## Suite generator (`suite` subcommand)

```
python -m ai_generator suite --suite SANITY --env QA --out testng-sanity-qa.xml
```

Emits a TestNG suite XML that uses native group filtering:

```xml
<suite name="Sanity-QA" parallel="classes" thread-count="3">
  <listeners>
    <listener class-name="com.ciq.ui.automation.listeners.ListenersClass"/>
    <listener class-name="com.ciq.ui.automation.listeners.MethodInterceptor"/>
    <listener class-name="com.ciq.ui.automation.listeners.AnnotationTransformer"/>
  </listeners>
  <test name="Sanity-QA">
    <groups>
      <run>
        <include name="Sanity"/>
        <include name="env-QA"/>
      </run>
    </groups>
    <packages>
      <package name="com.ciq.ui.automation.testcases"/>
    </packages>
  </test>
</suite>
```

Run with `mvn -pl ui-automation test -DsuiteXmlFile=testng-sanity-qa.xml -Denv=QA`.

The existing `execute_windows-ui-automation.yml` workflow gets a new input `suite: choice [SMOKE, SANITY, REGRESSION, ALL]` that maps to `-DsuiteXmlFile=...`.

## Phasing

| # | Stage | Deliverable | Days |
|---|---|---|---|
| 0 | Pre-reqs | Save Jira API token; confirm QMetry base URL + key scope; obtain a sample Jira+QMetry pair from Sagar (per CIQ-11316 comment) | 1 |
| 1 | Framework additions | `AuthenticatedBaseTest`, `TestSuite` + `Environment` enums, 2 new fields on `FrameworkAnnotations`, extended `AnnotationTransformer`. Existing suite must stay green | 1 |
| 2 | Python CLI core | `jira_client`, `qmetry_client`, `framework_index`, `context_pack`, `refactor_planner`; README with per-tool usage | 3–4 |
| 3 | Suite generator | `suite` subcommand; workflow accepts a `suite` input | 1 |
| 4 | First end-to-end pilot | Run on the sample story → feed pack to Antigravity / Cursor → browser MCP captures selectors → test green → PR + auto-run evidence | 2 |
| 5 | Per-tool trigger layer | Ship discovery/trigger files for Claude Code (`.claude/skills/qmetry-automation/SKILL.md`), Cursor (`.cursor/rules/qmetry-automation.mdc`), and Antigravity (workspace instruction). All three parse QMetry/Jira references in chat and invoke the same CLI | 2 |
| 6 | POC report | CIQ-11316 deliverables 3–5: metrics + findings + feasibility recommendation | 1 |

Total ≈ 11 focused days; parallelizable in places (e.g., Phase 1 + early Phase 2 can run together).

## Error handling

| Failure | Detection | Behavior | User action |
|---|---|---|---|
| Missing creds at `~/.config/{jira,qmetry}/...` | Startup check | Exit `EX_CONFIG=78`; print expected path | Save key file |
| QMetry case ID 404 | API status | Warn, abort that fetch | Verify case ID |
| Jira story has no linked QMetry | Empty links | Warn, continue with story-only | Pass `--qmetry` explicitly |
| QMetry 429 (rate limit) | API status | Exponential backoff 1s / 4s / 16s, then fail loud | Wait / contact admin |
| Framework introspect parse error | Java-parse exception | Log + skip the file; note in pack | Manual review |
| Generated test fails first run | `mvn` exit ≠ 0 | Bundle output with PR; normal dev loop | Iterate |
| Refactor breaks an existing test | Suite goes red | Two-commit PR isolates the culprit commit | Revert refactor commit only |
| AI hallucinated locator | Element-not-found in run | Same as above | Fix locator |

## Metrics (CIQ-11316 deliverable #3)

Recorded per pilot story:

- **Manual baseline:** wall-clock for one QA to write the test from scratch (one-time on the pilot story).
- **AI-assisted:** wall-clock for CLI + AI tool generation + dev cleanup + first green run.
- **Lines generated vs hand-edited** after generation.
- **First-run pass:** yes / no.
- **Locator accuracy:** % usable as emitted. **Target ≥90%** on any browser-MCP-equipped tool (Antigravity, Cursor, Claude Code).
- **Step reuse rate:** % of QMetry steps mapped to existing page-object methods.
- **Refactor lines vs new test lines** (dedup payoff).

**Overall target at Phase 4 pilot: ≥50% effort reduction vs manual baseline.**

## Generator's own tests

- `pytest` + `responses` library mocking Jira + QMetry HTTP.
- Snapshot tests on `context_pack` output for a fixed input (catches prompt-formatting regressions).
- One real end-to-end smoke against the pilot story (Phase 4).

## Risks & open questions

| Risk / Question | Resolution path |
|---|---|
| **QMetry REST API base URL not yet confirmed** | Phase 0 — take from QMetry config screen ("Sample curl") or probe from CLI |
| QMetry API key scope (read-only? project-scoped?) | Phase 0 — hit a list endpoint, observe scope |
| AI-tool output variance (Cursor / Antigravity / Claude Code / Copilot / Gemini) | Auto-test-run gate in PR catches bad output before merge |
| Step matching uses `ExtentLogger.pass(...)` text as anchor — fragile if methods don't log consistently | Pack also includes full method source body — AI judges behavior, not just logs |
| `CategoryType` enum mixes feature + test-type values | Deferred — out of scope; tracked as future cleanup |
| Sample story pending from Sagar (CIQ-11316 comment) | Phase 0 blocker for Phase 4 pilot; **not** a blocker for Phases 1–3 build |

## Out of scope

- Repo-wide refactor of `CategoryType` enum.
- Pushing TestNG/JUnit results back into QMetry test cycles (separate ticket).
- Auto-merge or PROD environment generation.
- Replacing manual `workflow_dispatch` trigger with a Jira webhook (deferred follow-up).
