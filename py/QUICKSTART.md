# Setting up qmetry-automation — the plain-English version

This guide is for anyone who has never set up the qmetry-automation skill before. It takes about 5 minutes and you only need to do it once.

## What you get when you're done

You'll be able to open Claude Code, type something like:

```
/qmetry-automation CIQ-12345
```

…and Claude will read that Jira ticket, find the linked QMetry test cases, and generate the Playwright Java test code for you.

The setup also wires up the AI's browser (the "Playwright MCP") for Claude Code, Cursor, and Antigravity — that's what lets the AI open the real app, log in, and grab accurate selectors while it writes your test. You never need to set environment variables — tests and the AI read everything from files inside the repo.

---

## Before you start — grab two things

Open a notepad and paste each of these as you collect them. You'll only use each one once:

**1. Your Jira API token**
- Go to https://id.atlassian.com/manage-profile/security/api-tokens
- Click **Create API token**
- Give it a label (e.g. "qmetry-automation"), copy the long string it shows you
- ⚠️ Atlassian only shows the token **once** — if you close the window, you have to make a new one.

**2. Your QMetry Open API key**
- Open Jira → top-right user menu → **QMetry** → **Configuration** → **Open API**
- Copy the key shown there

You'll also need to know your **Jira email** (the email you log in to `constructiviq.atlassian.net` with) — but you probably already remember that.

---

## Run the setup

Pick the row that matches your machine:

| Your machine | What to do |
|---|---|
| **Mac, Linux, or WSL** | Open Terminal, then run: `cd qa-automation` and `bash py/bootstrap.sh` |
| **Windows (easy way)** | Open the `qa-automation` folder in File Explorer and **double-click `py\bootstrap.cmd`** |
| **Windows (PowerShell)** | Open PowerShell in the repo and run: `powershell -ExecutionPolicy Bypass -File py\bootstrap.ps1` |

A window opens and walks you through 5 short stages. Each stage tells you what it's doing.

---

## What you'll see — stage by stage

### Stage 1 — Python check

- If Python is already there:
  ```
  ✓ Python 3.12 is already installed at /usr/bin/python3 — using the existing install.
  ```
  Nothing to do, it moves on.
- If Python is missing, it asks:
  ```
  Install Python 3.12 via winget? [Y/n]
  ```
  Press **Enter** (that's "yes"). It downloads and installs Python for you.

### Stage 2 — Setting up dependencies

You don't have to do anything here — just watch. Takes about 30 seconds.

### Stage 3 — Credentials

This is where you paste the things you collected earlier.

- **"Paste it" (QMetry API key)** — paste your QMetry key.
  > Heads-up: you won't see the characters as you type or paste — that's a security feature. Your paste worked even though the screen looks blank.
- **"QMetry server"** — press **Enter** for US. (Pick 2 only if your team is on the Australia server.)
- **"Jira email"** — type the email you use to log in to Jira.
- **"Paste it" (Jira API token)** — paste your Jira token (also hidden).

**Re-running later?** The script shows your current values masked like `ATATT3xF...8j2 (length=192)` and asks `Keep it? [Y/n]`. Press **Enter** to keep, or `n` to change just that one value. Nothing else is touched.

### Stage 4 — Validation

The script calls QMetry and Jira for real, just to make sure your tokens actually work. You're looking for two green checkmarks:

```
✓ QMetry OK (HTTP 200)
✓ Jira OK (HTTP 200)
```

If you see a red ✗ instead, the token is wrong — re-run the script and type `n` to enter a new one.

### Stage 5 — Browser tooling for the AI

The script checks that Node.js is on your machine (and offers to install it if it's missing), then connects the AI's browser tooling for Claude Code, Cursor, and Antigravity automatically. Nothing for you to do here — just one small thing to remember for later: the first time you open this project in Claude Code, it asks whether to enable the "playwright" server. Answer **Yes**.

---

## You're done!

Try it out in Claude Code:

```
/qmetry-automation CIQ-11316
```

(Replace `CIQ-11316` with any real Jira ticket key.)

---

## Day-to-day commands

You'll rarely need these, but when you do:

| You want to… | Type this in Claude Code |
|---|---|
| Change your API key or token | `/qmetry-automation configure` |
| Make sure everything still works | `/qmetry-automation doctor` |
| See your current setup (with passwords hidden) | `/qmetry-automation show` |
| Wipe your saved credentials and start over | `/qmetry-automation reset` |
| See this command list again | `/qmetry-automation help` |

---

## Troubleshooting

**"Jira rejected the credentials" during validation**
Your Jira token has expired (they expire after 1 year). Generate a fresh one and run `/qmetry-automation configure` to replace it. Nothing else needs to change.

**"QMetry rejected the key"**
Either the wrong key was pasted, or your QMetry license expired. Check with your QMetry admin if you're sure the key is right.

**The AI says no browser MCP is configured**
Depends which tool you're in. In **Claude Code**: answer **Yes** when the project asks to enable the playwright server — if you said no earlier, run `claude mcp reset-project-choices` inside the repo and reopen it. In **Cursor**: enable it under **Settings → MCP**. In **Antigravity**: re-run the bootstrap and it will wire it up again.

**"npx or Node.js not found"**
Re-run the bootstrap — it now installs Node.js too.

**Windows: "running scripts is disabled on this system"**
Use `py\bootstrap.cmd` (double-click) instead of `bootstrap.ps1`. The `.cmd` wrapper handles this automatically.

**"Python still not detected after install" on Windows**
Close the terminal/PowerShell window and open a new one. Windows needs a fresh shell to see new programs on PATH.

**Mac: "command not found: bash"**
You probably have a non-standard shell. Try `/bin/bash py/bootstrap.sh` — the full path always works.

---

You're set. Bookmark this page; you'll only need it twice — once for setup, and once when your Jira token eventually expires.
