# Plan D — Test Dependency Graph & Impact Execution — Design Spec

**Date:** 2026-05-25
**Ticket:** CIQ-11316 (POC extension)
**Author:** Ashok Kumar Sand
**Status:** Brainstorming approved — awaiting implementation plan via `writing-plans`
**Branch:** `poc-ai-automation-generator` (single POC branch; nothing merges to `develop`)

## Objective

Turn the pile of generated Playwright tests into a **connected test graph** so we can answer one question fast and correctly: *"given a change, which tests must run?"* — and emit a runnable TestNG suite of exactly those tests.

Core deliverable: **impact selection + dynamic suite**. Given a changed component/page, a Jira issue, or an explicit changed-component list, traverse the dependency graph and produce a TestNG suite of the impacted tests.

This is an extension of the AI automation generator POC (Plans A–C). It reuses the `py/ai_generator/` package.

## Locked-in decisions

| # | Decision | Rationale |
|---|---|---|
| 1 | Metadata is **hybrid**: QMetry custom fields are the human source of truth, mirrored into Java annotations. The Plan D **engine reads from the annotations** (the mirrored copy). | QA authors in QMetry; the engine stays offline/fast by reading the repo. |
| 2 | Core deliverable = **impact selection + dynamic TestNG suite**. | Highest practical payoff ("one change → run all dependents"). |
| 3 | Entry points = **component/page name(s)**, **Jira key**, or **explicit `--changed-components` list**. No product-repo inspection. | Product code lives in a separate repo; the engine is *told* what changed (by a human, Jira, or the product repo's CI). |
| 4 | Scope = **engine only**. Graph metadata read from a new `@TestGraph` annotation. The QMetry-custom-field → annotation **mirror pipeline is deferred** to a later plan. | Self-contained, testable now, no QMetry-admin dependency. |
| 5 | Approach = **pure Python** in `py/ai_generator/`, hand-rolled graph (no new dependency). | Reuses `framework_index` + `suite_builder`; offline; CI-friendly; supports the git-independent entry points. |
| 6 | **Dependency is on a test's ACTION/execution steps (state), never its verification/assertions.** | A dependent needs the *state* a prerequisite establishes, not its assertion outcome. |

## Why not the alternatives

- **TestNG-native (`dependsOnMethods` + listener):** can't resolve a *page* or *git-independent component* entry point (only knows what the JVM loaded), can't emit a standalone suite, and — critically — `dependsOnMethods` **skips a test when its prerequisite's assertion fails**, which is exactly the action-vs-verification coupling decision #6 rejects.
- **External graph DB / Neo4j + viz:** powerful but heavy infra for a POC; visualization was scoped as a later concern.

## Architecture & components

A new **`@TestGraph`** annotation carries graph metadata, kept separate from `@FrameworkAnnotations` (reporting/suite/env) so each annotation has one responsibility.

```java
@TestGraph(
    pageUnderTest = "LoginPage",
    pagesTouched  = {"LoginPage"},
    dependsOn     = {},                 // test refs whose ACTION steps must run first
    produces      = {},                 // state/data artifacts created by action steps
    consumes      = {},                 // state/data artifacts required
    requirementLinks = {"CIQ-11316"},   // Jira keys
    precondition  = "App reachable at QA URL",
    postcondition = "User remains on Login page"
)
```

| Module | New/extend | Role |
|---|---|---|
| `framework_index.py` | extend | Also parse `@TestGraph` + relevant `@FrameworkAnnotations` fields off each test class/method into the index. |
| `dependency_graph.py` | new | Build an in-memory directed graph from the index. Pure data-structure logic, no I/O. |
| `impact.py` | new | Resolve a seed from an entry point; reverse-traverse to the impacted test set. Pure traversal over the graph. |
| `suite_builder.py` | extend | Add "explicit class list" mode (emit a suite listing impacted classes by name), alongside the existing group-filtered mode. |
| `cli.py` | extend | New `impact` subcommand (I/O + wiring). |

**Java side:** add the `@TestGraph` annotation type and a fixture test class using it. No QMetry round-trip in this plan.

Unit boundaries: `framework_index` emits a serializable index; `dependency_graph` is pure structure (trivially testable); `impact` is pure traversal; `suite_builder`/`cli` own I/O. Each is independently testable.

## Graph model

Built by `dependency_graph.py` from the indexed `@TestGraph` data. **Edges are built from action steps (state), excluding verification.**

| Node types | |
|---|---|
| `TestCase` | a generated test class/method |
| `Page` | a UI page/component under test |
| `DataArtifact` | a state/data token produced/consumed by action steps (e.g. `projectId`) |
| `Requirement` | a Jira issue (CIQ-XXXX) |

| Annotation field | Edge |
|---|---|
| `pageUnderTest` / `pagesTouched` | `TestCase --touches--> Page` |
| `dependsOn` | `TestCase --dependsOn--> TestCase` (on action/state, see Action-vs-verification) |
| `produces` | `TestCase --produces--> DataArtifact` |
| `consumes` | `DataArtifact --consumedBy--> TestCase` |
| `requirementLinks` | `TestCase --covers--> Requirement` |

`precondition`/`postcondition` are stored as node attributes (text). Structured `entryState`/`exitState` edges are a **future** path-resolution concern, not built here.

The graph keeps a **reverse adjacency** for impact traversal. Construction is cycle-safe (visited-set).

## Action-vs-verification (decision #6) — how it works

A QMetry step has an **action** (`stepDetails`) and a **verification** (`expectedResult`). Only the **action** half establishes state.

1. **Edge semantics:** a `dependsOn` / `consumes` edge consumes the prerequisite's **action-step effects only**; its `expectedResult` assertions are excluded from the dependency contract.
2. **Implementation:** dependencies are **not** expressed via TestNG `dependsOnMethods` (which skips on a prerequisite's assertion failure). Instead, the depended-on **action steps are extracted into a reusable setup flow** (a page-object method / shared step) that the dependent runs in `@BeforeMethod` to reach the required state. Assertions stay only in `@Test` bodies, never in the setup path. (Same pattern as `AuthenticatedBaseTest.doLogin`: it performs the login actions; it does not assert the login page title.)
3. **Impact precision:** a change touching **only a test's verification** (`expectedResult`) does **not** ripple to dependents — their setup is unaffected. Only **action-step / state changes** ripple. The index tags each step action-vs-verification so the impact engine ripples on action/state changes but not verification-only changes.

## Impact algorithm (`impact.py`)

1. **Resolve seed node(s)** from the entry point:
   - `--component LoginPage` → `Page("LoginPage")` (+ class-name / `pageUnderTest` fuzzy fallback for un-annotated tests).
   - `--jira CIQ-XXXX` → `Requirement("CIQ-XXXX")`.
   - `--changed-components A,B` → multiple `Page` nodes.
2. **Reverse-traverse (BFS, cycle-safe)** to collect impacted `TestCase`s:
   - tests that `touches` a changed Page,
   - tests that `cover` the Requirement,
   - transitively, any test that `dependsOn` an impacted test, and any test that `consumes` a `DataArtifact` produced by an impacted test (ripple along chains, **action/state only**).
3. **Result** = deduped, stable-ordered list of impacted test classes (+ methods), each annotated with the path that linked it (for `--print`).

## CLI & output

```bash
python -m ai_generator impact --component LoginPage --out ui-automation/testng-impact.xml
python -m ai_generator impact --jira CIQ-11316 --out testng-impact.xml
python -m ai_generator impact --changed-components LoginPage,DashboardPage --env QA --out testng-impact.xml
python -m ai_generator impact --component LoginPage --print     # list impacted tests + linking path; no XML
```

- Output XML lists impacted classes explicitly (extended `suite_builder`), runnable with
  `mvn -pl ui-automation test -DsuiteXmlFile=testng-impact.xml -Denv=QA`.
- `--print` lists impacted tests and *why* each was selected.
- **Non-zero exit** if the seed resolves to zero nodes (CI flags "unknown component").

## Testing

`pytest`, same style as Plan B:
- `dependency_graph`: edges built correctly from a hand-built index; cycle safety; missing-metadata nodes; action-only edge construction.
- `impact`: table-driven — seed by component / Jira / changed-list → expected impacted set, including transitive `dependsOn` + `produces/consumes` ripple; degradation case (un-annotated test matched by name); verification-only change does NOT ripple.
- `suite_builder` explicit-class mode: snapshot of emitted XML.
- `cli impact`: `--print` output + non-zero exit on unknown seed.
- One Java fixture test class annotated with `@TestGraph` to cover `framework_index` parsing against real annotation syntax.

## Phasing (single plan, ordered)

1. Java `@TestGraph` annotation type + a fixture test class using it.
2. Extend `framework_index` to parse `@TestGraph` (and step action/verification tagging).
3. `dependency_graph` builder (TDD).
4. `impact` traversal + seed resolution (TDD).
5. `suite_builder` explicit-class mode (TDD).
6. `cli impact` subcommand (TDD).
7. README + worked example (impact of `LoginPage` → impacted suite).

## Risks & honest limits

- **Metadata coverage** — impact quality tracks `@TestGraph` coverage. Mitigation: the generator auto-fills `pageUnderTest`/`pagesTouched`/`requirementLinks` for new tests; the class-name/page degradation heuristic catches un-annotated legacy tests so they aren't silently missed.
- **Component naming drift** — the changed-component input must match `pageUnderTest`. Mitigation: normalize (case-insensitive, strip "Page"); `--print` surfaces what matched.
- **No product-repo signal yet** — someone/something supplies the changed component or Jira key (by design — no product-repo coupling). The product-repo CI bridge is a future plan.
- **`dependsOn` accuracy** — wrong/missing edges → over/under-selection. The auto-test-run + human PR review still gate anything before merge, so mis-selection is recoverable.

## Out of scope (future plans)

- QMetry custom-field → annotation **mirror pipeline** (the authoring side of the hybrid flow).
- **Path resolution / state machine** (`entryState`/`exitState` chaining to reach a target state).
- **Looped scenario execution** (dataset × condition matrix).
- **Graph visualization.**
- Product-repo CI **bridge** that posts changed components automatically.

## Appendix — QMetry fields to set up (authoring side, can be done in parallel)

Creating these is **not** a blocker for building Plan D (the engine reads `@TestGraph`). They are the QMetry authoring side that the deferred mirror pipeline will read.

**Reuse QMetry native QTM4J fields (do not recreate):**

| Native field | Use for | Maps to |
|---|---|---|
| Precondition (built-in) | required state before the test | `precondition` |
| Components | page/feature area | `pageUnderTest` (if it fits the Components taxonomy) |
| Labels | `smoke`/`sanity`/`regression`, risk, team | `suites` / `labels` |
| Linked Requirements (Jira) | the Jira story/bug the test covers | `requirementLinks` |
| Parameters / Test Data | dataset rows for looped conditions | `dataSet` (future) |

**Custom fields to create (Test Case scope):**

| # | Field | QMetry type | Example values | Maps to | For |
|---|---|---|---|---|---|
| 1 | Page Under Test | Dropdown (single) | LoginPage, DashboardPage, ProjectPage, SubmittalsPage, MaterialsPage, SettingsPage, SchedulePage, DateBlockPage | `pageUnderTest` | Plan D |
| 2 | Pages Touched | Multi-select | same list | `pagesTouched` | Plan D |
| 3 | Depends On | Text (single-line) | `CIQ-TC-12, CIQ-TC-19` | `dependsOn` | Plan D |
| 4 | Produces | Multi-select / Text | `projectId`, `submittalId` | `produces` | Plan D ripple |
| 5 | Consumes | Multi-select / Text | same vocabulary | `consumes` | Plan D ripple |
| 6 | Postcondition | Text Area | "Submittal left in Draft" | `postcondition` | Plan D (attr) |
| 7 | Entry State *(optional)* | Multi-select | `LoggedIn`, `ProjectCreated`, `SubmittalCreated` | `entryState` | Future |
| 8 | Exit State *(optional)* | Multi-select | same state vocabulary | `exitState` | Future |

**Minimum to start (impact):** #1, #2, #3 + native Components/Labels/Linked-Requirements. #4–#6 enable chain ripple; #7–#8 are for the future path/loop plan. Keep dropdown vocabularies controlled and match Page names exactly to the Java page-object class names — free-text drift is the main thing that breaks graph matching.
