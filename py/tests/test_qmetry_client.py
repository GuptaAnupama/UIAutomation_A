import responses
import pytest
from ai_generator import qmetry_client, config


@pytest.fixture
def qm_creds(monkeypatch, tmp_path):
    monkeypatch.setenv("HOME", str(tmp_path))
    (tmp_path / ".config" / "qmetry").mkdir(parents=True)
    (tmp_path / ".config" / "qmetry" / "api_key").write_text("k")
    (tmp_path / ".config" / "qmetry" / "base_url").write_text("https://qtm/v2")
    return config.load_qmetry_credentials()


@responses.activate
def test_fetch_case_returns_steps(qm_creds, fixture_json):
    responses.add(
        responses.GET,
        "https://qtm/v2/testcase/TC-sample",
        json=fixture_json("qmetry_TC-sample.json"),
        status=200,
    )

    case = qmetry_client.fetch_case("TC-sample", qm_creds)

    assert case.case_id  # truthy
    assert isinstance(case.steps, list)
    assert all(hasattr(s, "action") and hasattr(s, "expected_result") for s in case.steps)


@responses.activate
def test_linked_cases_returns_case_ids(qm_creds, fixture_json):
    responses.add(
        responses.GET,
        "https://qtm/v2/linkedtestcases?issueKey=CIQ-11316",
        json=fixture_json("qmetry_links_CIQ-11316.json"),
        status=200,
        match_querystring=True,
    )

    ids = qmetry_client.linked_cases("CIQ-11316", qm_creds)

    assert isinstance(ids, list)


@responses.activate
def test_fetch_case_raises_on_404(qm_creds):
    responses.add(
        responses.GET,
        "https://qtm/v2/testcase/TC-9999",
        json={"error": "not found"},
        status=404,
    )

    with pytest.raises(qmetry_client.QmetryNotFoundError):
        qmetry_client.fetch_case("TC-9999", qm_creds)
