import responses
import pytest
from ai_generator import jira_client, config


@pytest.fixture
def jira_creds(monkeypatch, tmp_path):
    monkeypatch.setenv("HOME", str(tmp_path))
    (tmp_path / ".config" / "jira").mkdir(parents=True)
    (tmp_path / ".config" / "jira" / "email").write_text("e@x.com")
    (tmp_path / ".config" / "jira" / "api_token").write_text("t")
    return config.load_jira_credentials()


@responses.activate
def test_fetch_issue_returns_story_object(jira_creds, fixture_json):
    responses.add(
        responses.GET,
        "https://constructiviq.atlassian.net/rest/api/3/issue/CIQ-11316",
        json=fixture_json("jira_CIQ-11316.json"),
        status=200,
    )

    story = jira_client.fetch_issue("CIQ-11316", jira_creds, tenant="constructiviq")

    assert story.key == "CIQ-11316"
    assert "Agentic AI" in story.summary
    assert story.description  # not empty
    assert isinstance(story.comments, list)


@responses.activate
def test_fetch_issue_raises_on_404(jira_creds):
    responses.add(
        responses.GET,
        "https://constructiviq.atlassian.net/rest/api/3/issue/CIQ-9999",
        json={"errorMessages": ["Issue does not exist"]},
        status=404,
    )

    with pytest.raises(jira_client.JiraNotFoundError):
        jira_client.fetch_issue("CIQ-9999", jira_creds, tenant="constructiviq")
