import sys
from pathlib import Path
import pytest
from ai_generator import cli


def test_help_exits_zero(capsys):
    with pytest.raises(SystemExit) as e:
        cli.main(["--help"])
    assert e.value.code == 0


def test_suite_subcommand_writes_xml(tmp_path):
    out = tmp_path / "testng-sanity-qa.xml"
    rc = cli.main(["suite", "--suite", "SANITY", "--env", "QA", "--out", str(out)])
    assert rc == 0
    assert out.exists()
    assert "Sanity" in out.read_text(encoding="utf-8")


def test_generate_subcommand_requires_jira_or_qmetry():
    with pytest.raises(SystemExit) as e:
        cli.main(["generate"])
    assert e.value.code != 0


import os
from pathlib import Path


def _write_fixture_tree(tmp_path):
    d = tmp_path / "po"
    d.mkdir()
    (d / "LoginPageTest.java").write_text(
        '@TestGraph(pageUnderTest = "LoginPage", pagesTouched = {"LoginPage"})\n'
        'public final class LoginPageTest extends BaseTest { void a() {} }\n'
    )
    return d


def test_impact_writes_suite(tmp_path, monkeypatch):
    src = _write_fixture_tree(tmp_path)
    out = tmp_path / "testng-impact.xml"
    monkeypatch.setattr(cli, "TESTCASES_DIR", src, raising=False)
    rc = cli.main(["impact", "--component", "LoginPage",
                   "--scan-dir", str(src), "--out", str(out)])
    assert rc == 0
    assert out.exists()
    assert "LoginPageTest" in out.read_text(encoding="utf-8")


def test_impact_unknown_component_exits_nonzero(tmp_path):
    src = _write_fixture_tree(tmp_path)
    rc = cli.main(["impact", "--component", "NoSuchPage",
                   "--scan-dir", str(src), "--print"])
    assert rc != 0


def test_impact_print_lists_tests(tmp_path, capsys):
    src = _write_fixture_tree(tmp_path)
    rc = cli.main(["impact", "--component", "LoginPage",
                   "--scan-dir", str(src), "--print"])
    assert rc == 0
    assert "LoginPageTest" in capsys.readouterr().out


def test_derive_page_from_touched_class():
    assert cli._derive_page_name("ProjectPageTest", None, []) == "ProjectPage"


def test_derive_page_from_component():
    assert cli._derive_page_name(None, "LoginPage", []) == "LoginPage"


def test_derive_page_from_qmetry_summary():
    from ai_generator.qmetry_client import QmetryCase
    cases = [QmetryCase(case_id="TC-1", summary="Verify the DashboardPage filters", steps=[])]
    assert cli._derive_page_name(None, None, cases) == "DashboardPage"


def test_derive_page_returns_none_when_unknown():
    assert cli._derive_page_name(None, None, []) is None


def test_generate_scoped_without_path_exits_nonzero(tmp_path, monkeypatch):
    monkeypatch.setenv("HOME", str(tmp_path))  # no creds -> but scope check happens first
    rc = cli.main(["generate", "--qmetry", "TC-1", "--scope", "scoped"])
    assert rc != 0


def test_requirement_links_from_jira():
    assert cli._requirement_links("CIQ-11316") == ["CIQ-11316"]


def test_requirement_links_empty_without_jira():
    assert cli._requirement_links(None) == []


def test_parse_subcommand_prints_flags(capsys):
    rc = cli.main(["parse",
        "https://constructiviq.atlassian.net/jira/apps/x/y/TestCaseDetail/gK9bfoKkCQEjZ2/1?projectKey=CIQ"])
    assert rc == 0
    out = capsys.readouterr().out.strip()
    assert out == "--qmetry gK9bfoKkCQEjZ2"


def test_parse_subcommand_no_match_exits_2(capsys):
    rc = cli.main(["parse", "hello world, automate the login flow"])
    assert rc == 2
    assert "no parseable" in capsys.readouterr().err


def test_parse_subcommand_json(capsys):
    import json
    rc = cli.main(["parse", "CIQ-TC-27", "--json"])
    assert rc == 0
    parsed = json.loads(capsys.readouterr().out)
    assert parsed == {"jira": None, "qmetry": "CIQ-TC-27", "folder": None}
