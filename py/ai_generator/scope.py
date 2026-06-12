"""Resolve a scan mode to the exact paths framework_index should scan.

Pure: only Path.exists() checks. Returns directories and/or files.
"""
from __future__ import annotations

from pathlib import Path
from typing import List, Optional

_UI = "ui-automation/src"
_PAGEOBJECTS = _UI + "/main/java/com/ciq/ui/automation/pageobjects"
_TESTCASES = _UI + "/test/java/com/ciq/ui/automation/testcases"


def _framework_dirs(repo_root: Path) -> List[Path]:
    return [repo_root / _PAGEOBJECTS, repo_root / _TESTCASES]


def resolve_scan_paths(mode: Optional[str], *, page: Optional[str] = None,
                       scope_path: Optional[str] = None,
                       repo_root) -> List[Path]:
    repo_root = Path(repo_root)

    if mode == "manual":
        return []
    if mode == "full":
        return [repo_root / _UI / "main/java", repo_root / _UI / "test/java"]
    if mode == "framework":
        return _framework_dirs(repo_root)
    if mode == "scoped":
        if not scope_path:
            raise ValueError("scoped mode requires --scope-path")
        p = Path(scope_path)
        if not p.is_absolute():
            p = repo_root / scope_path
        if not p.exists():
            raise ValueError(f"--scope-path does not exist: {p}")
        return [p]

    # default (mode is None): scope to the page-under-test's files, else framework
    if page:
        po = repo_root / _PAGEOBJECTS / f"{page}.java"
        tc = repo_root / _TESTCASES / f"{page}Test.java"
        hits = [p for p in (po, tc) if p.exists()]
        if hits:
            return hits
    return _framework_dirs(repo_root)
