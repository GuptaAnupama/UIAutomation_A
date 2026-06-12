# Plan A — Java Framework Additions

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add `AuthenticatedBaseTest` (login inheritance), introduce `TestSuite` and `Environment` enums, extend `@FrameworkAnnotations` with `suites`/`environments` fields, and extend `AnnotationTransformer` to bridge those into TestNG groups + env-conditional execution. All changes are additive — the existing 10 test classes must keep passing.

**Architecture:** Java 17 + TestNG framework already exists in `ui-automation/`. `@FrameworkAnnotations` becomes the single source of truth for suite/env labeling. The `AnnotationTransformer` (an `IAnnotationTransformer`) reads the new fields at test-method registration and (a) adds matching TestNG groups (`Sanity`, `env-QA`, …) and (b) calls `annotation.setEnabled(false)` if `-Denv=<X>` is set at runtime and the method's `environments` doesn't include `<X>` or `ALL`.

**Tech Stack:** Java 17, Maven 3.8, TestNG 7.11, Mockito 5.14 (new test-scope dep), AssertJ 3.27, Playwright 1.49.

**Spec reference:** `docs/superpowers/specs/2026-05-22-ai-automation-generator-design.md` — sections "Framework changes (Java)" and locked decisions #8, #9.

---

## File Structure

**New files:**
- `ui-automation/src/main/java/com/ciq/ui/automation/enums/TestSuite.java` — three-value enum (SMOKE/SANITY/REGRESSION)
- `ui-automation/src/main/java/com/ciq/ui/automation/enums/Environment.java` — five-value enum (ALL/DEMO/QA/PERF/PROD)
- `ui-automation/src/test/java/com/ciq/ui/automation/testcases/AuthenticatedBaseTest.java` — subclass of `BaseTest` that runs login in `@BeforeMethod`
- `ui-automation/src/test/java/com/ciq/ui/automation/listeners/AnnotationTransformerTest.java` — Mockito unit tests for the transformer
- `ui-automation/src/test/resources/testng-unit.xml` — minimal suite for the unit tests above

**Modified files:**
- `ui-automation/pom.xml` — add Mockito test dep; make `suiteXmlFile` overridable via property
- `ui-automation/src/main/java/com/ciq/ui/automation/frameworkannotation/FrameworkAnnotations.java` — add `suites()` and `environments()` fields
- `ui-automation/src/main/java/com/ciq/ui/automation/listeners/AnnotationTransformer.java` — read the new fields, translate to TestNG groups, env-skip behavior

---

### Task 1: Create TestSuite enum

**Files:**
- Create: `ui-automation/src/main/java/com/ciq/ui/automation/enums/TestSuite.java`

- [ ] **Step 1: Create the file**

```java
package com.ciq.ui.automation.enums;

public enum TestSuite {
    SMOKE,
    SANITY,
    REGRESSION
}
```

- [ ] **Step 2: Verify compile**

Run: `mvn -pl ui-automation -DskipTests compile`
Expected: `BUILD SUCCESS`.

- [ ] **Step 3: Commit**

```bash
git add ui-automation/src/main/java/com/ciq/ui/automation/enums/TestSuite.java
git commit -m "feat(ui-automation): add TestSuite enum (SMOKE/SANITY/REGRESSION)"
```

---

### Task 2: Create Environment enum

**Files:**
- Create: `ui-automation/src/main/java/com/ciq/ui/automation/enums/Environment.java`

- [ ] **Step 1: Create the file**

```java
package com.ciq.ui.automation.enums;

public enum Environment {
    ALL,
    DEMO,
    QA,
    PERF,
    PROD
}
```

- [ ] **Step 2: Verify compile**

Run: `mvn -pl ui-automation -DskipTests compile`
Expected: `BUILD SUCCESS`.

- [ ] **Step 3: Commit**

```bash
git add ui-automation/src/main/java/com/ciq/ui/automation/enums/Environment.java
git commit -m "feat(ui-automation): add Environment enum (ALL/DEMO/QA/PERF/PROD)"
```

---

### Task 3: Extend FrameworkAnnotations with suites and environments

**Files:**
- Modify: `ui-automation/src/main/java/com/ciq/ui/automation/frameworkannotation/FrameworkAnnotations.java`

- [ ] **Step 1: Replace the entire file with this content**

```java
package com.ciq.ui.automation.frameworkannotation;

import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import com.ciq.ui.automation.enums.CategoryType;
import com.ciq.ui.automation.enums.Environment;
import com.ciq.ui.automation.enums.TestSuite;

/**
 * Method-level metadata for tests. Single source of truth for ExtentReports
 * categorization, suite assignment, and environment scoping. The
 * AnnotationTransformer listener bridges suites/environments to TestNG
 * groups and env-conditional execution at registration time.
 */
@Retention(RUNTIME)
@Target(METHOD)
@Documented
public @interface FrameworkAnnotations {
    String[] author();
    CategoryType[] category();
    TestSuite[] suites() default {};
    Environment[] environments() default { Environment.ALL };
}
```

- [ ] **Step 2: Verify all existing test classes still compile (defaults take over)**

Run: `mvn -pl ui-automation -DskipTests test-compile`
Expected: `BUILD SUCCESS`. No existing `@FrameworkAnnotations` usage needs modification — both new fields have defaults.

- [ ] **Step 3: Commit**

```bash
git add ui-automation/src/main/java/com/ciq/ui/automation/frameworkannotation/FrameworkAnnotations.java
git commit -m "feat(framework): add suites and environments fields to @FrameworkAnnotations"
```

---

### Task 4: Add Mockito test dependency

**Files:**
- Modify: `ui-automation/pom.xml`

- [ ] **Step 1: Add the dependency**

Insert this block inside the existing `<dependencies>` element in `ui-automation/pom.xml`, right after the existing `commons-csv` dependency:

```xml
<dependency>
    <groupId>org.mockito</groupId>
    <artifactId>mockito-core</artifactId>
    <version>5.14.2</version>
    <scope>test</scope>
</dependency>
```

- [ ] **Step 2: Verify the dep resolves**

Run: `mvn -pl ui-automation -DskipTests dependency:resolve | grep -i mockito`
Expected: a line containing `org.mockito:mockito-core:jar:5.14.2:test`.

- [ ] **Step 3: Commit**

```bash
git add ui-automation/pom.xml
git commit -m "build(ui-automation): add mockito-core 5.14.2 test dependency"
```

---

### Task 5: Make suiteXmlFile overridable via Maven property

**Files:**
- Modify: `ui-automation/pom.xml`

The current `<suiteXmlFile>testng.xml</suiteXmlFile>` is hardcoded — `-DsuiteXmlFile=...` from the CLI is silently ignored. We need to point the listener config at a property so unit tests can target their own suite.

- [ ] **Step 1: Add a property with the default**

Inside the existing `<properties>` block in `ui-automation/pom.xml`, add:

```xml
<suiteXmlFile>testng.xml</suiteXmlFile>
```

- [ ] **Step 2: Reference the property in the surefire config**

Find the surefire-plugin configuration in `ui-automation/pom.xml`. Replace the literal:

```xml
<suiteXmlFiles>
    <suiteXmlFile>testng.xml</suiteXmlFile>
</suiteXmlFiles>
```

with:

```xml
<suiteXmlFiles>
    <suiteXmlFile>${suiteXmlFile}</suiteXmlFile>
</suiteXmlFiles>
```

- [ ] **Step 3: Verify the existing suite still resolves**

Run: `mvn -pl ui-automation -DskipTests test-compile`
Expected: `BUILD SUCCESS`. (The property defaults to `testng.xml`, so existing behavior is preserved.)

- [ ] **Step 4: Commit**

```bash
git add ui-automation/pom.xml
git commit -m "build(ui-automation): make suiteXmlFile overridable via -DsuiteXmlFile=…"
```

---

### Task 6: Create testng-unit.xml suite for listener unit tests

**Files:**
- Create: `ui-automation/src/test/resources/testng-unit.xml`

- [ ] **Step 1: Create the file**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE suite SYSTEM "https://testng.org/testng-1.0.dtd">
<suite name="Unit" verbose="1">
    <test name="UnitTests">
        <classes>
            <class name="com.ciq.ui.automation.listeners.AnnotationTransformerTest"/>
        </classes>
    </test>
</suite>
```

- [ ] **Step 2: Commit**

```bash
git add ui-automation/src/test/resources/testng-unit.xml
git commit -m "test(ui-automation): add testng-unit.xml for listener unit tests"
```

---

### Task 7: Write the first failing transformer test (suite group)

**Files:**
- Create: `ui-automation/src/test/java/com/ciq/ui/automation/listeners/AnnotationTransformerTest.java`

- [ ] **Step 1: Create the test file**

```java
package com.ciq.ui.automation.listeners;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Method;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.ITestAnnotation;
import org.testng.annotations.Test;

import com.ciq.ui.automation.enums.CategoryType;
import com.ciq.ui.automation.enums.Environment;
import com.ciq.ui.automation.enums.TestSuite;
import com.ciq.ui.automation.frameworkannotation.FrameworkAnnotations;

public class AnnotationTransformerTest {

    @Test
    public void addsSanityGroupWhenSanitySuiteAnnotated() throws Exception {
        AnnotationTransformer transformer = new AnnotationTransformer();
        ITestAnnotation annotation = mock(ITestAnnotation.class);
        when(annotation.getGroups()).thenReturn(new String[] { "UITest" });
        Method method = TestFixtures.class.getDeclaredMethod("sanityOnlyTest");

        transformer.transform(annotation, null, null, method);

        ArgumentCaptor<String[]> captor = ArgumentCaptor.forClass(String[].class);
        verify(annotation).setGroups(captor.capture());
        assertThat(captor.getValue()).contains("Sanity");
    }

    private static class TestFixtures {
        @FrameworkAnnotations(
            author = {"unit"},
            category = { CategoryType.Login },
            suites = { TestSuite.SANITY }
        )
        void sanityOnlyTest() {}

        @FrameworkAnnotations(
            author = {"unit"},
            category = { CategoryType.Login },
            environments = { Environment.QA }
        )
        void qaOnlyTest() {}

        @FrameworkAnnotations(
            author = {"unit"},
            category = { CategoryType.Login }
        )
        void anyEnvTest() {}  // defaults to environments = { ALL }
    }
}
```

- [ ] **Step 2: Run the test — expect failure**

Run: `mvn -pl ui-automation -DsuiteXmlFile=src/test/resources/testng-unit.xml test`
Expected: 1 test, 1 failure. Mockito will report that `setGroups(...)` was never called — the existing `AnnotationTransformer.transform` only sets data provider + retry analyzer; suite-group logic doesn't exist yet.

- [ ] **Step 3: Do NOT commit (red phase)**

---

### Task 8: Implement suite-group logic in AnnotationTransformer

**Files:**
- Modify: `ui-automation/src/main/java/com/ciq/ui/automation/listeners/AnnotationTransformer.java`

- [ ] **Step 1: Replace the file with the extended version**

```java
package com.ciq.ui.automation.listeners;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.testng.IAnnotationTransformer;
import org.testng.annotations.ITestAnnotation;

import com.ciq.ui.automation.enums.TestSuite;
import com.ciq.ui.automation.frameworkannotation.FrameworkAnnotations;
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

        List<String> groups = new ArrayList<>();
        if (annotation.getGroups() != null) {
            groups.addAll(Arrays.asList(annotation.getGroups()));
        }
        for (TestSuite suite : fa.suites()) {
            groups.add(toGroupName(suite.name()));
        }
        if (!groups.isEmpty()) {
            annotation.setGroups(groups.toArray(new String[0]));
        }
    }

    private static String toGroupName(String enumName) {
        String lower = enumName.toLowerCase();
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }
}
```

- [ ] **Step 2: Run the test — expect pass**

Run: `mvn -pl ui-automation -DsuiteXmlFile=src/test/resources/testng-unit.xml test`
Expected: 1 test passed.

- [ ] **Step 3: Commit**

```bash
git add ui-automation/src/main/java/com/ciq/ui/automation/listeners/AnnotationTransformer.java \
        ui-automation/src/test/java/com/ciq/ui/automation/listeners/AnnotationTransformerTest.java
git commit -m "feat(listeners): bridge @FrameworkAnnotations suites to TestNG groups"
```

---

### Task 9: Write failing test — env group

**Files:**
- Modify: `ui-automation/src/test/java/com/ciq/ui/automation/listeners/AnnotationTransformerTest.java`

- [ ] **Step 1: Append this test method inside `AnnotationTransformerTest`**

```java
    @Test
    public void addsEnvQaGroupWhenQaEnvironmentAnnotated() throws Exception {
        AnnotationTransformer transformer = new AnnotationTransformer();
        ITestAnnotation annotation = mock(ITestAnnotation.class);
        when(annotation.getGroups()).thenReturn(new String[] { "UITest" });
        Method method = TestFixtures.class.getDeclaredMethod("qaOnlyTest");

        transformer.transform(annotation, null, null, method);

        ArgumentCaptor<String[]> captor = ArgumentCaptor.forClass(String[].class);
        verify(annotation).setGroups(captor.capture());
        assertThat(captor.getValue()).contains("env-QA");
    }
```

(The `qaOnlyTest` fixture method already exists in `TestFixtures` from Task 7.)

- [ ] **Step 2: Run — expect this new test to fail**

Run: `mvn -pl ui-automation -DsuiteXmlFile=src/test/resources/testng-unit.xml test`
Expected: 2 tests, 1 failure (`addsEnvQaGroupWhenQaEnvironmentAnnotated`). The captured groups won't contain `"env-QA"` yet because env logic doesn't exist.

- [ ] **Step 3: Do NOT commit (red phase)**

---

### Task 10: Implement env-group logic

**Files:**
- Modify: `ui-automation/src/main/java/com/ciq/ui/automation/listeners/AnnotationTransformer.java`

- [ ] **Step 1: Add Environment import and env-group block**

At the top of `AnnotationTransformer.java`, add this import after the `TestSuite` import:

```java
import com.ciq.ui.automation.enums.Environment;
```

Inside the `transform` method, immediately after the `for (TestSuite suite ...)` loop and before the `if (!groups.isEmpty())` block, insert:

```java
        boolean runsInAllEnvs = Arrays.asList(fa.environments()).contains(Environment.ALL);
        if (!runsInAllEnvs) {
            for (Environment env : fa.environments()) {
                groups.add("env-" + env.name());
            }
        }
```

- [ ] **Step 2: Run — both tests pass**

Run: `mvn -pl ui-automation -DsuiteXmlFile=src/test/resources/testng-unit.xml test`
Expected: 2 tests passed.

- [ ] **Step 3: Commit**

```bash
git add ui-automation/src/main/java/com/ciq/ui/automation/listeners/AnnotationTransformer.java \
        ui-automation/src/test/java/com/ciq/ui/automation/listeners/AnnotationTransformerTest.java
git commit -m "feat(listeners): bridge @FrameworkAnnotations environments to TestNG groups"
```

---

### Task 11: Write failing tests — env-skip behavior

**Files:**
- Modify: `ui-automation/src/test/java/com/ciq/ui/automation/listeners/AnnotationTransformerTest.java`

- [ ] **Step 1: Append two more tests inside `AnnotationTransformerTest`**

```java
    @Test
    public void disablesTestWhenSystemEnvDoesNotMatch() throws Exception {
        System.setProperty("env", "DEMO");
        try {
            AnnotationTransformer transformer = new AnnotationTransformer();
            ITestAnnotation annotation = mock(ITestAnnotation.class);
            when(annotation.getGroups()).thenReturn(new String[] { "UITest" });
            Method method = TestFixtures.class.getDeclaredMethod("qaOnlyTest");

            transformer.transform(annotation, null, null, method);

            verify(annotation).setEnabled(false);
        } finally {
            System.clearProperty("env");
        }
    }

    @Test
    public void leavesTestEnabledWhenEnvironmentsContainsAll() throws Exception {
        System.setProperty("env", "PROD");
        try {
            AnnotationTransformer transformer = new AnnotationTransformer();
            ITestAnnotation annotation = mock(ITestAnnotation.class);
            when(annotation.getGroups()).thenReturn(new String[] { "UITest" });
            Method method = TestFixtures.class.getDeclaredMethod("anyEnvTest");

            transformer.transform(annotation, null, null, method);

            verify(annotation, org.mockito.Mockito.never()).setEnabled(false);
        } finally {
            System.clearProperty("env");
        }
    }
```

- [ ] **Step 2: Run — first new test fails**

Run: `mvn -pl ui-automation -DsuiteXmlFile=src/test/resources/testng-unit.xml test`
Expected: 4 tests, 1 failure (`disablesTestWhenSystemEnvDoesNotMatch`). The `leavesTestEnabledWhenEnvironmentsContainsAll` test should already pass because `runsInAllEnvs` short-circuits the env loop.

- [ ] **Step 3: Do NOT commit (red phase)**

---

### Task 12: Implement env-skip logic

**Files:**
- Modify: `ui-automation/src/main/java/com/ciq/ui/automation/listeners/AnnotationTransformer.java`

- [ ] **Step 1: Extend the env block with skip logic**

Replace the env block from Task 10 with this:

```java
        boolean runsInAllEnvs = Arrays.asList(fa.environments()).contains(Environment.ALL);
        String currentEnv = System.getProperty("env");
        if (!runsInAllEnvs) {
            for (Environment env : fa.environments()) {
                groups.add("env-" + env.name());
            }
            if (currentEnv != null && !currentEnv.isEmpty()) {
                boolean matchesCurrent = Arrays.stream(fa.environments())
                    .anyMatch(e -> e.name().equalsIgnoreCase(currentEnv));
                if (!matchesCurrent) {
                    annotation.setEnabled(false);
                }
            }
        }
```

- [ ] **Step 2: Run — all four tests pass**

Run: `mvn -pl ui-automation -DsuiteXmlFile=src/test/resources/testng-unit.xml test`
Expected: 4 tests passed.

- [ ] **Step 3: Commit**

```bash
git add ui-automation/src/main/java/com/ciq/ui/automation/listeners/AnnotationTransformer.java \
        ui-automation/src/test/java/com/ciq/ui/automation/listeners/AnnotationTransformerTest.java
git commit -m "feat(listeners): skip tests when -Denv does not match environments annotation"
```

---

### Task 13: Create AuthenticatedBaseTest

**Files:**
- Create: `ui-automation/src/test/java/com/ciq/ui/automation/testcases/AuthenticatedBaseTest.java`

- [ ] **Step 1: Create the file**

```java
package com.ciq.ui.automation.testcases;

import java.util.Map;
import org.testng.annotations.BeforeMethod;
import com.ciq.ui.automation.pageobjects.LoginPage;

/**
 * Parent class for tests that require an authenticated session.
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

- [ ] **Step 2: Verify it compiles**

Run: `mvn -pl ui-automation -DskipTests test-compile`
Expected: `BUILD SUCCESS`.

- [ ] **Step 3: Commit**

```bash
git add ui-automation/src/test/java/com/ciq/ui/automation/testcases/AuthenticatedBaseTest.java
git commit -m "feat(testcases): add AuthenticatedBaseTest for login-required tests"
```

---

### Task 14: Smoke run — existing reactor still builds

**Files:** (none modified)

- [ ] **Step 1: Build the whole reactor with tests skipped**

Run: `mvn -DskipTests install`
Expected: `BUILD SUCCESS` for all 5 modules (qa-automation, ui-automation, api-automation, automation-core, perf-automation). The reactor took ~43s in the earlier boot-up; expect similar.

- [ ] **Step 2: Re-run the listener unit tests in isolation**

Run: `mvn -pl ui-automation -DsuiteXmlFile=src/test/resources/testng-unit.xml test`
Expected: 4 tests passed.

- [ ] **Step 3: (Optional) Run one existing UI test if you have QA creds locally**

If `UI_AUTOMATION_USERNAME` and `UI_AUTOMATION_PASSWORD` are set:

```bash
mvn -pl ui-automation test \
  -Dtest=LoginPageTest#verifyLoginPageTitle \
  -Dbrowser=chrome -Dheadless=true -Denv=QA \
  -Dusername="$UI_AUTOMATION_USERNAME" \
  -Dpassword="$UI_AUTOMATION_PASSWORD"
```

Expected: test passes. Skip this step if creds aren't available — Phase 4 pilot covers integration.

- [ ] **Step 4: No commit needed (smoke check only)**

---

### Task 15: Open the PR

**Files:** (none modified)

- [ ] **Step 1: Create a branch and push**

```bash
git checkout -b plan-a-java-framework-additions
git push -u origin plan-a-java-framework-additions
```

- [ ] **Step 2: Open PR via gh**

```bash
gh pr create \
  --title "Plan A: Java framework additions — AuthenticatedBaseTest + suite/env labeling" \
  --body "$(cat <<'EOF'
## Summary
Implements Plan A from `docs/superpowers/specs/2026-05-22-ai-automation-generator-design.md` and `docs/superpowers/plans/2026-05-22-plan-a-java-framework-additions.md`.

- Adds `TestSuite` and `Environment` enums.
- Extends `@FrameworkAnnotations` with `suites()` and `environments()` (both with safe defaults — existing tests untouched).
- Extends `AnnotationTransformer` to add TestNG groups (`Sanity`, `env-QA`, …) and disable tests when `-Denv=<X>` doesn't match.
- Adds `AuthenticatedBaseTest extends BaseTest` for login-required tests.
- Adds Mockito test dependency + a unit-test-only TestNG suite (`testng-unit.xml`).

## Test plan
- [ ] `mvn -pl ui-automation -DsuiteXmlFile=src/test/resources/testng-unit.xml test` — 4 listener unit tests pass.
- [ ] `mvn -DskipTests install` — full reactor builds.
- [ ] Existing UI test (LoginPageTest#verifyLoginPageTitle) still passes when run with QA creds.
EOF
)"
```

- [ ] **Step 2: Mark the plan complete in your tracker.**

---

## Self-review checklist

- Spec coverage:
  - Framework changes "New files": TestSuite (Task 1), Environment (Task 2), AuthenticatedBaseTest (Task 13). ✓
  - Framework changes "Modified files": FrameworkAnnotations (Task 3), AnnotationTransformer (Tasks 8/10/12). ✓
  - Suite/env bridging behavior (locked decision #9): Tasks 8/10/12. ✓
  - Backward-compat: defaults on `suites`/`environments` keep existing tests compiling (Task 3, Step 2). ✓
- Type consistency: `transform` signature matches the existing `IAnnotationTransformer` API; enum names (`TestSuite`, `Environment`) used consistently throughout.
- No placeholders: every step shows actual code or commands; no TBD/TODO.
