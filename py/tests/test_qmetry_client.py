import responses
import pytest
from ai_generator import qmetry_client, config

BASE = "https://qtm/rest/api/latest"
CID = "gK9bfoKkCQEjZ2"


@pytest.fixture
def qm_creds(monkeypatch, tmp_path):
    monkeypatch.setenv("HOME", str(tmp_path))
    (tmp_path / ".config" / "qmetry").mkdir(parents=True)
    (tmp_path / ".config" / "qmetry" / "api_key").write_text("k")
    (tmp_path / ".config" / "qmetry" / "base_url").write_text(BASE)
    return config.load_qmetry_credentials()


@responses.activate
def test_fetch_case_returns_qtm4j_case_with_steps(qm_creds, fixture_json):
    responses.add(responses.GET, f"{BASE}/testcases/{CID}",
                  json=fixture_json("qmetry_qtm4j_versions.json"), status=200)
    responses.add(responses.GET, f"{BASE}/testcases/{CID}/versions/1",
                  json=fixture_json("qmetry_qtm4j_detail.json"), status=200)
    responses.add(responses.POST, f"{BASE}/testcases/{CID}/versions/1/teststeps/search",
                  json=fixture_json("qmetry_qtm4j_steps.json"), status=200)

    case = qmetry_client.fetch_case(CID, qm_creds)

    assert case.case_id == "CIQ-TC-27"
    assert case.summary == "To verify the presence of password field"
    assert len(case.steps) == 2
    assert case.steps[0].order == 1
    assert case.steps[0].action == "Open CIQ QA"
    assert case.steps[0].expected_result == "User should land on CIQ QA Login page"
    assert case.steps[1].action == "Verify the presence of Password field"
    assert case.steps[1].expected_result == "Password text field should be visible"


@responses.activate
def test_fetch_case_raises_on_404(qm_creds):
    responses.add(responses.GET, f"{BASE}/testcases/NOPE",
                  json={"success": False}, status=404)
    with pytest.raises(qmetry_client.QmetryNotFoundError):
        qmetry_client.fetch_case("NOPE", qm_creds)


@responses.activate
def test_fetch_case_raises_on_403(qm_creds):
    responses.add(responses.GET, f"{BASE}/testcases/{CID}",
                  json={"code": "CO.INVALID_API_KEY"}, status=403)
    with pytest.raises(qmetry_client.QmetryAuthError):
        qmetry_client.fetch_case(CID, qm_creds)


def test_linked_cases_returns_empty_list_until_verified(qm_creds):
    # Documented best-effort: returns [] so the --jira flow degrades gracefully.
    assert qmetry_client.linked_cases("CIQ-11316", qm_creds) == []
