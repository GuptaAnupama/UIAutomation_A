# Proposal: Custom Fields in Jira & QMetry to Enable Better Test Authoring and Reuse

> **Status**: Draft for team review
> **Owner**: QA Automation Working Group
> **Date**: 2026-06-04
> **Related**: [Jira & QMetry Test-Readiness Quick Reference](./jira-qmetry-test-readiness.md)

---

## TL;DR

We propose adding a small number of **structured custom fields** to Jira
stories and QMetry test cases so that:

1. Information that today lives in free-text comments (feature flags, test data
   prerequisites, env-specific seeded state) becomes machine-readable.
2. Test cases can **compose and reuse** shared setup blocks instead of
   repeating the same 5-step login + nav prefix 53 times.
3. **Complex multi-step scenarios** can be orchestrated by linking primitive
   cases rather than copying paragraphs of steps.
4. Automation tooling (the `ai_generator` skill in this repo) can derive tests
   deterministically without humans hunting through Confluence comments.

Expected effort to roll out: **2 sprints** (1 to configure fields and train,
1 to migrate the top 100 cases). Expected ongoing payoff: **~30–40% reduction
in test-authoring time per case** and **dramatic drop in test flakiness** from
undocumented prerequisites.

---

## Why we need this

During the CIQ-10767 automation effort (May–June 2026), every cluster of
6–12 test cases required information not present in the linked Jira story
or QMetry cases. Cost summary:

| Hidden information | Where it actually lived | Cost to discover |
|---|---|---|
| Feature flag `MATERIAL_CSI_CLASSIFICATION` | Comment by dev, 4 scrolls down | ~30 min per first-time reader |
| Subscription / project where the flag is enabled | Same comment | Required reading 12 paragraphs to find |
| Test data: ≥2 Responsible Contractors needed | Not documented | Discovered only when test failed |
| TC-4908: spec says column hidden, product keeps it visible | Discovered only at automation time | ~45 min triage |
| Saved-state pollution from existing tests | Not documented; only by reading test code | ~20 min before each new test |
| Dependencies (e.g. TC-4884 assumes TC-4882 already works) | Implicit in the case order | Random failures when running cases out of sequence |

Each item is a **structured field** away from being a 5-second machine lookup.

---

## Proposed fields — Jira (on Story type)

| Field name | Type | Required | Purpose | Example |
|---|---|---|---|---|
| **Feature Flag(s)** | Multi-select picklist (synced with backend flag inventory) | Yes (or explicit "None") | The flag(s) gating the feature | `MATERIAL_CSI_CLASSIFICATION` |
| **Flag Default State** | Single-select (`on`, `off`, `n/a`) | Required if flags > 0 | Default in QA env | `off` |
| **Flag Enabled In** | Free text (subscription / project) | Required if default is `off` | Where dev tested it | `Subscription "Barton Malow", Project "Beaver Stadium"` |
| **Test Data Prerequisites** | Multi-line text | Optional | Bullet list of preconditions for testability | `≥2 Responsible Contractors on project` |
| **Behavioural Decisions** | Multi-line text | Optional | Design calls a reader can't infer from AC | `Unassigned group is pinned at END, not alphabetical` |
| **QA Manual Verification Status** | Single-select (`Not verified`, `Verified ✓`, `Spec vs product mismatch ⚠`) | Yes (before automation) | Has the AC been run by hand once? | `Verified ✓ 2026-06-02` |
| **Automation Tier** | Single-select (`Tier 1: gate`, `Tier 2: behaviour`, `Tier 3: edge`, `Manual only`) | Yes | Drives prioritisation | `Tier 1: gate` |
| **Design Link** | URL | Yes if UI work | Figma / Confluence | `https://figma.com/...` |

### Why these specifically

- **Feature Flag(s)** — solves the #1 pain point. Without it, every test
  author re-discovers the flag from scratch. With it, automation tooling
  reads `customfield_FEATURE_FLAGS` and wires the `withFeatureFlags()`
  override automatically.
- **Flag Default State + Enabled In** — tells the test author whether their
  account will see the feature at all, and where to point if not.
- **Behavioural Decisions** — captures design calls (e.g. "Unassigned is
  pinned at end") that are easy to miss when reading AC.
- **QA Manual Verification Status** — would have caught TC-4908's
  spec-vs-product divergence before automation effort went in.
- **Automation Tier** — instead of 53 unranked cases, prioritises the
  ~10 that gate the rest.

---

## Proposed fields — QMetry (on Test Case type)

| Field name | Type | Required | Purpose | Example |
|---|---|---|---|---|
| **Test Tier** | Single-select | Yes | Maps to Automation Tier | `Tier 2: behaviour` |
| **Setup Reference** | Link to another case (`Setup For`) | Optional | Reuse a shared setup case | "Setup: log in + open Materials log" |
| **Cleanup Reference** | Link to another case | Optional | Reuse a shared teardown | "Cleanup: remove created material" |
| **Test Data Profile** | Single-select (predefined profiles) | Yes | Named profile in `testdata.xlsx` | `Project03-Default` |
| **Feature Flag Override** | Multi-line text (key=value) | Optional | Per-case flag overrides | `MATERIAL_CSI_CLASSIFICATION=true` |
| **Depends On** | Link to other case(s) | Optional | This case assumes those have run | `TC-4882, TC-4883` |
| **Page Object Hint** | Free text | Optional | Helps automation tool find reuse | `MaterialsPage.GroupBy region` |
| **Verified Date** | Date | Yes (before automation) | Last manual run date | `2026-06-02` |
| **Rollback Required** | Boolean | Yes if write action | Indicates write action with cleanup | `Yes` |
| **Estimated Auto Effort** | Single-select (`<1h`, `1-4h`, `4h+`, `Defer`) | Optional | Sizes the automation work | `1-4h` |

### Why these specifically

- **Setup Reference / Cleanup Reference** — enables composition. Today, 53
  cases under CIQ-10767 all repeat the same 5-step "log in + open project +
  click Materials" prefix. With this field, one "Setup: Materials log open"
  case is referenced by all 53. Update once, update everywhere.
- **Test Data Profile** — solves the "activity 2999 hardcoded" anti-pattern.
  Each case names a profile (e.g. `Project03-GroupByEnabled`); the data lives
  in one Excel row, not 53.
- **Feature Flag Override** — lets the case itself declare its required
  flag state, instead of relying on env config. Pair this with the
  `FeatureFlagInterceptor` utility and the test becomes self-contained.
- **Depends On** — makes cross-case assumptions explicit. Today, TC-4884
  silently requires TC-4882 to work; with `Depends On`, automation can
  schedule tests in the right order.
- **Rollback Required** — would have flagged tests like
  `verifySubmittalBulkEditLinkWithActivity` (state pollution from prior runs)
  as needing teardown work.

---

## Understanding the Tier system

The **Automation Tier** (Jira) / **Test Tier** (QMetry) field is the single
biggest leverage point in this proposal — without it, 53 cases under one
story all look equally urgent and automation effort gets allocated by
guesswork instead of impact. Four values:

| Tier | Meaning | Example from CIQ-10767 | Implies |
|---|---|---|---|
| **Tier 1: gate** | If this fails, nothing downstream works | TC-4881 ("does Group By even exist?") | Automate FIRST. Runs on every PR. Failure blocks release. |
| **Tier 2: behaviour** | Verifies the feature works as the spec says | TC-4882 (group by RC), TC-4884 (alphabetical order) | Automate after Tier 1. Runs on every PR. Should pass before merge. |
| **Tier 3: edge** | Niche scenarios, boundary conditions | TC-4923 ("No Division group absent when all materials have valid divisions") | Automate when convenient. Nightly run. Informational, not blocking. |
| **Manual only** | Can't be reliably automated | TC-4912 ("PDF export handles grouping correctly" — file inspection fragile) | Stays manual. Don't waste effort. |

### Why it matters in practice

| Decision | Without tiers | With tiers |
|---|---|---|
| Which N cases to automate first? | Guesswork; usually pick the easiest | Burn down Tier 1 → Tier 2 → Tier 3 |
| How often to run in CI? | One pipeline, all-or-nothing | Tier 1 every PR, Tier 2 hourly, Tier 3 nightly |
| What blocks a release? | Any red test | Only Tier 1 red blocks; Tier 3 red is a warning |
| With 4 automation hours per week, what to do? | Try to do everything, finish nothing | Top-down by tier; finish what you start |

### Real distribution — CIQ-10767's 53 linked cases

| Tier | Approx count | Examples |
|---|---|---|
| Tier 1: gate | ~3 | TC-4881, TC-4882, TC-4883 |
| Tier 2: behaviour | ~25 | TC-4884, TC-4885, TC-4886, TC-4891–4898 |
| Tier 3: edge | ~20 | TC-4923 (No Division absent), TC-4924 (grouping with zero materials), TC-4929 (Division derivation variants) |
| Manual only | ~5 | TC-4911 (Excel export), TC-4912 (PDF export), TC-4913 (Division in export) |

If tiers were already on CIQ-10767 when automation started, we would not
have spent the same effort on TC-4908 (an edge case that turned out to
contradict the product) as on TC-4881 (the foundational gate). The tier
field would have pushed TC-4908 to the bottom of the queue.

### Who assigns the tier, when

| Phase | Owner | What they do |
|---|---|---|
| Story creation | PM | Proposes the tier per case, based on user impact |
| Test-case creation | QA | Confirms (or pushes back) when writing the case |
| Grooming meeting | All | Adjudicate disagreements; lock the value |
| Automation planning | Automation lead | Pulls cases by tier in order |

### How automation tooling uses it

The `ai_generator` skill would read the tier when planning a batch:

```
$ python -m ai_generator generate --jira CIQ-10767 --tier 1
   Found 3 Tier-1 cases linked. Proceeding.

$ python -m ai_generator generate --jira CIQ-10767 --tier 1,2
   Found 28 cases. Estimated ~6 hours of automation work. Proceed?
```

Today the skill grabs all 53 cases because there's no way to know which
ones gate the others — exactly the cost the tier field eliminates.

---

## How these fields enable reuse

### Pattern 1: Shared setup

```
TC-S001 (Setup-only case)
  Summary: "Open Material log with feature flag MATERIAL_CSI_CLASSIFICATION on"
  Steps:
    1. Log in as {Test Data Profile} user
    2. Open project {Test Data Profile} project
    3. Click Materials menu
  Feature Flag Override: MATERIAL_CSI_CLASSIFICATION=true

TC-4882 (Functional case)
  Setup Reference: TC-S001
  Steps:
    1. Select Group By > Responsible Contractor
    2. Expected: materials grouped under their RC names

TC-4883 (Functional case)
  Setup Reference: TC-S001
  Steps:
    1. Select Group By > Division
    2. Expected: materials grouped under their Division names
```

53 cases collapse to **1 setup case + 53 thin functional cases**. When the
login flow changes, you edit TC-S001 once.

### Pattern 2: Composable scenarios

```
TC-4928 (Complex — currently DEFERRED in automation)
  Summary: "Inline edit RC while grouped by RC"
  Setup Reference: TC-S001 (Materials log open)
  Composed Steps:
    1. Run TC-4882 setup (Apply Group By > Responsible Contractor)
    2. Re-enable Responsible Contractor column from column selector
    3. Inline edit a material's RC from A to B
    4. Verify the row moves to group B
    5. Run TC-CLEANUP-RC (restore original RC value)
  Rollback Required: Yes (uses TC-CLEANUP-RC)
```

The complex case **composes** primitives instead of duplicating their
content. When step 1's behaviour changes, TC-4882 is updated and all
composed cases pick it up.

### Pattern 3: Data-parameterised cases

```
TC-4882-DivisionVariant
  Inherits: TC-4882 (Group by RC)
  Override: Group By field = "Division"

TC-4882-NoneVariant
  Inherits: TC-4882
  Override: Group By field = "None"
```

Three QMetry cases share 90% of their content; only the parameter changes.

---

## How these fields enable more complex tests

### Multi-step orchestration

With **Depends On** + **Setup Reference**, complex test scenarios can be
expressed as a DAG of primitive cases:

```
TC-X (Apply filter + sort + group + verify state preserved)
  Depends On: TC-FILTER-STATUS (filter helper works)
  Depends On: TC-SORT-MATERIAL (sort helper works)
  Depends On: TC-4882 (group by works)
  Setup Reference: TC-S001
  Steps:
    1. Apply filter Status=Released (uses TC-FILTER-STATUS verb)
    2. Apply sort on Material Title (uses TC-SORT-MATERIAL verb)
    3. Apply Group By > Responsible Contractor (uses TC-4882 verb)
    4. Verify: each group only shows Released items, sorted by title
```

The test author writes 4 lines; the automation tool resolves the
dependency chain.

### Cross-feature scenarios

With **Feature Flag Override**, a test can declare exactly which flag
state it expects, regardless of env defaults:

```
TC-Y (Verify Division column NOT in Create panel even when flag is on)
  Feature Flag Override:
    MATERIAL_CSI_CLASSIFICATION=true
  Steps:
    1. Open Add Material dialog
    2. Expected: Division field absent
```

The same test runs in any env: it asserts the post-condition regardless of
where the env defaults sit.

---

## Implementation plan

### Phase 1 — Field setup (1 sprint)

| Task | Owner | Effort |
|---|---|---|
| Configure 8 Jira custom fields on Story screen | Jira admin | 2 days |
| Configure 10 QMetry custom fields on Test Case screen | QMetry admin | 2 days |
| Update the Definition of Ready in the QA wiki | QA Lead | 1 day |
| Add field references to story templates in Jira | PM Lead | 1 day |
| Sync the feature-flag picklist with the BE inventory of `get_product_entitlements` | Dev (BE) | 1 day |
| Update `docs/jira-qmetry-test-readiness.md` to reference the new fields | Automation Working Group | 0.5 day |

### Phase 2 — Pilot + migration (1 sprint)

| Task | Owner | Effort |
|---|---|---|
| Backfill fields on 10 recently shipped stories | PM Team | 3 days |
| Backfill fields on top 100 QMetry cases (Tier 1+2) | QA Team | 5 days |
| Update `ai_generator` skill to read new fields and skip the "discover manually" path | Automation Working Group | 3 days |
| Pilot: run one full cluster (e.g. Cluster J) using only the new field metadata | Automation Working Group | 2 days |
| Retrospective + refine | All | 1 day |

### Phase 3 — Steady state

- New stories REQUIRED to have Feature Flag + Verified status before Sprint Review
- New test cases REQUIRED to have Test Tier + Setup Reference + Rollback Required before review
- Quarterly review of the feature-flag picklist against current BE state

---

## Before & after — a real case

### CIQ-TC-4881 today

> **Summary**: Verify Group By option is available with Division and Responsible Contractor
>
> **Steps**:
> 1. Navigate to the Material log page.
> 2. Locate the Group By control.
> 3. Click/open the Group By control.
>
> **Expected**: The Group By control is visible and lists exactly two options: "Division" and "Responsible Contractor" in alphabetical order.

To automate this, the test author had to:

1. Read the story description (12 paragraphs) to discover the feature flag.
2. Read a comment by Chinmay Joshi to find the project where it's enabled.
3. Run the case manually first to discover that the product also shows "None" (so QMetry's "exactly two" is wrong; UI shows three).
4. Figure out that the test account doesn't have access to Beaver Stadium.
5. Spike a feature-flag-override mechanism.

**Total time before any code was written: ~3 hours.**

### CIQ-TC-4881 with the proposed fields

> **Summary**: Verify Group By option is available with Division and Responsible Contractor
> **Test Tier**: Tier 1: gate
> **Setup Reference**: TC-S001 (Material log open)
> **Test Data Profile**: Project03-Default
> **Feature Flag Override**: `MATERIAL_CSI_CLASSIFICATION=true`
> **Depends On**: (none — gating case)
> **Verified Date**: 2026-05-29
> **Page Object Hint**: `MaterialsPage.GroupBy`
>
> **Steps**:
> 1. Locate the Group By control.
> 2. Open the Group By control.
>
> **Expected**:
> - The control is visible.
> - The options list includes "Division" and "Responsible Contractor" (other options like "None" may also be present).
> - The named options are in alphabetical order relative to each other.

**Total time to automate: ~45 minutes.**

---

## Migration of existing cases

For the ~3,000 existing QMetry cases:

- **Tier 1 (gating cases — ~50)**: backfill all fields in week 1 of Phase 2.
- **Tier 2 (behaviour cases — ~500)**: backfill incrementally as cases come up for re-execution or automation.
- **Tier 3 (edge cases — ~2,500)**: defer; field is optional for these until a re-run is requested.
- **Existing automated tests in the Java suite**: update inline as we touch them for other reasons. Do not pause to do a mass migration.

The cost of not backfilling old cases is low (they still work; they just don't benefit from automation tooling). The cost of NOT having the fields on new cases is high (continues today's discovery overhead).

---

## Open questions for review

1. **Field picklist values for Feature Flag** — sync with `get_product_entitlements` API at field-config time, or curate manually?
2. **QMetry's link types** — does QTM4J support custom link types like "Setup For" and "Cleanup For", or do we use generic Jira issue link types?
3. **Test Data Profile** — store the profile names in QMetry, or maintain a single source of truth in `testdata.xlsx` and reference rows by key?
4. **Backwards compatibility** — for the 3,000 existing cases without these fields, the automation tool should fall back to today's behaviour (read description, prompt for missing info). Acceptable?
5. **Reporting** — should the Jira dashboard surface "Stories with missing Verification Status" as a backlog hygiene metric?

---

## References

- This repo: `docs/jira-qmetry-test-readiness.md` — the upstream quick reference
- This repo: `docs/ai-generator-handbook.md` — how the automation tool consumes these contracts
- This repo: `py/ai_generator/templates/prompt.md.j2` — the AI's pre-flight check that will read the new fields
- INVEST criteria, Atlassian's "Writing testable acceptance criteria"
- The CIQ-10767 automation effort summary (see commits `4e78339` through `3c26d32` on branch `poc-ai-automation-generator`)

---

*Draft. Open to revision after team review. Pair with the test-readiness quick reference for a complete picture.*
