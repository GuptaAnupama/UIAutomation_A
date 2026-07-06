# Antigravity workspace agent instructions

Antigravity natively recognizes this `.agents/` directory. The repo root also has
`AGENTS.md` with the full instructions — the two are kept in sync; this file is the
short router so the routing fires even if only `.agents/` is loaded.

## Skill routing (read first)

When the user's message contains a QMetry case ID (`TC-XXXX` / `TC1234`), a Jira key
(`CIQ-XXXX`), or a `constructiviq.atlassian.net` Jira/QMetry URL — or asks to
automate / generate / write / build / add a Playwright test for such a reference —
**load and follow `.agents/skills/qmetry-automation/SKILL.md`**. That skill file is the
source of truth for the whole generation flow (parse → run the `ai_generator` CLI →
confirm the mapping → follow `prompt.md` → mock flags → capture selectors → run → PR).

## Non-negotiables (the skill has the detail)

- **Credentials are on disk — read them, don't ask.** QMetry/Jira API keys live in
  `~/.config/qmetry/` + `~/.config/jira/`; app login (username / password /
  subscription) lives in `ui-automation/src/test/resources/Config/config.properties`.
  Check those before prompting the user for anything.
- **Mock only the feature flags the ticket names.** If the Jira story / QMetry case
  names a feature flag that must be on/off, mock that flag's API with
  `FeatureFlagInterceptor.attach(page, Map.of("FLAG_NAME", true))` — a Playwright
  API mock (`page.route`) of the `ProductEntitlementsQuery` response, see
  `MaterialsPageTest`. If the ticket names none, add no flag mocking — never invent one.
- **Can't locate a UI element? Leave a `// LOCATOR:` stub and stop — never improvise.**
  A stub the developer fills is correct; a guessed selector or an unrequested extra step
  is a silent bug.
- Never push to `develop` directly; never auto-merge. Branch + PR.
