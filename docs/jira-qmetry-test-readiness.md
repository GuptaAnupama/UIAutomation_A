# Jira & QMetry — Test-Readiness Quick Reference

> One-page contract for what Jira tickets and QMetry test cases must
> contain so the next test author (human or AI) can do the work in minutes
> instead of hours. Drafted from the CIQ-10767 automation effort, May–June 2026.

**Flow**: PM writes story → Dev grooms/implements → QA writes test cases → Automation derives tests → CI runs.
Each handoff is a contract — incomplete upstream artifacts become test flakiness, rework, or both.

---

## Jira ticket — what the PM owes everyone downstream

```
## Objective
<one paragraph of the user-facing outcome — why now>

## In scope / Out of scope
- bullet lists, explicit

## Feature flag
- Name: <FLAG_NAME or "none">
- Default state in QA: <on / off>
- Enabled where: <subscription, project>
- Disabled where: <which test account / project does NOT have it>

## Test data prerequisites
- <e.g. "≥2 Responsible Contractors on the project">
- <e.g. "≥1 material with Spec Section mapped to CSI Masterlist">

## Behavioural decisions worth flagging
- <each design call a reader could not infer from the AC>

## Acceptance criteria
1. Given <state>, when <action>, then <observable>.
2. ...

## Links
Confluence design | Figma | Related/Blocks tickets
```

**Never omit** the Feature Flag section. If there's no flag, write `none`. The cost of "obvious to me" is hours for the next person.

---

## QMetry test case — what QA owes the test author

```
Summary: <verb-led, one-sentence intent>

Linked Jira: CIQ-XXXXX  (via QTM4J requirement link, not in description text)

Precondition:
- User role / project / subscription
- Feature flag state
- Data prerequisites
- Starting screen state

Steps:                                    Single action ➜ single observable
| # | Action          | Expected         | Data ref     |
| 1 | <one verb>      | <one observable> | row in xlsx  |
| 2 | ...                                                  |

Postcondition / cleanup:
- <undo any write actions>

Verified against:
- Env / date last manually run / build
```

---

## Definition of Ready (gate before automation)

A case is Ready for Automation when **all** are true:

- [ ] Linked Jira has feature flag + default state + test-data prereqs in its description.
- [ ] Precondition names the user, project, subscription, flag state, data state.
- [ ] One action per step. One observable per expected. No combined assertions.
- [ ] Test data lives in a row reference, not hardcoded in step text.
- [ ] **Manually run end-to-end** in the target env and dated under "Verified against".
- [ ] Write actions have a documented rollback step.
- [ ] Dependencies on other cases are explicit (or the case is independent).

Missing any item → push back to QA before writing code.

---

## Anti-patterns (real CIQ examples we hit)

| Pattern | Real example | Prevention |
|---|---|---|
| Feature flag in dev comment, not description | `MATERIAL_CSI_CLASSIFICATION` on CIQ-10767 — hidden 4 scrolls down | PM template's "Feature flag" section is mandatory |
| QMetry case asserts behaviour the live product doesn't deliver | TC-4908: spec says grouped column hidden; live product keeps it visible | "Manually verified once" checkbox before automation |
| Hard-coded test data in step text | "Click on Activity 2999" in existing Submittals test | All values in xlsx rows or case-level data table |
| Combined step + expected | "Apply Group By and verify count + alphabetical + hidden column" | Split into N cases — each can pass/fail independently |
| Cross-case dependency without a link | TC-4884 silently assumes TC-4882 already works | Add a `Depends On` link or tier label (`Tier 1 gate`, `Tier 2 behaviour`, `Tier 3 edge`) |
| Saved user state masquerading as "default" | Test account column preferences differ from a fresh user | Document the test account state OR reset between runs |

---

## The contract at a glance

| PM writes | QA writes | Automation expects |
|---|---|---|
| Outcome | Scenario | Both, plus reuse map |
| Feature flag + default state | Precondition (env, project, flag, data) | Override path if flag is off |
| Test data prereqs | One action per step, one observable per expected | Mechanical mapping |
| Behavioural decisions | Postcondition / cleanup | Teardown script |
| Acceptance criteria | Manually verified once + date | Pre-flight live check |
| Links to design + related tickets | Linked Jira (QTM4J requirement) | Auto-discovery of linked cases |

When each role keeps their half, the test runs reliably in CI and the suite grows without becoming a maintenance burden.

---

*Drafted 2026-06-03 from CIQ-10767. Open to revision after team review.*
*See `docs/ai-generator-handbook.md` for how the automation tool consumes these contracts.*
