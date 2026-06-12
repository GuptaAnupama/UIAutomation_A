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


@responses.activate
def test_list_folder_cases_single_page(qm_creds):
    responses.add(
        responses.POST, f"{BASE}/testcases/search",
        json={"total": 2, "startAt": 0, "maxResults": 50, "data": [
            {"id": "id1", "key": "CIQ-TC-100", "summary": "first",  "isAutomated": False},
            {"id": "id2", "key": "CIQ-TC-101", "summary": "second", "isAutomated": True},
        ]}, status=200)
    rows = qmetry_client.list_folder_cases(1500150, 10000, qm_creds)
    assert [r["key"] for r in rows] == ["CIQ-TC-100", "CIQ-TC-101"]
    assert rows[0]["is_automated"] is False
    assert rows[1]["is_automated"] is True


@responses.activate
def test_list_folder_cases_paginates(qm_creds):
    responses.add(responses.POST, f"{BASE}/testcases/search",
                  json={"total": 3, "startAt": 0, "maxResults": 2, "data": [
                      {"id": "a", "key": "CIQ-TC-1", "summary": "x"},
                      {"id": "b", "key": "CIQ-TC-2", "summary": "y"},
                  ]}, status=200)
    responses.add(responses.POST, f"{BASE}/testcases/search",
                  json={"total": 3, "startAt": 2, "maxResults": 2, "data": [
                      {"id": "c", "key": "CIQ-TC-3", "summary": "z"},
                  ]}, status=200)
    rows = qmetry_client.list_folder_cases(1500150, 10000, qm_creds, page_size=2)
    assert [r["key"] for r in rows] == ["CIQ-TC-1", "CIQ-TC-2", "CIQ-TC-3"]


@responses.activate
def test_list_folder_cases_empty(qm_creds):
    responses.add(responses.POST, f"{BASE}/testcases/search",
                  json={"total": 0, "startAt": 0, "maxResults": 50, "data": []}, status=200)
    assert qmetry_client.list_folder_cases(1500150, 10000, qm_creds) == []


@responses.activate
def test_list_folder_cases_respects_max_cap(qm_creds):
    responses.add(responses.POST, f"{BASE}/testcases/search",
                  json={"total": 999, "startAt": 0, "maxResults": 50,
                        "data": [{"id": f"i{n}", "key": f"CIQ-TC-{n}", "summary": "x"} for n in range(50)]},
                  status=200)
    rows = qmetry_client.list_folder_cases(1500150, 10000, qm_creds, page_size=50, max_cases=50)
    assert len(rows) == 50  # stops at the cap; doesn't request more
