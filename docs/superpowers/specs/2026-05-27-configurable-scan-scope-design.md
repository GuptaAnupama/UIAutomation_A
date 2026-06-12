# Plan E — Configurable Scan Scope & Mapping Mode — Design Spec

**Date:** 2026-05-27
**Ticket:** CIQ-11316 (POC extension)
**Author:** Ashok Kumar Sand
**Status:** Brainstorming approved — awaiting implementation plan via `writing-plans`
**Branch:** `poc-ai-automation-generator` (single POC branch; nothing merges to `develop`)

## Objective

Make the generator's framework scan **optional and scope-selectable** so it's token-efficient and fits teams with different setups, and put a **human confirm/correct step** on the reuse + dependency mapping before any code is written.

Today `generate` always scans the whole `pageobjects` tree and embeds a ~197 KB method inventory in every pack — token-heavy and one-size-fits-all. Plan E lets the developer pick how much to scan per run and confirm the mapping the tool proposes.

## Locked-in decisions

| # | Decision | Rationale |
|---|---|---|
| 1 | Four modes: **full / framework / scoped / manual**. | Covers everything from "scan all" to "no scan, I'll map it." |
| 2 | Mode is chosen by the **AI tool asking the developer**, then passed to the CLI as `--scope`. CLI also accepts the flag directly (CI). | The "prompt" lives in the chat where the developer already works; CLI stays scriptable. |
| 3 | Default (no `--scope`) = **scoped to the touched page's files**, falling back to `framework` if no page can be determined. | Smallest relevant scan by default — token-frugal. |
| 4 | **Confirm-mapping in all modes:** the AI presents the proposed step→method mapping + `@TestGraph` edges and waits for confirm/correction before writing code. Manual mode starts from an empty mapping. | Developer keeps control; corrections always win. |
| 5 | `impact` is **unaffected** — it always scans the framework (needs the whole graph). Scoping is a `generate`-only concern. | Different command, different purpose. |
| 6 | Implementation = **Approach A**: a pure `scope.py` resolver + `framework_index` taking `roots: list[Path]`. | Actually reduces scanning (the real token lever); keeps modules pure. Rejected Approach B (post-scan filter) because it still does the expensive scan. |

## The modes

| Mode | Scans | Pack contents |
|---|---|---|
| `full` | whole framework src (`pageobjects/` + `testcases/`) | full reuse inventory + pre-computed matches |
| `framework` | convention dirs (`pageobjects/`, `testcases/`) | inventory limited to those dirs |
| `scoped` | `--scope-path PATH` (a package/folder/file) | inventory limited to that path |
| `manual` | nothing | **no** inventory/matches; instructs the AI to build the mapping *with* the developer |
| *(default)* | the page-under-test's files (`<Page>.java` + `<Page>Test.java`), else `framework` | narrowest relevant inventory |

## Architecture & components

### New: `py/ai_generator/scope.py` (pure)

```python
def resolve_scan_paths(mode, *, page=None, scope_path=None, repo_root) -> list[Path]:
    # full      -> [<ui-automation>/.../pageobjects, .../testcases]
    # framework -> [pageobjects/, testcases/]
    # scoped    -> [Path(scope_path)]              (caller validates presence)
    # manual    -> []
    # None      -> scoped-to-page: [pageobjects/<Page>.java, testcases/<Page>Test.java]
    #              if both/either exist, else the framework dirs
```
No I/O beyond `Path.exists()`. Returns dirs and/or files.

### Modified: `py/ai_generator/framework_index.py`

`build_index` and `build_testgraph_index` take **`roots: list[Path]`** instead of a single `root`. For each entry: a directory → `rglob("*.java")`; a file → use directly. `roots=[]` → empty index (manual mode). The `impact` caller is updated to pass the framework dirs.

### Modified: `py/ai_generator/cli.py` (`generate`)

New args: `--scope {full,framework,scoped,manual}` (optional) and `--scope-path PATH`. Flow:
1. Determine page-under-test from `--touched-class`, else `--component`, else infer from the QMetry case summary, else `None`.
2. `paths = scope.resolve_scan_paths(args.scope, page=page, scope_path=args.scope_path, repo_root=...)`.
3. Print the resolved scope: `Scope: <mode-or-derived> → N path(s)`.
4. `index = framework_index.build_index(paths)` (empty for manual).
5. Pass `scope` (the effective mode string) into `context_pack.write_pack(...)`.

Errors (non-zero exit): `--scope scoped` without `--scope-path`; `--scope-path` that doesn't exist.

### Modified: `context_pack.write_pack` + `prompt.md.j2`

- New `scope` argument; a header line `**Scope:** <mode>`.
- **"Confirm the mapping first" block** (all modes), before Generation Instructions: the AI presents the proposed step→method mapping + `@TestGraph` edges (produces/consumes/pagesTouched) and waits for the developer's confirm/correction before writing code; corrections win.
- **Manual-mode branch:** when `scope == "manual"`, the "Reuse First" + "Pre-Computed Step Matches" sections are replaced by an instruction to ask the developer which existing `BasePage`/page-object methods map to each step, build the mapping together, then confirm it.

### Modified: trigger files (`.claude/skills/...`, `.cursor/rules/...`, `AGENTS.md`)

Each tool's workflow gains two steps: (1) **ask the developer the scope** up front (`full`/`framework`/`scoped <path>`/`manual`, default scoped-to-page) with the token-cost rationale, then run the CLI with `--scope`; (2) **confirm the mapping** before writing code. `test_trigger_files.py` gains an assertion that all three mention `--scope` + the confirm-mapping step.

## Testing

- `scope.py`: each mode → expected paths; default with page → page files; default without page → framework dirs; `scoped` without path → caller errors.
- `framework_index`: `build_index([file])` single file; `build_index([dirA, dirB])` union; `build_index([])` empty.
- `cli generate`: `--scope manual` → pack has no inventory + manual block; `--scope framework` → inventory present; `--scope scoped` without `--scope-path` → non-zero exit; scope line printed.
- `context_pack`: manual scope renders manual block + confirm block; auto scope renders inventory + confirm block.
- `test_trigger_files`: all three trigger files mention `--scope` + confirm-mapping.

## Phasing (one plan, ordered)

1. `scope.py` + tests.
2. `framework_index` `root`→`roots` (update `impact` caller + Plan B/D tests in the same task — no dead shims).
3. `cli generate` `--scope`/`--scope-path` + default derivation + scope print + tests.
4. `context_pack`/`prompt.md.j2` `scope` arg + manual block + confirm-mapping block + tests.
5. Trigger files: ask-scope + confirm-mapping steps; extend `test_trigger_files`.
6. README: document modes + token rationale.

## Risks & honest limits

- **`root`→`roots` ripple** — touches `impact` + existing tests. Mitigation: update the few callers in the same task (Phase 2); no compatibility shim left behind.
- **Default page detection** — if the page can't be inferred, default falls back to `framework` (wider than intended). Mitigation: the resolved scope is printed; developer can override with `--scope`.
- **Scope too narrow misses reuse** — scoped-to-page won't see a reusable method in another page object. Mitigation: the confirm-mapping step lets the developer spot it and re-run with `--scope framework`; documented.
- **Manual mode quality** — depends on developer-supplied mappings. Mitigation: confirm-mapping exists in all modes, so manual isn't a special risk.

## Out of scope

- Auto-detecting scope from a product-repo diff (the Plan D product-repo bridge is already deferred).
- Caching/persisting the scan between runs (possible future token optimization).
- Language/framework auto-detection beyond this repo's Java/Playwright/TestNG conventions (the `framework` mode is hard-wired to `pageobjects`/`testcases`).
