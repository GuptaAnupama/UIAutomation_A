# Environment Include/Exclude + Antigravity/Windows Reliability — Design Spec

**Date:** 2026-07-04
**Author:** Ashok Kumar Sand
**Status:** Brainstorming approved — awaiting implementation plan via `writing-plans`
**Branch:** new branch off `develop` (proposed `feat/env-filtering-and-agent-reliability`) — created at implementation time
**Related memory:** credential model is `config.properties` (plain-text) vs `testdata.xlsx` (base64); unaffected by this work

## Objective

Two independent problems bundled into one effort (per user's request to keep it a single spec):

1. **Environment filtering (Java framework).** Tests are hardcoded `environments = { Environment.QA }` on 229 sites, and the skip logic is half-wired (only fires when `-Denv` is passed; ignores `automation_dev_env`). Make `ALL` the effective default, add an **exclude** capability at the test-case level, and add **include/exclude CLI filtering** for a run (the "suite-level" control).
2. **Antigravity + Windows reliability (config/docs/bootstrap).** Real Windows/Antigravity users report the `qmetry-automation` skill "sometimes isn't detected." Root cause: Antigravity loads skills **on-demand via semantic match**, which is not guaranteed; the only always-on mechanism is a root rules file. Make activation reliable and fix Windows setup footguns.

The two tracks share no code. They live in one spec but implement as two clearly-separated sections.

## Locked-in decisions

| # | Decision | Rationale |
|---|---|---|
| 1 | **Unpin all 229 `environments={QA}` sites** so tests inherit the `ALL` default. | User choice. Local QA runs are unchanged (an `ALL` test already runs under `-Denv=QA`); it only makes tests *eligible* on other envs. |
| 2 | Add `Environment[] excludeEnvironments() default {}` to `@FrameworkAnnotations`. | Test-case-level **exclude** (e.g. "run everywhere except PROD"). |
| 3 | The run's **target env `E`** is resolved `-Denv` → `automation_dev_env` (same chain as `FrameworkConfig`), not raw `-Denv` only. | Fixes today's half-wired behavior; filtering now works locally without `-Denv`. If neither is set, `E` is null and the base env predicate is skipped (nothing disabled) — preserves the current safety. |
| 4 | **Test runs iff it applies to `E`**, where `appliesTo(X) := (environments∋ALL ∨ environments∋X) ∧ excludeEnvironments∌X`. | One clear predicate for both include and exclude at the test level. |
| 5 | **Run-level CLI filter:** `-DincludeEnv=QA,DEMO` / `-DexcludeEnv=PROD` — **JVM `-D` props only** (CSV, case-insensitive). `includeEnv` → keep only tests applying to ≥1 listed env; `excludeEnv` → drop a test only if **every** env it applies to is excluded. | This is the user's "suite-level" choice (CLI filter for one run). JVM props are the only source an `IAnnotationTransformer` can read (no `ITestContext` there) — simpler than a second listener. Teams wanting suite-file-versioned filtering use the existing `env-*` TestNG groups via `<groups>`. Excluding an env keeps generic `ALL` tests and only drops env-*specific* ones — intuitive. |
| 6 | Keep emitting the existing `env-<X>` TestNG groups (only for non-`ALL` tests), **minus any env in `excludeEnvironments`**. | Backward-compatible; still lets a team opt into TestNG-group filtering. Not the primary mechanism. Skipping excluded envs avoids tagging a test with a group for an env it cannot run in. |
| 7 | **`perf-automation` module untouched.** All env logic stays in `ui-automation`. | Perf has no `Environment` enum or env concept; out of scope. |
| 8 | Generator/templates stop emitting `environments={QA}`. | New tests inherit `ALL` (decision #1 applied going forward). |
| 9 | **Antigravity activation:** add an always-on **router** block to root `AGENTS.md` that maps ID triggers → `.agents/skills/qmetry-automation/SKILL.md`. Do **not** add a `GEMINI.md`. | `AGENTS.md` is read every session (Antigravity ≥1.20.3) and is portable across Claude/Cursor/Gemini-CLI. Guarantees activation instead of relying on semantic match. `GEMINI.md` would only add Antigravity-specific precedence we don't need (YAGNI). |
| 10 | **Bootstrap MCP path robustness:** write `~/.gemini/config/mcp_config.json` (Antigravity 2.0) **and** merge `~/.gemini/antigravity/mcp_config.json` when that dir exists (preview builds). | Handles Antigravity version drift so MCP works regardless of build. |

## Section 1 — Environment include/exclude (Java, `ui-automation`)

### 1.1 Annotation & enum

`Environment` enum stays `{ ALL, QA, DEMO, PERF, PROD }` (unchanged).

`@FrameworkAnnotations` (`ui-automation/.../frameworkannotation/FrameworkAnnotations.java`) gains one element:

```java
Environment[] environments()        default { Environment.ALL };  // include (exists)
Environment[] excludeEnvironments() default { };                  // NEW: exclude
```

### 1.2 Unpin existing tests

Remove `environments = { Environment.QA }` (and any trailing/leading comma cleanup) from all sites across the 10 test files in `ui-automation/src/test/java/.../testcases/`. They fall back to the `ALL` default. Mechanical, script-assisted; verified by a clean `mvn -pl ui-automation test-compile` and the transformer unit tests. Any test that legitimately must stay env-specific can be re-pinned individually (none identified today).

### 1.3 Filtering algorithm (`AnnotationTransformer.transform`)

The transformer already runs as a UI listener. Replace the current `System.getProperty("env")`-only check with:

```
declared  = environments()            // default {ALL}
excluded  = excludeEnvironments()      // default {}
appliesTo(X) = (declared∋ALL || declared∋X) && !(excluded∋X)
applicable   = { X ∈ {QA,DEMO,PERF,PROD} : appliesTo(X) }

if applicable is empty:            setEnabled(false); return   // misconfigured, can never run

E = resolveEnv()                   // -Denv → automation_dev_env, uppercased; may be null
if E != null && !appliesTo(E):     setEnabled(false); return

includeEnv = csv(-DincludeEnv | <parameter name="includeEnv">)   // may be empty
excludeEnv = csv(-DexcludeEnv | <parameter name="excludeEnv">)    // may be empty

if includeEnv nonEmpty && no X in includeEnv with appliesTo(X):   setEnabled(false); return
if excludeEnv nonEmpty && excludeEnv ⊇ applicable:                setEnabled(false); return
```

- `resolveEnv()` reuses the `-Denv` → `automation_dev_env` order but is **null-returning, never throwing** (unlike `FrameworkConfig.baseUrl()`, which throws on a missing/unknown env — the transformer must not abort test collection). Extract a shared non-throwing lookup or duplicate the two-line read; the plan decides.
- CSV parsing is case-insensitive and tolerant of spaces; unknown env tokens are ignored with a `System.err` warning (don't fail the run).
- **`includeEnv`/`excludeEnv` are read only from JVM `-D` props** via `System.getProperty` — the transformer runs at annotation-transform time and has no `ITestContext`, so a `testng.xml <parameter>` is not a supported source. Suite-file-versioned env filtering, if wanted, uses the existing `env-<X>` groups via a `<groups>` block.
- The `env-<X>` group emission (decision #6) is for non-`ALL` tests only, computed from `environments` **minus `excludeEnvironments`** (so a test is never tagged with a group for an env it cannot run in).

### 1.4 Truth table

Target env = mvn `-Denv` (or `automation_dev_env`).

| Test annotation | `-Denv=QA` | `-Denv=PROD` | `-Denv=PROD -DexcludeEnv=PROD` | `-Denv=QA -DincludeEnv=DEMO` |
|---|---|---|---|---|
| _(none → ALL)_ | run | run | run (ALL isn't PROD-only) | run (ALL applies to DEMO) |
| `environments={QA}` | run | skip | skip | skip (doesn't apply to DEMO) |
| `excludeEnvironments={PROD}` | run | skip | skip | run |
| `environments={PROD}` | skip | run | skip (PROD-only, excluded) | skip |

### 1.5 Tests

Extend `ui-automation/src/test/java/.../listeners/AnnotationTransformerTest.java`:
- exclude disables under matching `-Denv`; keeps `ALL` tests.
- `automation_dev_env` drives filtering when `-Denv` is absent.
- `-DincludeEnv` keeps only applicable tests; `-DexcludeEnv` drops env-specific but keeps `ALL`.
- empty-applicable (`environments={QA}, excludeEnvironments={QA}`) → disabled.
- existing three assertions still pass (back-compat).

### 1.6 Generator/templates

Stop emitting `environments = { Environment.QA }` in generated test classes (the Jinja templates / any generator scaffolding under `py/ai_generator/templates/`). New tests inherit `ALL`. Documentation examples updated to show `excludeEnvironments` and the CLI flags.

## Section 2 — Antigravity + Windows reliability (config/docs/bootstrap)

### 2a. `AGENTS.md` always-on router
Add a short, explicit routing block near the top of root `AGENTS.md`:
> When the user provides a QMetry case ID (`TC-XXXX`), a Jira key (`CIQ-XXXX`), or a `constructiviq.atlassian.net` Jira/QMetry URL, immediately load and follow `.agents/skills/qmetry-automation/SKILL.md`.

This guarantees activation via the always-on file (Antigravity reads `AGENTS.md` every session since v1.20.3) instead of relying on on-demand semantic matching of the skill description.

### 2b. Reconcile the docs
`docs/ai-generator-handbook.md` and `py/ai_generator/README.md` currently disagree on how Antigravity loads the skill. Both are correct: **AGENTS.md (always-on) + `.agents/skills/qmetry-automation/SKILL.md` (on-demand)**. State this consistently in both.

### 2c. Fix the Windows venv-path footgun
The `.agents/.../SKILL.md` copy and several runnable command blocks lead with POSIX `py/.venv/bin/python` and relegate `py\.venv\Scripts\python.exe` to a comment. Align every copy (`.claude`, `.agents`, `.cursor/rules/qmetry-automation.mdc`, `AGENTS.md`) to present both forms at parity, reusing the `<venv-python>` table convention the `.claude` copy already uses.

### 2d. Add `.gitattributes`
None exists. Add one that pins line endings so a Windows checkout with `core.autocrlf=true` cannot corrupt shell scripts:
- `*.sh text eol=lf` (bootstrap.sh must stay LF for bash/WSL)
- `*.ps1 text eol=lf` (pure-ASCII is the real guard; keep LF consistent)
- `*.py text eol=lf`, `*.j2 text eol=lf`
- sensible defaults for the rest (`* text=auto`)

### 2e. Bootstrap MCP path robustness
Both `py/bootstrap.sh` (stage 5) and `py/bootstrap.ps1` (stage 6):
- Write/merge `~/.gemini/config/mcp_config.json` (current, already done).
- **Also** merge `~/.gemini/antigravity/mcp_config.json` when that directory exists (preview builds).
- Keep the "no `~/.gemini` → skip" guard, but print a clear one-liner: *re-run the bootstrap after first launching Antigravity so its MCP config gets written.*
- Preserve existing behavior: `.bak` backup, preserve other MCP servers, UTF-8 no-BOM (ps1).

### Not doing (YAGNI)
- No root `GEMINI.md` (AGENTS.md router is portable and sufficient).
- Windows long-path handling already exists (`bootstrap.ps1` stage 2 — regedit + reboot check); unchanged.
- No `.agents/workflows/` slash-command (optional escape hatch; not requested).

## Testing & verification

- **Java:** `mvn -pl ui-automation test-compile` clean; `AnnotationTransformerTest` green (old + new cases); a smoke `mvn -pl ui-automation test -Dtest=<one class> -Denv=QA` still runs the unpinned tests.
- **Config/docs:** grep sweep confirms no `environments = { Environment.QA }` remains in test sources; both docs state the same Antigravity loading model; every trigger file shows both venv-path forms.
- **Bootstrap:** `bash -n bootstrap.sh`; `bootstrap.ps1` stays pure-ASCII with balanced braces; Antigravity merge functionally tested against fresh + preview-path + existing-servers fixtures.
- **Line endings:** `git check-attr -a` on `bootstrap.sh`/`*.ps1` shows `eol=lf`.

## Out of scope
- `perf-automation` (no env concept).
- Multi-env-in-one-run execution (rejected in brainstorming; TestNG doesn't loop envs natively).
- Any change to the credential model (`config.properties` vs `testdata.xlsx`).
- The pending `feat/creds-from-config` work (separate branch/PR).
