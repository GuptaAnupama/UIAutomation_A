# Plan F — Prompt-Driven Graph Metadata + Auto-Derived Vocabulary — Design Spec

**Date:** 2026-05-27
**Ticket:** CIQ-11316 (POC extension)
**Author:** Ashok Kumar Sand
**Status:** Brainstorming approved — awaiting implementation plan via `writing-plans`
**Branch:** `poc-ai-automation-generator` (single POC branch; nothing merges to `develop`)

## Objective

Source the `@TestGraph` dependency metadata (`pageUnderTest`, `pagesTouched`, `produces`, `consumes`, `dependsOn`) by **pre-filling what the CLI can infer and asking the developer the rest as follow-up questions at generation time** — instead of adding and back-filling QMetry custom fields. Keep tag spelling consistent via a vocabulary **auto-derived from existing `@TestGraph` annotations** (no separate vocab file).

This removes the QMetry-side burden entirely: no new QMetry fields, no back-filling 4,500 cases, no QA discipline. The impact engine already reads `@TestGraph` annotations (not QMetry), so prompting → annotation produces the identical end state.

## Locked-in decisions

| # | Decision | Rationale |
|---|---|---|
| 1 | Vocabulary is **auto-derived from existing `@TestGraph` annotations** — no file. | New tags become vocabulary the moment their test is committed; nothing extra to maintain. |
| 2 | CLI **pre-fills `pageUnderTest` + `requirementLinks`**; the follow-up **asks `produces` / `consumes` / `dependsOn` / extra `pagesTouched`**, suggesting from the vocabulary. | Pre-fill what's mechanical; ask only what a human knows. |
| 3 | Prompting lives in the **pack instructions + trigger files** (the CLI is non-interactive; the AI tool asks). Answers are written into **`@TestGraph`** via the existing Plan E "Confirm the mapping first" gate. | Reuses what's built; no interactive CLI. |
| 4 | **No QMetry custom fields** for graph metadata. Keep reading the existing `Sanity Suite` / `Regression Suite` (QA-owned) and never write `Automated?`. | The whole point — avoid QMetry schema + migration burden. |
| 5 | **Two scans** in `generate`: the **reuse inventory** is scope-limited (Plan E, token-controlled); the **vocabulary** always scans the whole `testcases/` dir. | Suggestions must reflect all existing tags regardless of `--scope`; the vocab scan is cheap (annotations only, no method bodies). |

## Architecture & components

### New: `py/ai_generator/vocab.py` (pure)

```python
@dataclass
class Vocabulary:
    pages: list[str]        # sorted, unique
    produces: list[str]
    consumes: list[str]
    depends_on: list[str]
    def to_dict(self) -> dict: ...

def derive_vocabulary(metas: list[TestGraphMeta]) -> Vocabulary:
    # pages = union of every pageUnderTest + pagesTouched
    # produces / consumes / depends_on = union of those fields across metas
    # each sorted + de-duplicated; empty metas -> empty lists
```
No I/O — operates on `TestGraphMeta` objects produced by `framework_index.build_testgraph_index`.

### Modified: `py/ai_generator/cli.py` (`generate`)

1. **Pre-fill:** `page = _derive_page_name(...)` (exists from Plan E); `requirement_links = [args.jira] if args.jira else []`.
2. **Derive vocabulary:** `metas = framework_index.build_testgraph_index([<testcases_dir>])`; `vocab = vocab.derive_vocabulary(metas)`. This scan is independent of `--scope` (always the full `testcases/` dir).
3. Pass `prefilled_page`, `prefilled_requirement_links`, and `vocab` into `context_pack.write_pack(...)`.

### Modified: `context_pack.write_pack` + `prompt.md.j2`

- New args: `prefilled_page: Optional[str]`, `prefilled_requirements: list[str]`, `vocab: Vocabulary`.
- Replace the current generic "add a class-level `@TestGraph`" instruction with a **`## Graph metadata for @TestGraph`** section:
  - **Pre-filled (verify):** `pageUnderTest`, `requirementLinks`.
  - **Ask the developer (suggest from vocabulary; new tags allowed):** `Produces?`, `Consumes?`, `Depends On?`, `Extra Pages Touched?` — each rendering the matching `vocab` list as suggestions.
  - A note that a new tag is fine and becomes vocabulary once the test is committed.
- Renders correctly when `vocab` is empty (suggests nothing, still asks).
- The existing **"Confirm the mapping first"** block (Plan E) still gates code-writing on the developer confirming the final values.

### Modified: trigger files (`.claude/skills/...`, `.cursor/rules/...`, `AGENTS.md`)

Extend the confirm step: *"Ask the graph-metadata follow-ups (Produces / Consumes / Depends On / extra Pages Touched), suggesting from the vocabulary in the pack; a new tag is fine. Write the confirmed values into the class-level `@TestGraph`."* `test_trigger_files.py` gains an assertion that all three mention the graph follow-up.

## Testing

- `vocab.py`: `derive_vocabulary` unions pages (pageUnderTest+pagesTouched), produces, consumes, depends_on; dedups + sorts; empty metas → empty lists.
- `cli generate`: pre-filled `requirementLinks` = `[jira]` with `--jira`, `[]` without; vocabulary derived from the testcases dir is passed to the pack.
- `context_pack`: renders the Graph-metadata section with pre-filled page + vocab suggestion lists; renders with empty vocab (still asks, suggests nothing).
- `test_trigger_files`: all three mention the graph follow-up.

## Phasing (one plan, ordered)

1. `vocab.py` + tests.
2. `cli generate`: pre-fill `requirementLinks` + derive/pass vocabulary (page pre-fill already exists from Plan E).
3. `context_pack`/`prompt.md.j2`: Graph-metadata section (pre-filled + follow-ups + vocab lists), replacing the old generic `@TestGraph` instruction; tests.
4. Trigger files + sync-test assertion.
5. README note.

## Risks & honest limits

- **Tag drift via "add new"** — a typo creates a phantom tag. Mitigation: the suggestion list nudges reuse; the confirm-mapping step is a human check; and because the vocabulary is derived live, a typo affects only that one test until corrected — no persistent bad file to clean up.
- **Cold start** — an empty repo has an empty vocabulary, so the earliest tests get no suggestions. Mitigation: expected and self-healing; the 8 backfilled existing tests already seed pages + `project` / `submittal` / `material` / `schedule`.
- **Whole-`testcases` vocab scan each run** — grows with the suite but is cheap (parses only `@TestGraph` blocks, not bodies). Fine at thousands of files.

## Out of scope

- Adding Produces/Consumes/Page custom fields in QMetry (explicitly rejected — replaced by this plan).
- Writing any value back to QMetry (the skill stays read-only; `Automated?` remains a QA-only gate).
- A persisted vocab file (rejected — derived live from annotations).
- Path resolution / loop execution / visualization (still future, per Plan D).
