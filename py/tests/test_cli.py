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
