import json
import responses
import pytest
from pathlib import Path
from ai_generator import batch_generator, config


@pytest.fixture
def qm_creds(monkeypatch, tmp_path):
    monkeypatch.setenv("HOME", str(tmp_path))
    (tmp_path / ".config" / "qmetry").mkdir(parents=True)
    (tmp_path / ".config" / "qmetry" / "api_key").write_text("k")
    (tmp_path / ".config" / "qmetry" / "base_url").write_text("https://qtm/v2")
    return config.load_qmetry_credentials()


def _seed_repo(tmp_path):
    """Minimal repo layout so framework_index/scope work."""
    po = tmp_path / "ui-automation/src/main/java/com/ciq/ui/automation/pageobjects"
    tc = tmp_path / "ui-automation/src/test/java/com/ciq/ui/automation/testcases"
    po.mkdir(parents=True); tc.mkdir(parents=True)
    return tmp_path


def _mock_list(folder_id, rows):
    responses.add(
        responses.POST, "https://qtm/v2/testcases/search",
        json={"total": len(rows), "startAt": 0, "maxResults": 50, "data": rows},
        status=200,
    )


def _mock_fetch_case(case_id, *, steps_total):
    """Mock fetch_case's 3 calls."""
    responses.add(responses.GET, f"https://qtm/v2/testcases/{case_id}",
                  json=[{"versionNo": 1, "isLatestVersion": True}], status=200)
    responses.add(responses.GET, f"https://qtm/v2/testcases/{case_id}/versions/1",
                  json={"data": {"id": case_id, "key": case_id, "summary": "sum"}}, status=200)
    steps = [{"seqNo": i+1, "stepDetails": f"do{i}", "expectedResult": "ok"}
             for i in range(steps_total)]
    responses.add(responses.POST,
                  f"https://qtm/v2/testcases/{case_id}/versions/1/teststeps/search",
                  json={"total": steps_total, "data": steps}, status=200)


@responses.activate
def test_skips_already_automated_and_stepless(qm_creds, tmp_path, monkeypatch):
    repo = _seed_repo(tmp_path)
    _mock_list(1500150, [
        {"id": "auto1", "key": "CIQ-TC-1", "isAutomated": True,  "summary": "auto"},
        {"id": "good1", "key": "CIQ-TC-2", "isAutomated": False, "summary": "good"},
        {"id": "empty1","key": "CIQ-TC-3", "isAutomated": False, "summary": "empty"},
    ])
    _mock_fetch_case("good1",  steps_total=2)
    _mock_fetch_case("empty1", steps_total=0)

    summary = batch_generator.batch_generate(
        folder_id=1500150, project_id=10000, creds=qm_creds,
        env="QA", env_url="https://qa.constructiviq.com",
        scope="framework", scope_path=None,
        requires_login=False, out_root=tmp_path / "out", repo_root=repo,
    )
    assert summary.counts == {"generated": 1, "no_steps": 1,
                              "already_automated": 1, "errors": 0}
    out = tmp_path / "out" / "folder-1500150"
    assert (out / "_common.md").exists()                      # shared, written once
    assert (out / "CIQ-TC-2" / "prompt.md").exists()           # generated case
    assert not (out / "CIQ-TC-1").exists()                     # auto -> skipped
    assert not (out / "CIQ-TC-3").exists()                     # stepless -> skipped
    sk = (out / "SKIPPED.md").read_text(encoding="utf-8")
    assert "CIQ-TC-1" in sk and "already automated" in sk
    assert "CIQ-TC-3" in sk and "no steps" in sk
    s = json.loads((out / "summary.json").read_text(encoding="utf-8"))
    assert s["counts"]["generated"] == 1


@responses.activate
def test_per_case_pack_references_common(qm_creds, tmp_path):
    repo = _seed_repo(tmp_path)
    _mock_list(1500150, [
        {"id": "g1", "key": "CIQ-TC-9", "isAutomated": False, "summary": "x"},
    ])
    _mock_fetch_case("g1", steps_total=1)
    batch_generator.batch_generate(
        folder_id=1500150, project_id=10000, creds=qm_creds,
        env="QA", env_url="https://qa.constructiviq.com",
        scope="framework", scope_path=None,
        requires_login=True, out_root=tmp_path / "out", repo_root=repo,
    )
    pack = (tmp_path / "out" / "folder-1500150" / "CIQ-TC-9" / "prompt.md").read_text(encoding="utf-8")
    assert "../_common.md" in pack            # link back
    assert "AuthenticatedBaseTest" in pack    # requires_login path
    assert "Confirm the mapping first" in pack


@responses.activate
def test_one_bad_case_does_not_abort_loop(qm_creds, tmp_path):
    repo = _seed_repo(tmp_path)
    _mock_list(1500150, [
        {"id": "ok",  "key": "CIQ-TC-1", "isAutomated": False, "summary": "ok"},
        {"id": "bad", "key": "CIQ-TC-2", "isAutomated": False, "summary": "bad"},
    ])
    _mock_fetch_case("ok", steps_total=1)
    # 'bad' GET versions returns 500 → _request raises → recorded as error
    responses.add(responses.GET, "https://qtm/v2/testcases/bad",
                  json={"e": "boom"}, status=500)
    summary = batch_generator.batch_generate(
        folder_id=1500150, project_id=10000, creds=qm_creds,
        env="QA", env_url="https://qa.constructiviq.com",
        scope="framework", scope_path=None,
        requires_login=False, out_root=tmp_path / "out", repo_root=repo,
    )
    assert summary.counts["generated"] == 1
    assert summary.counts["errors"] == 1
    sk = (tmp_path / "out" / "folder-1500150" / "SKIPPED.md").read_text(encoding="utf-8")
    assert "CIQ-TC-2" in sk and "error" in sk.lower()


@responses.activate
def test_all_skipped_returns_zero_generated(qm_creds, tmp_path):
    repo = _seed_repo(tmp_path)
    _mock_list(1500150, [
        {"id": "a", "key": "CIQ-TC-1", "isAutomated": True, "summary": "x"},
    ])
    summary = batch_generator.batch_generate(
        folder_id=1500150, project_id=10000, creds=qm_creds,
        env="QA", env_url="https://qa.constructiviq.com",
        scope="framework", scope_path=None,
        requires_login=False, out_root=tmp_path / "out", repo_root=repo,
    )
    assert summary.counts["generated"] == 0
