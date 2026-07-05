# Environment Include/Exclude + Antigravity/Windows Reliability — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Make `Environment.ALL` the effective default with test-case-level exclude + run-level `-DincludeEnv`/`-DexcludeEnv` filtering, and make the `qmetry-automation` skill reliably activate on Antigravity/Windows.

**Architecture:** Two independent tracks in one branch. Track 1 (Java, `ui-automation` only): a null-safe env resolver, a new annotation element, a rewritten `AnnotationTransformer` that decides enable/disable from a single `appliesTo(env)` predicate, plus a mechanical unpin of 228 QA-pinned sites. Track 2 (config/docs/bootstrap): an always-on `AGENTS.md` router, reconciled docs, both-OS venv paths, a `.gitattributes`, and version-robust Antigravity MCP wiring in both bootstraps.

**Tech Stack:** Java 17, TestNG 7.11 (`IAnnotationTransformer`), AssertJ + Mockito (unit tests), Maven; Bash + PowerShell 5.1 (bootstraps); Markdown/MDC (trigger files).

**Spec:** `docs/superpowers/specs/2026-07-04-env-filtering-and-antigravity-windows-reliability-design.md`

## Global Constraints

- **`perf-automation` module is untouched.** All env logic lives in `ui-automation`.
- **`py/bootstrap.ps1` must stay pure ASCII** (PowerShell 5.1 reads non-UTF8-BOM files in the system codepage; non-ASCII breaks it). No em dashes, box-drawing, smart quotes.
- **`resolveEnvOrNull()` must never throw** — it returns `null` on missing/unknown env (unlike `FrameworkConfig.baseUrl()`, which throws). The transformer must not abort test collection.
- **Env resolution order is `-Denv` → `automation_dev_env`** (config.properties), uppercased.
- **Run-level filters `includeEnv`/`excludeEnv` come only from JVM `-D` props** (`System.getProperty`), CSV, case-insensitive; unknown tokens are warned and ignored, never fatal.
- **Enum values are exactly** `Environment { ALL, QA, DEMO, PERF, PROD }` — do not add or rename.
- **Antigravity MCP config paths:** `~/.gemini/config/mcp_config.json` (2.0) always; `~/.gemini/antigravity/mcp_config.json` (preview) only when that dir already exists.
- **Commit after each task.** Branch is `feat/env-filtering-and-agent-reliability` off `develop` (create at task 1). Never commit to `develop`.

## File Structure

**Track 1 — Java (`ui-automation`):**
- Modify: `src/main/java/com/ciq/ui/automation/frameworkannotation/FrameworkConfig.java` — add `resolveEnvOrNull()`; refactor `baseUrl()` to reuse it (behavior-preserving).
- Modify: `src/main/java/com/ciq/ui/automation/frameworkannotation/FrameworkAnnotations.java` — add `excludeEnvironments()`.
- Modify: `src/main/java/com/ciq/ui/automation/listeners/AnnotationTransformer.java` — rewrite the env decision.
- Modify: `src/test/java/com/ciq/ui/automation/listeners/AnnotationTransformerTest.java` — new fixtures + cases.
- Modify (add if absent): `src/test/java/com/ciq/ui/automation/frameworkannotation/FrameworkConfigTest.java` — a `resolveEnvOrNull` case.
- Modify: 10 test files under `src/test/java/com/ciq/ui/automation/testcases/*.java` — unpin `environments = { Environment.QA }`.

**Track 1 — generator/docs:**
- Modify: `py/ai_generator/templates/prompt.md.j2`, `py/ai_generator/templates/prompt_batch_common.md.j2` — env annotation guidance.

**Track 2 — reliability:**
- Modify: `AGENTS.md` — router block.
- Modify: `docs/ai-generator-handbook.md` — reconcile the Antigravity row.
- Modify: `.agents/skills/qmetry-automation/SKILL.md` — both-OS venv paths.
- Create: `.gitattributes`.
- Modify: `py/bootstrap.sh`, `py/bootstrap.ps1` — version-robust Antigravity MCP merge.

---

### Task 1: Null-safe env resolver (`resolveEnvOrNull`)

**Files:**
- Modify: `ui-automation/src/main/java/com/ciq/ui/automation/frameworkannotation/FrameworkConfig.java`
- Test: `ui-automation/src/test/java/com/ciq/ui/automation/frameworkannotation/FrameworkConfigTest.java`

**Interfaces:**
- Produces: `public static String FrameworkConfig.resolveEnvOrNull()` — returns the resolved env **uppercased** (`-Denv` → `automation_dev_env`), or `null` if neither is set/blank. Never throws.

- [ ] **Step 1: Create the branch**

```bash
cd /home/ashoksand/workspace/qa-automation
git switch develop && git switch -c feat/env-filtering-and-agent-reliability
```

- [ ] **Step 2: Write the failing test**

Append to `FrameworkConfigTest.java` (inside the class). If the file doesn't exist, create it mirroring the package + imports of `FrameworkConfig`.

```java
    @org.testng.annotations.Test
    public void resolveEnvOrNullUsesSystemPropertyUppercased() {
        System.setProperty("env", "demo");
        try {
            org.assertj.core.api.Assertions.assertThat(
                com.ciq.ui.automation.frameworkannotation.FrameworkConfig.resolveEnvOrNull())
                .isEqualTo("DEMO");
        } finally {
            System.clearProperty("env");
        }
    }

    @org.testng.annotations.Test
    public void resolveEnvOrNullFallsBackToConfigWhenNoSystemProperty() {
        System.clearProperty("env");
        // config.properties ships automation_dev_env=qa
        org.assertj.core.api.Assertions.assertThat(
            com.ciq.ui.automation.frameworkannotation.FrameworkConfig.resolveEnvOrNull())
            .isEqualTo("QA");
    }
```

- [ ] **Step 3: Run it to confirm it fails**

Run: `mvn -pl ui-automation -Dtest=FrameworkConfigTest#resolveEnvOrNullUsesSystemPropertyUppercased test`
Expected: FAIL — `cannot find symbol: method resolveEnvOrNull()`.

- [ ] **Step 4: Implement `resolveEnvOrNull` and refactor `baseUrl` to reuse it**

Replace the `baseUrl()` method body region (lines 19-41) with:

```java
    /**
     * Resolve the target env (uppercased) without throwing.
     * Chain: `-Denv=<X>` -> `automation_dev_env` (config.properties).
     * Returns null when neither is set/blank.
     */
    public static String resolveEnvOrNull() {
        String env = System.getProperty("env");
        if (env == null || env.isBlank()) {
            try {
                env = PropertyUtils.getValue(ConfigProperties.AUTOMATION_DEV_ENV);
            } catch (PropertyFileUsageException ignored) {
                env = null;
            }
        }
        return (env == null || env.isBlank()) ? null : env.toUpperCase();
    }

    /**
     * Resolve the target env, then map it to its URL.
     * Same chain as {@link #resolveEnvOrNull()} but fails loudly when unset/unknown.
     */
    public static String baseUrl() {
        String env = resolveEnvOrNull();
        if (env == null) {
            throw new IllegalStateException(
                "No env configured. Pass -Denv=qa|demo|perf|prod, or set "
                + "'automation_dev_env=<env>' in "
                + "ui-automation/src/test/resources/Config/config.properties");
        }
        try {
            return RuntimeConfig.get(env + "_URL", "URL", ConfigProperties.valueOf(env + "_URL"));
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException(
                "Unknown env '" + env + "'. Allowed: QA, DEMO, PERF, PROD.", e);
        }
    }
```

- [ ] **Step 5: Run the tests to confirm pass**

Run: `mvn -pl ui-automation -Dtest=FrameworkConfigTest test`
Expected: PASS (new + any existing `FrameworkConfigTest` cases).

- [ ] **Step 6: Commit**

```bash
git add ui-automation/src/main/java/com/ciq/ui/automation/frameworkannotation/FrameworkConfig.java \
        ui-automation/src/test/java/com/ciq/ui/automation/frameworkannotation/FrameworkConfigTest.java
git commit -m "feat(env): add null-safe FrameworkConfig.resolveEnvOrNull(); baseUrl reuses it"
```

---

### Task 2: Exclude annotation + rewritten `AnnotationTransformer`

**Files:**
- Modify: `ui-automation/src/main/java/com/ciq/ui/automation/frameworkannotation/FrameworkAnnotations.java`
- Modify: `ui-automation/src/main/java/com/ciq/ui/automation/listeners/AnnotationTransformer.java`
- Test: `ui-automation/src/test/java/com/ciq/ui/automation/listeners/AnnotationTransformerTest.java`

**Interfaces:**
- Consumes: `FrameworkConfig.resolveEnvOrNull()` (Task 1).
- Produces: `@FrameworkAnnotations.excludeEnvironments()` (`Environment[]`, default `{}`); the transformer's disable behavior (drives every test's `setEnabled`).

- [ ] **Step 1: Add the annotation element**

In `FrameworkAnnotations.java`, add one line after `environments()` (line 27):

```java
    Environment[] environments() default { Environment.ALL };
    Environment[] excludeEnvironments() default { };
```

- [ ] **Step 2: Add failing tests + fixtures**

In `AnnotationTransformerTest.java`, add these fixtures to the `TestFixtures` inner class (after `anyEnvTest`):

```java
        @FrameworkAnnotations(
            author = {"unit"},
            category = { CategoryType.Login },
            excludeEnvironments = { Environment.PROD }
        )
        void allButProdTest() {}   // environments defaults to { ALL }

        @FrameworkAnnotations(
            author = {"unit"},
            category = { CategoryType.Login },
            environments = { Environment.QA },
            excludeEnvironments = { Environment.QA }
        )
        void impossibleTest() {}   // include QA, exclude QA -> applies to nothing
```

Add these test methods to the class:

```java
    @Test
    public void disablesAllTestOnlyWhenExcludeCoversEveryApplicableEnv() throws Exception {
        System.setProperty("env", "PROD");
        try {
            AnnotationTransformer t = new AnnotationTransformer();
            ITestAnnotation ann = mock(ITestAnnotation.class);
            when(ann.getGroups()).thenReturn(new String[] { "UITest" });
            Method m = TestFixtures.class.getDeclaredMethod("allButProdTest");
            t.transform(ann, null, null, m);
            verify(ann).setEnabled(false);   // PROD excluded, target=PROD -> disabled
        } finally {
            System.clearProperty("env");
        }
    }

    @Test
    public void keepsAllButProdTestUnderQa() throws Exception {
        System.setProperty("env", "QA");
        try {
            AnnotationTransformer t = new AnnotationTransformer();
            ITestAnnotation ann = mock(ITestAnnotation.class);
            when(ann.getGroups()).thenReturn(new String[] { "UITest" });
            Method m = TestFixtures.class.getDeclaredMethod("allButProdTest");
            t.transform(ann, null, null, m);
            verify(ann, org.mockito.Mockito.never()).setEnabled(false);
        } finally {
            System.clearProperty("env");
        }
    }

    @Test
    public void disablesImpossibleTest() throws Exception {
        AnnotationTransformer t = new AnnotationTransformer();
        ITestAnnotation ann = mock(ITestAnnotation.class);
        when(ann.getGroups()).thenReturn(new String[] { "UITest" });
        Method m = TestFixtures.class.getDeclaredMethod("impossibleTest");
        t.transform(ann, null, null, m);
        verify(ann).setEnabled(false);
    }

    @Test
    public void excludeEnvCliDropsQaOnlyButKeepsAll() throws Exception {
        System.setProperty("env", "QA");
        System.setProperty("excludeEnv", "QA");
        try {
            AnnotationTransformer t = new AnnotationTransformer();
            // ALL test: applies to {QA,DEMO,PERF,PROD}; excludeEnv=QA does NOT cover all -> kept
            ITestAnnotation allAnn = mock(ITestAnnotation.class);
            when(allAnn.getGroups()).thenReturn(new String[] { "UITest" });
            t.transform(allAnn, null, null, TestFixtures.class.getDeclaredMethod("anyEnvTest"));
            verify(allAnn, org.mockito.Mockito.never()).setEnabled(false);
        } finally {
            System.clearProperty("env");
            System.clearProperty("excludeEnv");
        }
    }

    @Test
    public void includeEnvCliDisablesWhenNoApplicableMatch() throws Exception {
        System.setProperty("env", "QA");
        System.setProperty("includeEnv", "DEMO");
        try {
            AnnotationTransformer t = new AnnotationTransformer();
            // qaOnlyTest applies to {QA}; includeEnv=DEMO has no overlap -> disabled
            ITestAnnotation ann = mock(ITestAnnotation.class);
            when(ann.getGroups()).thenReturn(new String[] { "UITest" });
            t.transform(ann, null, null, TestFixtures.class.getDeclaredMethod("qaOnlyTest"));
            verify(ann).setEnabled(false);
        } finally {
            System.clearProperty("env");
            System.clearProperty("includeEnv");
        }
    }
```

- [ ] **Step 3: Run to confirm failure**

Run: `mvn -pl ui-automation -Dtest=AnnotationTransformerTest test`
Expected: FAIL — compile error `cannot find symbol: method excludeEnvironments()` and/or new assertions fail.

- [ ] **Step 4: Rewrite the transformer**

Replace the entire contents of `AnnotationTransformer.java` with:

```java
package com.ciq.ui.automation.listeners;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.testng.IAnnotationTransformer;
import org.testng.annotations.ITestAnnotation;

import com.ciq.ui.automation.enums.Environment;
import com.ciq.ui.automation.enums.TestSuite;
import com.ciq.ui.automation.frameworkannotation.FrameworkAnnotations;
import com.ciq.ui.automation.frameworkannotation.FrameworkConfig;
import com.ciq.ui.automation.utils.DataProviderUtils;

public class AnnotationTransformer implements IAnnotationTransformer {

    @SuppressWarnings("rawtypes")
    @Override
    public void transform(ITestAnnotation annotation, Class testClass,
                          Constructor testConstructor, Method testMethod) {
        annotation.setDataProvider("getData");
        annotation.setDataProviderClass(DataProviderUtils.class);
        annotation.setRetryAnalyzer(RetryFailedTests.class);

        if (testMethod == null) return;
        FrameworkAnnotations fa = testMethod.getAnnotation(FrameworkAnnotations.class);
        if (fa == null) return;

        List<Environment> declared = Arrays.asList(fa.environments());
        List<Environment> excluded = Arrays.asList(fa.excludeEnvironments());
        boolean runsInAllEnvs = declared.contains(Environment.ALL);

        // --- groups (unchanged behaviour: env-* only for non-ALL tests, minus excluded) ---
        List<String> groups = new ArrayList<>();
        if (annotation.getGroups() != null) {
            groups.addAll(Arrays.asList(annotation.getGroups()));
        }
        for (TestSuite suite : fa.suites()) {
            groups.add(toGroupName(suite.name()));
        }
        if (!runsInAllEnvs) {
            for (Environment env : fa.environments()) {
                if (!excluded.contains(env)) {
                    groups.add("env-" + env.name());
                }
            }
        }
        if (!groups.isEmpty()) {
            annotation.setGroups(groups.toArray(new String[0]));
        }

        // --- applicable env set: appliesTo(X) = (ALL in declared || X in declared) && X not excluded ---
        Set<Environment> applicable = new LinkedHashSet<>();
        for (Environment e : Environment.values()) {
            if (e == Environment.ALL) continue;
            boolean included = runsInAllEnvs || declared.contains(e);
            if (included && !excluded.contains(e)) {
                applicable.add(e);
            }
        }
        if (applicable.isEmpty()) {           // e.g. environments={QA}, excludeEnvironments={QA}
            annotation.setEnabled(false);
            return;
        }

        // --- base target-env predicate: runs iff it applies to the resolved env ---
        Environment target = parseEnvOrNull(FrameworkConfig.resolveEnvOrNull());
        if (target != null && !applicable.contains(target)) {
            annotation.setEnabled(false);
            return;
        }

        // --- run-level CLI filters (JVM -D props only) ---
        Set<Environment> includeEnv = parseCsvEnvs(System.getProperty("includeEnv"));
        Set<Environment> excludeEnv = parseCsvEnvs(System.getProperty("excludeEnv"));
        if (!includeEnv.isEmpty() && includeEnv.stream().noneMatch(applicable::contains)) {
            annotation.setEnabled(false);
            return;
        }
        if (!excludeEnv.isEmpty() && excludeEnv.containsAll(applicable)) {
            annotation.setEnabled(false);
        }
    }

    private static String toGroupName(String enumName) {
        String lower = enumName.toLowerCase();
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }

    private static Environment parseEnvOrNull(String name) {
        if (name == null) return null;
        try {
            return Environment.valueOf(name.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static Set<Environment> parseCsvEnvs(String csv) {
        Set<Environment> out = new LinkedHashSet<>();
        if (csv == null || csv.isBlank()) return out;
        for (String tok : csv.split(",")) {
            String t = tok.trim().toUpperCase(Locale.ROOT);
            if (t.isEmpty()) continue;
            try {
                out.add(Environment.valueOf(t));
            } catch (IllegalArgumentException e) {
                System.err.println("[AnnotationTransformer] Ignoring unknown env in include/exclude filter: " + tok.trim());
            }
        }
        return out;
    }
}
```

- [ ] **Step 5: Run all transformer tests**

Run: `mvn -pl ui-automation -Dtest=AnnotationTransformerTest test`
Expected: PASS — the 4 original cases (`addsSanityGroupWhenSanitySuiteAnnotated`, `addsEnvQaGroupWhenQaEnvironmentAnnotated`, `disablesTestWhenSystemEnvDoesNotMatch`, `leavesTestEnabledWhenEnvironmentsContainsAll`) **plus** the 5 new ones.

- [ ] **Step 6: Commit**

```bash
git add ui-automation/src/main/java/com/ciq/ui/automation/frameworkannotation/FrameworkAnnotations.java \
        ui-automation/src/main/java/com/ciq/ui/automation/listeners/AnnotationTransformer.java \
        ui-automation/src/test/java/com/ciq/ui/automation/listeners/AnnotationTransformerTest.java
git commit -m "feat(env): add excludeEnvironments + -DincludeEnv/-DexcludeEnv run filters"
```

---

### Task 3: Unpin the 228 QA-pinned test sites

**Files:**
- Modify: all 10 files under `ui-automation/src/test/java/com/ciq/ui/automation/testcases/` that contain `environments = { Environment.QA }`.

**Interfaces:** none (mechanical edit; tests inherit the `ALL` default from Task 2's annotation).

- [ ] **Step 1: Confirm the before-count**

Run:
```bash
grep -rE 'environments\s*=\s*\{\s*Environment\.QA\s*\}' \
  ui-automation/src/test/java/com/ciq/ui/automation/testcases/ | wc -l
```
Expected: `228`.

- [ ] **Step 2: Remove the `environments = { Environment.QA }` element (comma-prefixed, same-line or across a newline)**

Run:
```bash
find ui-automation/src/test/java/com/ciq/ui/automation/testcases -name '*.java' -print0 \
  | xargs -0 perl -0777 -pi -e 's/,\s*environments\s*=\s*\{\s*Environment\.QA\s*\}//g'
```
This deletes the `, environments = { Environment.QA }` element wherever it trails another element (the only form in these files — verified: 227 same-line + 1 on its own line, always preceded by a comma; 0 trailing-comma forms).

- [ ] **Step 3: Confirm zero remain**

Run:
```bash
grep -rE 'environments\s*=\s*\{\s*Environment\.QA\s*\}' \
  ui-automation/src/test/java/com/ciq/ui/automation/testcases/ | wc -l
```
Expected: `0`.

- [ ] **Step 4: Remove now-unused `Environment` imports**

Every testcase used `Environment` only for the QA pin. Remove the dangling import from any file that no longer references `Environment` outside that import line:

```bash
for f in $(grep -rl 'import com.ciq.ui.automation.enums.Environment;' \
             ui-automation/src/test/java/com/ciq/ui/automation/testcases/); do
  if [ "$(grep -cE '\bEnvironment\b' "$f")" -eq 1 ]; then      # only the import line matches
    perl -ni -e 'print unless /^\s*import com\.ciq\.ui\.automation\.enums\.Environment;\s*$/' "$f"
  fi
done
```
(A file keeps its import only if it still references `Environment` elsewhere — e.g. the one commented `Environment.QA` in `MaterialsPageTest.java` matches `\bEnvironment\b` more than once, so its import is retained and harmless.)

- [ ] **Step 5: Compile the module**

Run: `mvn -pl ui-automation test-compile`
Expected: BUILD SUCCESS, no `cannot find symbol` / unused-import errors.

- [ ] **Step 6: Run the unit suite + one real class smoke**

Run:
```bash
mvn -pl ui-automation -Dsurefire.suiteXmlFiles=src/test/resources/testng-unit.xml test
```
Expected: PASS (transformer + config tests). No behavioural regression.

- [ ] **Step 7: Commit**

```bash
git add ui-automation/src/test/java/com/ciq/ui/automation/testcases/
git commit -m "refactor(env): unpin 228 tests from QA so they inherit the ALL default"
```

---

### Task 4: Generator templates stop emitting `environments={QA}`

**Files:**
- Modify: `py/ai_generator/templates/prompt.md.j2:8`
- Modify: `py/ai_generator/templates/prompt_batch_common.md.j2:15`

**Interfaces:** none (documentation/guidance text the generator emits into packs).

- [ ] **Step 1: Update `prompt.md.j2`**

Replace line 8:
```
- Annotate every @Test with `@FrameworkAnnotations(author, category, suites, environments)` and `@Test(priority, groups={"UITest"})`.
```
with:
```
- Annotate every @Test with `@FrameworkAnnotations(author, category, suites)` — omit `environments` so the test inherits the `ALL` default (runs in every env). Add `environments = { Environment.X }` only to pin a test to specific envs, or `excludeEnvironments = { Environment.PROD }` to run everywhere except one. Also add `@Test(priority, groups={"UITest"})`.
```

- [ ] **Step 2: Update `prompt_batch_common.md.j2`**

Apply the same replacement to line 15 (which has the same sentence with backtick-`@Test`).

- [ ] **Step 3: Verify Jinja still renders**

Run:
```bash
py/.venv/bin/python -c "from jinja2 import Environment, FileSystemLoader; \
env=Environment(loader=FileSystemLoader('py/ai_generator/templates')); \
[env.get_template(t) for t in ('prompt.md.j2','prompt_batch_common.md.j2')]; print('JINJA OK')"
```
Expected: `JINJA OK`.

- [ ] **Step 4: Commit**

```bash
git add py/ai_generator/templates/prompt.md.j2 py/ai_generator/templates/prompt_batch_common.md.j2
git commit -m "docs(gen): stop emitting environments={QA}; document ALL default + exclude"
```

---

### Task 5: `AGENTS.md` router + reconcile the handbook

**Files:**
- Modify: `AGENTS.md`
- Modify: `docs/ai-generator-handbook.md:112-116`

**Interfaces:** none.

- [ ] **Step 1: Add the always-on router block to `AGENTS.md`**

Insert immediately after line 3 (the intro sentence) and before `## Project context`:

```markdown

## Skill routing (read first)

When the user's message contains a QMetry case ID (`TC-XXXX` / `TC1234`), a Jira key (`CIQ-XXXX`), or a `constructiviq.atlassian.net` Jira/QMetry URL — or asks to "automate"/"generate a Playwright test for" such a reference — immediately load and follow `.agents/skills/qmetry-automation/SKILL.md` and do what it says. That skill file is the source of truth for the generation flow; this file only routes you to it.
```

- [ ] **Step 2: Reconcile the handbook's Antigravity row**

In `docs/ai-generator-handbook.md`, replace the table body (lines 113-116):
```
| Tool | Auto-picks up |
|---|---|
| **Claude Code** | `.claude/skills/qmetry-automation/SKILL.md` |
| **Cursor** | `.cursor/rules/qmetry-automation.mdc` |
| **Antigravity** (and any tool that reads `AGENTS.md`) | `AGENTS.md` at the repo root |
```
with:
```
| Tool | Auto-picks up |
|---|---|
| **Claude Code** | `.claude/skills/qmetry-automation/SKILL.md` |
| **Cursor** | `.cursor/rules/qmetry-automation.mdc` |
| **Antigravity** | `AGENTS.md` (always-on router, since v1.20.3) **+** `.agents/skills/qmetry-automation/SKILL.md` (on-demand skill) |
| Any other tool that reads `AGENTS.md` (Aider, Cline, Codex) | `AGENTS.md` at the repo root |
```

- [ ] **Step 3: Verify consistency with the README**

Run:
```bash
grep -n "on-demand" py/ai_generator/README.md docs/ai-generator-handbook.md
```
Expected: both files now describe Antigravity as AGENTS.md (always-on) + `.agents/skills` (on-demand).

- [ ] **Step 4: Commit**

```bash
git add AGENTS.md docs/ai-generator-handbook.md
git commit -m "docs(agents): AGENTS.md routes ID triggers to the skill; reconcile Antigravity loading model"
```

---

### Task 6: Both-OS venv paths in the `.agents` skill copy

**Files:**
- Modify: `.agents/skills/qmetry-automation/SKILL.md`

**Interfaces:** none.

- [ ] **Step 1: Find every POSIX-only venv command block**

Run:
```bash
grep -nE 'py/\.venv/bin/python' .agents/skills/qmetry-automation/SKILL.md
```
Expected: several lines (e.g. 83, 93, plus the `generate`/`doctor` blocks).

- [ ] **Step 2: Add a `<venv-python>` definition near the top**

Immediately after the skill's first prerequisites/heading paragraph, insert:

```markdown
**Venv interpreter (`<venv-python>` below):** run the CLI via the venv Python created by the bootstrap — never `activate`:

| OS | `<venv-python>` |
|---|---|
| macOS / Linux / WSL | `py/.venv/bin/python` |
| Windows | `py\.venv\Scripts\python.exe` |
```

- [ ] **Step 3: Replace literal POSIX paths with the placeholder in runnable blocks**

Run:
```bash
perl -pi -e 's{\bpy/\.venv/bin/python\b}{<venv-python>}g' .agents/skills/qmetry-automation/SKILL.md
```

- [ ] **Step 4: Verify no bare POSIX path remains and the placeholder is defined**

Run:
```bash
grep -c 'py/.venv/bin/python' .agents/skills/qmetry-automation/SKILL.md   # expect 1 (the table row)
grep -c '<venv-python>' .agents/skills/qmetry-automation/SKILL.md          # expect >= 2
grep -c 'Scripts\\python.exe' .agents/skills/qmetry-automation/SKILL.md    # expect >= 1
```

- [ ] **Step 5: Commit**

```bash
git add .agents/skills/qmetry-automation/SKILL.md
git commit -m "docs(skill): present both-OS venv paths so Windows agents don't copy a POSIX path"
```

---

### Task 7: Add `.gitattributes` to pin line endings

**Files:**
- Create: `.gitattributes`

**Interfaces:** none.

- [ ] **Step 1: Create `.gitattributes`**

```gitattributes
# Normalize by default; let git decide text vs binary.
* text=auto

# Scripts/sources that MUST stay LF regardless of core.autocrlf on Windows.
*.sh   text eol=lf
*.ps1  text eol=lf
*.cmd  text eol=crlf
*.py   text eol=lf
*.j2   text eol=lf
*.java text eol=lf
*.md   text eol=lf

# Binary assets — never touch.
*.xlsx binary
*.png  binary
*.jar  binary
```

- [ ] **Step 2: Verify the attributes resolve**

Run:
```bash
git check-attr eol -- py/bootstrap.sh py/bootstrap.ps1 py/bootstrap.cmd
```
Expected: `py/bootstrap.sh: eol: lf`, `py/bootstrap.ps1: eol: lf`, `py/bootstrap.cmd: eol: crlf`.

- [ ] **Step 3: Confirm no unintended renormalization churn**

Run: `git add .gitattributes && git status --short`
Expected: only `.gitattributes` staged (files are already LF today, so no mass renormalization). If other files appear modified, run `git add --renormalize .` and review — the diff should be line-ending-only.

- [ ] **Step 4: Commit**

```bash
git add .gitattributes
git commit -m "chore: add .gitattributes pinning shell/source files to LF (Windows-safe)"
```

---

### Task 8: Version-robust Antigravity MCP wiring in both bootstraps

**Files:**
- Modify: `py/bootstrap.sh:358-402`
- Modify: `py/bootstrap.ps1:379-419`

**Interfaces:** none (setup scripts).

- [ ] **Step 1: Replace the `bootstrap.sh` Antigravity block (lines 358-402)**

Replace with a reusable function + two call sites:

```bash
# Antigravity uses a user-level MCP config. Merge the playwright server into it,
# covering both the current (config/) and older preview (antigravity/) layouts.
merge_gemini_mcp() {
  target="$1"
  mkdir -p "$(dirname "$target")"
  if [ -f "$target" ]; then
    cp -f "$target" "$target.bak"
    say "Backed up existing config to $target.bak"
  fi
  if "$VENV_DIR/bin/python" - "$target" <<'PYEOF'
import json
import sys

path = sys.argv[1]
server = {
    "command": "npx",
    "args": [
        "-y",
        "@playwright/mcp@latest",
        "--browser",
        "chromium",
        "--test-id-attribute",
        "data-testid",
    ],
}
try:
    with open(path, encoding="utf-8") as fh:
        config = json.load(fh)
except FileNotFoundError:
    config = {}
if not isinstance(config, dict):
    raise SystemExit(f"{path} is not a JSON object")
config.setdefault("mcpServers", {})["playwright"] = server
with open(path, "w", encoding="utf-8") as fh:
    json.dump(config, fh, indent=2)
    fh.write("\n")
PYEOF
  then
    ok "Antigravity: merged the playwright MCP server into $target"
  else
    warn "Antigravity: could not update $target — add the playwright server manually (other servers were left untouched)."
  fi
}

if [ -d "$HOME/.gemini" ] || command -v antigravity >/dev/null 2>&1; then
  merge_gemini_mcp "$HOME/.gemini/config/mcp_config.json"          # Antigravity 2.0 layout
  if [ -d "$HOME/.gemini/antigravity" ]; then
    merge_gemini_mcp "$HOME/.gemini/antigravity/mcp_config.json"   # older preview layout
  fi
else
  say "Antigravity not detected — skipping its MCP config."
  say "If you use Antigravity, launch it once so ~/.gemini exists, then re-run this bootstrap."
fi
```

- [ ] **Step 2: Syntax-check `bootstrap.sh`**

Run: `bash -n py/bootstrap.sh`
Expected: no output (valid).

- [ ] **Step 3: Functionally test the sh merge (fresh + preview + preserve)**

Run:
```bash
TMP=$(mktemp -d)
VENV_DIR="$(pwd)/py/.venv"
# fresh file
"$VENV_DIR/bin/python" - "$TMP/mcp_config.json" <<'PYEOF'
import json,sys
p=sys.argv[1]; server={"command":"npx","args":["-y","@playwright/mcp@latest","--browser","chromium","--test-id-attribute","data-testid"]}
try:
  cfg=json.load(open(p))
except FileNotFoundError:
  cfg={}
cfg.setdefault("mcpServers",{})["playwright"]=server
json.dump(cfg,open(p,"w"),indent=2)
print(open(p).read())
PYEOF
# preserve an existing server
echo '{"mcpServers":{"other":{"command":"x"}}}' > "$TMP/exist.json"
"$VENV_DIR/bin/python" - "$TMP/exist.json" <<'PYEOF'
import json,sys
p=sys.argv[1]; cfg=json.load(open(p))
cfg.setdefault("mcpServers",{})["playwright"]={"command":"npx"}
json.dump(cfg,open(p,"w"),indent=2)
assert "other" in json.load(open(p))["mcpServers"], "lost existing server"
print("preserved OK")
PYEOF
rm -rf "$TMP"
```
Expected: prints the playwright JSON and `preserved OK`.

- [ ] **Step 4: Replace the `bootstrap.ps1` Antigravity block (lines 379-419) — PURE ASCII**

Replace with a function + two call sites (keep `Ok`/`Say`/`Warn` helpers already defined in the script):

```powershell
# Antigravity uses a user-level MCP config. Merge the playwright server into it,
# covering both the current (config\) and older preview (antigravity\) layouts.
function Merge-GeminiMcp($CfgFile) {
  $dir = Split-Path -Parent $CfgFile
  New-Item -ItemType Directory -Force -Path $dir | Out-Null

  $cfg = $null
  if (Test-Path $CfgFile) {
    try {
      $raw = Get-Content -Raw -Path $CfgFile -ErrorAction Stop
      if ($raw -and $raw.Trim()) { $cfg = $raw | ConvertFrom-Json }
    } catch {
      Warn "Existing $CfgFile is not valid JSON - backing it up to mcp_config.json.bak and starting fresh."
      Copy-Item -Force $CfgFile "$CfgFile.bak"
      $cfg = $null
    }
  }
  if ($null -eq $cfg) { $cfg = [pscustomobject]@{} }

  $playwrightServer = @{
    command = 'npx'
    args    = @('-y', '@playwright/mcp@latest', '--browser', 'chromium', '--test-id-attribute', 'data-testid')
  }

  # PowerShell 5.1: adding a property to a PSCustomObject needs Add-Member -Force.
  $serversProp = $cfg.PSObject.Properties['mcpServers']
  if ($serversProp -and $null -ne $serversProp.Value) {
    $cfg.mcpServers | Add-Member -NotePropertyName 'playwright' -NotePropertyValue $playwrightServer -Force
  } else {
    $cfg | Add-Member -NotePropertyName 'mcpServers' -NotePropertyValue ([pscustomobject]@{ playwright = $playwrightServer }) -Force
  }

  $json = $cfg | ConvertTo-Json -Depth 6
  $utf8NoBom = New-Object System.Text.UTF8Encoding($false)
  [IO.File]::WriteAllText($CfgFile, $json, $utf8NoBom)
  Ok "Antigravity: merged the playwright server into $CfgFile (other servers preserved)."
}

$gem = Join-Path $env:USERPROFILE '.gemini'
if (Test-Path $gem) {
  Merge-GeminiMcp (Join-Path $gem 'config\mcp_config.json')          # Antigravity 2.0 layout
  $preview = Join-Path $gem 'antigravity'
  if (Test-Path $preview) {
    Merge-GeminiMcp (Join-Path $preview 'mcp_config.json')           # older preview layout
  }
} else {
  Say 'Antigravity not detected (no %USERPROFILE%\.gemini directory) - skipped.'
  Say 'If you use Antigravity, launch it once so .gemini exists, then re-run this bootstrap.'
}
```

- [ ] **Step 5: Verify `bootstrap.ps1` stays pure ASCII and braces balance**

Run:
```bash
LC_ALL=C grep -nP '[^\x00-\x7F]' py/bootstrap.ps1 && echo "NON-ASCII FOUND" || echo "ASCII OK"
python3 - <<'PY'
s=open('py/bootstrap.ps1').read()
print("braces", s.count('{'), s.count('}'), "parens", s.count('('), s.count(')'))
PY
```
Expected: `ASCII OK`; brace and paren counts equal.

- [ ] **Step 6: Commit**

```bash
git add py/bootstrap.sh py/bootstrap.ps1
git commit -m "fix(bootstrap): write Antigravity MCP to both config/ and preview antigravity/ paths"
```

---

### Task 9: Full-module verification + plan/spec docs

**Files:** none new (verification), plus stage the spec + this plan.

- [ ] **Step 1: Compile + unit suite green**

Run:
```bash
mvn -pl ui-automation test-compile
mvn -pl ui-automation -Dsurefire.suiteXmlFiles=src/test/resources/testng-unit.xml test
```
Expected: BUILD SUCCESS; all `AnnotationTransformerTest` + `FrameworkConfigTest` cases pass.

- [ ] **Step 1b: FULL local test-case run (regression gate — user-requested)**

Run the entire `ui-automation` suite locally exactly as a QA engineer would, against the live QA env (default `automation_dev_env=qa`, so no `-Denv` needed):
```bash
mvn -pl ui-automation -am test -Dbrowser=chrome -Dheadless=true 2>&1 | tee /tmp/ui-full-run.log
```
Expected: BUILD SUCCESS. Because every test now defaults to `ALL`, the set of tests that execute under QA must be **identical** to before the unpin (an `ALL` test runs under QA just as a `QA`-pinned one did). Capture the TestNG "Total tests run / Passes / Failures / Skips" summary.
- **Attribution:** any failure must be triaged as pre-existing (live-env flakiness, data state, the Excel `RunManager` filter) vs. caused by this branch. A failure caused by this branch would show up as a **compile/collection error or a wrongly-disabled test** (env filtering), not a mid-test assertion. If in doubt, compare the executed-test list against `git stash`-ed baseline.
- Requires: QA env reachable, Playwright browsers/deps installed, `testdata.xlsx` creds valid. Run in the background (long).

- [ ] **Step 2: Grep sweep — no QA pins, docs aligned, both-OS paths**

Run:
```bash
echo "QA pins remaining (expect 0):"
grep -rE 'environments\s*=\s*\{\s*Environment\.QA\s*\}' ui-automation/src/test/java/com/ciq/ui/automation/testcases/ | wc -l
echo "handbook + README both say on-demand (expect 2 files):"
grep -l "on-demand" py/ai_generator/README.md docs/ai-generator-handbook.md
echo "AGENTS.md has the router (expect >=1):"
grep -c "Skill routing" AGENTS.md
```

- [ ] **Step 3: Stage the design + plan docs**

```bash
git add docs/superpowers/specs/2026-07-04-env-filtering-and-antigravity-windows-reliability-design.md \
        docs/superpowers/plans/2026-07-04-env-filtering-and-agent-reliability.md
git commit -m "docs: env-filtering + agent-reliability spec and implementation plan"
```

- [ ] **Step 4: (Manual, Windows) run `bootstrap.ps1` once**

This plan could not execute PowerShell (no `pwsh` in the dev env). On a real Windows machine, run `powershell -ExecutionPolicy Bypass -File py\bootstrap.ps1` once and confirm the Antigravity stage reports the merge (or the clean "not detected" message). Note the result in the PR.

---

## Self-Review

**Spec coverage:**
- Decision 1 (unpin) → Task 3. ✅
- Decision 2 (`excludeEnvironments`) → Task 2 Step 1. ✅
- Decision 3 (`-Denv`→`automation_dev_env`, null-safe) → Task 1. ✅
- Decision 4 (`appliesTo` predicate) → Task 2 Step 4. ✅
- Decision 5 (`-DincludeEnv`/`-DexcludeEnv`, JVM-only) → Task 2 Step 4 + tests. ✅
- Decision 6 (keep `env-*` groups for non-ALL) → Task 2 Step 4 (groups block). ✅
- Decision 7 (perf untouched) → Global constraint; no perf files in any task. ✅
- Decision 8 (generator stops emitting QA) → Task 4. ✅
- Decision 9 (AGENTS.md router, no GEMINI.md) → Task 5. ✅
- Decision 10 (bootstrap dual MCP path) → Task 8. ✅
- Section 2b (reconcile docs) → Task 5. ✅  2c (venv parity) → Task 6. ✅  2d (.gitattributes) → Task 7. ✅

**Placeholder scan:** No TBD/TODO; every code step shows full code; grep/mvn commands have expected output. ✅

**Type consistency:** `resolveEnvOrNull()` (String, uppercased/null) defined in Task 1, consumed in Task 2 via `parseEnvOrNull(FrameworkConfig.resolveEnvOrNull())`. `excludeEnvironments()` defined Task 2 Step 1, used Task 2 Step 4. `merge_gemini_mcp` (sh) / `Merge-GeminiMcp` (ps1) defined-then-called within Task 8. ✅

**One known limitation carried into the plan:** Task 9 Step 4 — `bootstrap.ps1` can't be executed in this dev env; it's verified by ASCII/brace/logic checks and must get one real Windows run.
