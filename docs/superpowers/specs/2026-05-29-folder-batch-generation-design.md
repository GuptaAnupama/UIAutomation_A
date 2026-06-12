# Plan G — Folder/Batch Generation — Design Spec

**Date:** 2026-05-29
**Ticket:** CIQ-11316 (POC extension)
**Author:** Ashok Kumar Sand
**Status:** Brainstorming approved — awaiting implementation plan via `writing-plans`
**Branch:** `poc-ai-automation-generator` (single POC branch; nothing merges to `develop`)

## Objective

Add a **folder/batch mode** to the skill so one command can generate context packs for every test case in a QMetry folder. The framework scan + vocabulary are computed **once** and shared across the batch — saving tokens, runtime, and QMetry round-trips — while each per-case pack keeps the Plan E confirm-mapping gate intact.

## Locked-in decisions

| # | Decision | Rationale |
|---|---|---|
| 1 | Output = **N per-case packs + one shared `_common.md`** under `.ai-generator/folder-<id>/`. | Shares the heavy reuse inventory + vocab; keeps per-case packs small; preserves the confirm-mapping gate per case. |
| 2 | Input = new **`generate-folder` subcommand** plus `parse` extracts folderId from URLs and emits `--folder <id>`. | Clean separation from single-case `generate`; trigger files route folder ids to the new command. |
| 3 | Skip rules (fixed): skip `isAutomated == true` and `steps.total == 0`; generate the rest. | Don't re-automate; don't try to translate empty step sets. Predictable defaults beat surprise flags. |
| 4 | Run summary: counts of **Generated / Skipped (no steps) / Skipped (already automated) / Errors**, plus `SKIPPED.md` and `summary.json`. Exit `2` if **all** cases were skipped/errored. | Visible, scriptable; CI can fail on "automated nothing." |
| 5 | Per-case errors are caught + recorded in `SKIPPED.md` (`error: <msg>`) — the loop continues. | One bad case must not abort the batch. |
| 6 | `_common.md` reflects the `--scope` of THIS run; per-case packs reference it via `../_common.md`. | Token-frugal AND consistent across the batch's cases. |

## Architecture & components

### Extended: `py/ai_generator/qmetry_client.py`

```
list_folder_cases(folder_id: int, project_id: int, creds, *,
                  include_child: bool = True,
                  page_size: int = 50, max_cases: int = 500) -> list[FolderCaseRow]
```
- Single `POST /testcases/search` body `{"filter":{"projectId":<id>,"folderId":<id>,"withChild":true}}` + query `fields=key,summary,id,isAutomated,customFields`.
- Paginates 50/page until `total` or `max_cases` reached; logs a warning at the cap.
- Returns lightweight dicts: `{"key", "id", "summary", "is_automated"}`.

### Extended: `py/ai_generator/parse_ref.py`

- Add regex `r"folderId=(\d+)"` → `ParsedRef.folder: Optional[str]`.
- `to_flags()` emits `--folder <id>` when present.
- Order: folder URL → `folder`; same input may still produce `--jira`/`--qmetry` if those patterns are also present.

### New: `py/ai_generator/batch_generator.py` (orchestrator)

Pure flow (I/O wrapped by callers):

```
batch_generate(folder_id, project_id, *, env, scope, scope_path, requires_login,
               out_root, repo_root) -> BatchSummary:
    rows = qmetry_client.list_folder_cases(folder_id, project_id, creds)

    # Shared work, ONCE
    paths = scope.resolve_scan_paths(scope, page=None, scope_path=scope_path, repo_root=repo_root)
    index = framework_index.build_index(paths)
    vocab_metas = framework_index.build_testgraph_index([TESTCASES_DIR])
    vocabulary = vocab.derive_vocabulary(vocab_metas)
    env_url = config.resolve_env_url(env)

    # Write shared file ONCE
    write_common_pack(out_dir=folder_out, env=env, env_url=env_url,
                     index=index, vocab=vocabulary, scope=scope)

    counts = {"generated": 0, "no_steps": 0, "already_automated": 0, "errors": 0}
    skipped = []

    for row in rows:
        if row["is_automated"]:
            skipped.append((row, "already automated")); counts["already_automated"] += 1; continue
        try:
            case = qmetry_client.fetch_case(row["id"], creds)
            if not case.steps:
                skipped.append((row, "no steps")); counts["no_steps"] += 1; continue
            plan = refactor_planner.plan(case, index, touched_class=None)
            write_case_pack(out_dir=folder_out / case.case_id,
                            case=case, refactor_plan=plan,
                            jira_story=None, env=env, env_url=env_url,
                            vocab=vocabulary, scope=scope,
                            prefilled_page=_derive_page_for_case(case),
                            prefilled_requirements=[])
            counts["generated"] += 1
        except Exception as e:
            skipped.append((row, f"error: {e}")); counts["errors"] += 1

    write_skipped_md(folder_out, skipped)
    write_summary_json(folder_out, counts, rows)
    return BatchSummary(counts=counts, out_dir=folder_out)
```

### New: `cli.generate-folder` subcommand

```
generate-folder --folder <id>
                [--project-id 10000]
                [--env qa|demo|perf|prod]      # same resolution chain as generate
                [--scope full|framework|scoped|manual]
                [--scope-path PATH]
                [--login]
                [--out .ai-generator]
```
- Missing `--folder` → usage error (argparse).
- Resolves `env` via `--env` → `config.read_automation_dev_env()` → fail-loud (matches Plan E/dev-env semantics).
- Prints the run summary; exits `0` if at least one case generated, `2` if all skipped/errored.

### Two new templates (split shared from per-case)

- `templates/prompt_batch_common.md.j2` — framework conventions, the (scope-limited) reuse-first method inventory grouped by class, vocabulary, locator strategy (test-id first, XPath fallback), action-vs-verification guidance, generation instructions. **Heavy content; written once per batch.**
- `templates/prompt_batch_case.md.j2` — per-case only: opens with `**See [\_common.md](../_common.md) for shared conventions and method inventory.**` then renders env URL, QMetry steps, pre-filled `pageUnderTest` + `requirementLinks`, the Graph-metadata follow-ups (sourced from `vocab`), and the "Confirm the mapping first" gate.

Single-case `generate` is **unchanged** — it keeps using `prompt.md.j2`.

### Trigger files

Add the routing rule (identical wording in all three so the sync test holds):

> **Folder URLs route to batch mode.** If `python -m ai_generator parse "<message>"` prints `--folder <id>`, run `python -m ai_generator generate-folder --folder <id>` and then walk the per-case packs one at a time (each keeps its confirm-mapping gate). A single `--jira`/`--qmetry` continues to use `generate`.

`test_trigger_files.py` gains an assertion that all three mention `generate-folder`.

## Boundaries

- `batch_generator` is the only place that knows about the folder loop. It re-uses `framework_index`, `scope`, `vocab`, `refactor_planner`, `qmetry_client`, `config` — no logic is duplicated.
- `write_common_pack` and `write_case_pack` are thin renderers; the templates carry the structure.
- The per-case pack contract is the same as today (Graph-metadata + Confirm-mapping) — the AI tool's behaviour is identical to single-case generation, just N times.

## Testing

- `qmetry_client.list_folder_cases`: `responses`-mocked `POST /testcases/search` (single page, multi-page, empty); body payload assertion; `max_cases` cap warning.
- `parse_ref`: folder URL → `--folder NNN`; `to_flags()` includes it; mixed inputs.
- `batch_generator.batch_generate`:
  - skip stepless (mocked `QmetryCase(steps=[])`)
  - skip `is_automated=True`
  - generate per-case packs for the rest
  - shared `_common.md` written **once** and contains methods + vocab
  - per-case `prompt.md` references `../_common.md`
  - `SKIPPED.md` + `summary.json` produced with correct counts
  - exit `2` when zero generated
  - one bad case (raises) doesn't abort the loop; logged in `SKIPPED.md`
- `cli generate-folder`: subcommand wires `--folder` through; missing `--folder` → usage error; env-resolution fail-loud path.
- `test_trigger_files`: all three mention `generate-folder`.

## Phasing (one plan, ordered)

1. `qmetry_client.list_folder_cases` + tests.
2. `parse_ref` folder-URL support + `--folder` flag + tests.
3. Two new templates (`prompt_batch_common.md.j2`, `prompt_batch_case.md.j2`).
4. `batch_generator.py` orchestrator (skip rules, summary, error handling) + tests.
5. `cli generate-folder` subcommand + tests.
6. Trigger files routing + sync-test assertion.
7. README + handbook (§5 CLI reference + §6 batch-mode note) + end-to-end smoke against folder 1500150.

## Risks & honest limits

- **Folder list pagination** at large `total`. Mitigation: 50/page loop, `max_cases=500` safety cap with a clear warning.
- **Per-case fetch dominates the cost** (versions + detail + steps = 3 calls each). Sequential is fine for tens, slow for hundreds. Parallelism is an explicit non-goal here.
- **`isAutomated` field availability** — currently `null` on the cases I sampled; skip-already-automated takes effect only when QA actually populates `Automated?`. We default to "not automated" when absent (i.e. generate), which is the safe choice for a POC.
- **`_common.md` drift** — re-running `generate-folder` overwrites the shared file. If an AI session is mid-walkthrough, that could surprise it. Handbook note: don't re-run the same folder while a chat is consuming its packs.

## Out of scope

- `--include-stepless` / `--include-automated` override flags — defer until the defaults prove insufficient.
- Parallel fetch of cases.
- A separate "folder index" mode (Approach C from brainstorming).
- Single-case `generate` behaviour or template (untouched).
- Writing anything back to QMetry (continues to be a hard rule for the whole skill).
