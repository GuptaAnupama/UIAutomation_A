# Running the UI test suite (Windows)

How a QA engineer runs the full `ui-automation` Playwright/TestNG suite locally
on Windows. macOS/Linux/WSL equivalents are at the bottom.

> **"All test cases"** means the whole `ui-automation/testng.xml` suite (every
> test class). You get that by running the module with **no** `-Dtest=` filter.

## Prerequisites (one-time)

| Need | Check |
|------|-------|
| **JDK 17** on PATH | `java -version` -> `17.x` |
| **Maven 3.8+** on PATH | `mvn -version` |
| **Login credentials** | `ui-automation\src\test\resources\Config\config.properties` has `username`, `password`, `subscription=00_UI_TestAutomation`. Local runs read these — you never pass credentials on the command line. |
| **Playwright browsers** | installed by the one-time step below |

Run everything **from the repo root** (the folder with the top-level `pom.xml`).

## Step 1 — install the Playwright browsers (one-time)

```powershell
mvn -B -pl ui-automation exec:java "-Dexec.args=install"
```

## Step 2 — run the full suite

```powershell
mvn -B -pl ui-automation clean test "-Dbrowser=chrome" "-Dheadless=true" "-Denv=QA"
```

That's the exact form the Windows CI job uses, minus the credential flags — CI
injects `-Dusername`/`-Dpassword` from GitHub secrets, but **locally those come
from `config.properties`**, so you leave them off.

## Windows gotchas (these are what actually bite people)

1. **Quote every `-D` flag** in PowerShell: `"-Dbrowser=chrome"`, not
   `-Dbrowser=chrome`. Unquoted, PowerShell mangles the argument and Maven
   silently ignores it — so your `env` / `headless` never take effect and the
   run misbehaves for no obvious reason. In old `cmd.exe` the quotes are
   optional but harmless, so **always quote**.
2. **Run from the repo root** with `-pl ui-automation` (as shown). Or
   `cd ui-automation` and drop the `-pl ui-automation`.
3. **LibreOffice.** At suite start the framework recalculates its `.xlsx`
   oracle files with LibreOffice. If `soffice.exe` isn't found it tries to
   auto-install it. To skip that entirely (already installed, or you want a
   faster start), add `"-Dskip.libreoffice.install=true"`.

## Common variations

| Want to... | Add / change |
|------------|--------------|
| Watch the browser (debug) | `"-Dheadless=false"` |
| Target a different env | `"-Denv=DEMO"` (also `PERF`, `PROD`) |
| Run only some envs this run | `"-DincludeEnv=QA,DEMO"` |
| Skip an env this run | `"-DexcludeEnv=PROD"` |
| Run one class only | `"-Dtest=LoginPageTest"` |

`includeEnv` / `excludeEnv` are the env filters: the default environment for a
test is now `ALL`, so `-Denv=QA` just selects which environment's URL to hit —
nothing is filtered out unless you add one of these.

## Troubleshooting

| Symptom | Cause / fix |
|---------|-------------|
| Every test fails at login with a "Network Error" dialog | The target env's backend is down. Check it: `curl -I https://api-qa.constructiviq.com/gateway/api/user/version` should return **200**, not 503. Nothing to fix in the tests — wait for the env to come back. |
| `mvn` not recognized | Maven not on PATH — install it / reopen the shell. |
| `Could not resolve dependencies` on a brand-new checkout | Add `-am`: `mvn -B -pl ui-automation -am clean test ...` so Maven builds the sibling modules first. |
| Flags seem ignored (wrong env/headless) | You forgot the quotes — see gotcha #1. |
| Corrupted Playwright temp on Windows | Delete `%TEMP%\playwright-java-*` and re-run Step 1. |

## macOS / Linux / WSL equivalent

Same commands; quoting isn't required in bash/zsh:

```bash
# one-time
mvn -B -pl ui-automation exec:java -Dexec.args=install
# full suite
mvn -B -pl ui-automation clean test -Dbrowser=chrome -Dheadless=true -Denv=QA
```
