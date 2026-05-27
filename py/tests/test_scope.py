from pathlib import Path
import pytest
from ai_generator import scope

PO = "ui-automation/src/main/java/com/ciq/ui/automation/pageobjects"
TC = "ui-automation/src/test/java/com/ciq/ui/automation/testcases"


def _repo(tmp_path):
    (tmp_path / PO).mkdir(parents=True)
    (tmp_path / TC).mkdir(parents=True)
    (tmp_path / PO / "LoginPage.java").write_text("class LoginPage {}")
    (tmp_path / TC / "LoginPageTest.java").write_text("class LoginPageTest {}")
    return tmp_path


def test_manual_returns_empty(tmp_path):
    assert scope.resolve_scan_paths("manual", repo_root=_repo(tmp_path)) == []


def test_framework_returns_two_dirs(tmp_path):
    r = _repo(tmp_path)
    paths = scope.resolve_scan_paths("framework", repo_root=r)
    assert set(paths) == {r / PO, r / TC}


def test_full_returns_main_and_test_roots(tmp_path):
    r = _repo(tmp_path)
    paths = scope.resolve_scan_paths("full", repo_root=r)
    assert r / "ui-automation/src/main/java" in paths
    assert r / "ui-automation/src/test/java" in paths


def test_scoped_returns_given_path(tmp_path):
    r = _repo(tmp_path)
    paths = scope.resolve_scan_paths("scoped", scope_path=PO, repo_root=r)
    assert paths == [r / PO]


def test_scoped_without_path_raises(tmp_path):
    with pytest.raises(ValueError):
        scope.resolve_scan_paths("scoped", repo_root=_repo(tmp_path))


def test_scoped_nonexistent_path_raises(tmp_path):
    with pytest.raises(ValueError):
        scope.resolve_scan_paths("scoped", scope_path="nope/here", repo_root=_repo(tmp_path))


def test_default_with_page_returns_page_files(tmp_path):
    r = _repo(tmp_path)
    paths = scope.resolve_scan_paths(None, page="LoginPage", repo_root=r)
    assert set(paths) == {r / PO / "LoginPage.java", r / TC / "LoginPageTest.java"}


def test_default_without_page_falls_back_to_framework(tmp_path):
    r = _repo(tmp_path)
    paths = scope.resolve_scan_paths(None, repo_root=r)
    assert set(paths) == {r / PO, r / TC}
