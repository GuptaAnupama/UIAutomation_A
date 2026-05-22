from pathlib import Path
import pytest
from ai_generator import config


def test_load_jira_credentials_returns_email_and_token(tmp_path, monkeypatch):
    monkeypatch.setenv("HOME", str(tmp_path))
    (tmp_path / ".config" / "jira").mkdir(parents=True)
    (tmp_path / ".config" / "jira" / "email").write_text("ashok@example.com")
    (tmp_path / ".config" / "jira" / "api_token").write_text("tkn-abc")

    creds = config.load_jira_credentials()

    assert creds.email == "ashok@example.com"
    assert creds.api_token == "tkn-abc"


def test_load_jira_credentials_raises_when_missing(tmp_path, monkeypatch):
    monkeypatch.setenv("HOME", str(tmp_path))
    with pytest.raises(config.MissingCredentialsError) as exc:
        config.load_jira_credentials()
    assert "~/.config/jira/" in str(exc.value)


def test_load_qmetry_credentials_returns_key_and_base_url(tmp_path, monkeypatch):
    monkeypatch.setenv("HOME", str(tmp_path))
    (tmp_path / ".config" / "qmetry").mkdir(parents=True)
    (tmp_path / ".config" / "qmetry" / "api_key").write_text("qm-xyz")
    (tmp_path / ".config" / "qmetry" / "base_url").write_text("https://qtm/v2")

    creds = config.load_qmetry_credentials()

    assert creds.api_key == "qm-xyz"
    assert creds.base_url == "https://qtm/v2"


def test_resolve_env_url_reads_url_constants_via_grep():
    # Default to QA -> qa.constructiviq.com (from URLConstants.java in the repo)
    url = config.resolve_env_url("QA")
    assert "qa.constructiviq.com" in url
