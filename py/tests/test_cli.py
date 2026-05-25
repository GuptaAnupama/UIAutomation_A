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
