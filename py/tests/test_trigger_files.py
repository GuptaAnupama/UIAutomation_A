"""Smoke tests verifying the Phase-5 trigger files are present and stay in
sync on the critical bits (reference patterns + CLI invocation). These are
not exhaustive content checks — they catch regressions like deleting a file,
breaking the Claude Code frontmatter, or letting the three files drift on
what CLI command they tell the agent to run."""
from pathlib import Path
import re

REPO_ROOT = Path(__file__).resolve().parents[2]
CLAUDE_SKILL = REPO_ROOT / ".claude/skills/qmetry-automation/SKILL.md"
CURSOR_RULE  = REPO_ROOT / ".cursor/rules/qmetry-automation.mdc"
AGENTS_FILE  = REPO_ROOT / "AGENTS.md"

ALL_TRIGGER_FILES = [CLAUDE_SKILL, CURSOR_RULE, AGENTS_FILE]


def test_all_three_trigger_files_exist():
    missing = [p for p in ALL_TRIGGER_FILES if not p.exists()]
    assert not missing, f"Missing trigger files: {missing}"


def test_claude_code_skill_has_required_frontmatter():
    text = CLAUDE_SKILL.read_text(encoding="utf-8")
    assert text.startswith("---\n"), "Claude Code SKILL.md must start with YAML frontmatter"
    fm_end = text.index("\n---\n", 4)
    fm = text[4:fm_end]
    assert re.search(r"^name:\s*qmetry-automation\s*$", fm, re.M)
    assert re.search(r"^description:\s*.+", fm, re.M)


def test_cursor_rule_has_required_frontmatter():
    text = CURSOR_RULE.read_text(encoding="utf-8")
    assert text.startswith("---\n"), "Cursor .mdc must start with YAML frontmatter"
    fm_end = text.index("\n---\n", 4)
    fm = text[4:fm_end]
    assert re.search(r"^description:\s*.+", fm, re.M)


def test_all_three_reference_the_same_reference_patterns():
    for path in ALL_TRIGGER_FILES:
        text = path.read_text(encoding="utf-8")
        assert "TC-" in text, f"{path.name} missing TC-XXXX reference pattern"
        assert "CIQ-" in text, f"{path.name} missing CIQ-XXXX reference pattern"
        assert "constructiviq.atlassian.net" in text, \
            f"{path.name} missing URL form mention"


def test_all_three_invoke_the_same_cli_module():
    for path in ALL_TRIGGER_FILES:
        text = path.read_text(encoding="utf-8")
        # Prefix varies intentionally per tool (python / py/.venv/bin/python /
        # <venv-python> placeholder); the invariant is the CLI module + command.
        assert "-m ai_generator generate" in text, \
            f"{path.name} must instruct the agent to run the same CLI"


def test_all_three_warn_against_auto_merge_and_direct_push():
    for path in ALL_TRIGGER_FILES:
        text = path.read_text(encoding="utf-8").lower()
        assert "auto-merge" in text, f"{path.name} should explicitly forbid auto-merge"


def test_all_three_mention_scope_and_confirm_mapping():
    for path in ALL_TRIGGER_FILES:
        text = path.read_text(encoding="utf-8")
        assert "--scope" in text, f"{path.name} must mention --scope"
        assert "confirm" in text.lower(), f"{path.name} must mention the confirm-mapping step"


def test_all_three_mention_parse_helper():
    for path in ALL_TRIGGER_FILES:
        text = path.read_text(encoding="utf-8")
        assert "-m ai_generator parse" in text, \
            f"{path.name} must instruct calling the deterministic parse helper"


def test_all_three_mention_graph_followups():
    for path in ALL_TRIGGER_FILES:
        text = path.read_text(encoding="utf-8")
        assert "Produces" in text, f"{path.name} must mention the graph follow-ups (Produces/Consumes/...)"


def test_all_three_route_folder_to_batch():
    for path in ALL_TRIGGER_FILES:
        text = path.read_text(encoding="utf-8")
        assert "generate-folder" in text, \
            f"{path.name} must route folder ids to generate-folder"
