"""Emits TestNG suite XML filtered by suite name + environment."""
from __future__ import annotations

import sys
from pathlib import Path
from typing import List, Optional
from jinja2 import Environment, FileSystemLoader, select_autoescape

from ai_generator.context_pack import TEMPLATES_DIR

# Repo-root-relative default location of the UI test sources, used to detect
# whether a requested suite actually has any tagged tests.
_DEFAULT_TEST_SRC = (
    TEMPLATES_DIR.parents[2]
    / "ui-automation/src/test/java/com/ciq/ui/automation/testcases"
)


def _suite_has_tests(suite: str, test_src: Path) -> bool:
    """True if any Java test source under test_src carries TestSuite.<suite>."""
    src = Path(test_src)
    if not src.exists():
        return True  # can't scan -> keep the group filter (conservative)
    token = f"TestSuite.{suite.upper()}"
    for p in src.rglob("*.java"):
        try:
            if token in p.read_text(encoding="utf-8", errors="ignore"):
                return True
        except OSError:
            continue
    return False


def _capitalize(name: str) -> str:
    return name[:1].upper() + name[1:].lower()


def _groups(suite: str, env: Optional[str]) -> List[str]:
    groups = [_capitalize(suite)]
    if env and env.upper() != "ALL":
        groups.append(f"env-{env.upper()}")
    return groups


def _suite_name(suite: str, env: Optional[str]) -> str:
    if env and env.upper() != "ALL":
        return f"{_capitalize(suite)}-{env.upper()}"
    return _capitalize(suite)


def _render(suite: str, env: Optional[str], include_groups: List[str]) -> str:
    j = Environment(
        loader=FileSystemLoader(TEMPLATES_DIR),
        autoescape=select_autoescape(["xml"]),
        keep_trailing_newline=True,
    )
    tmpl = j.get_template("testng_suite.xml.j2")
    return tmpl.render(
        suite_name=_suite_name(suite, env),
        include_groups=include_groups,
    )


def build_suite(suite: str, env: Optional[str], test_src: Optional[Path] = None) -> str:
    src = Path(test_src) if test_src is not None else _DEFAULT_TEST_SRC
    if _suite_has_tests(suite, src):
        return _render(suite, env, _groups(suite, env))
    # No test carries this suite tag -> keep the older execution method:
    # emit a full, unfiltered suite so every test in the package still runs,
    # instead of a group filter that would silently match nothing.
    print(
        f"[ai_generator] suite '{suite.upper()}' has no tagged tests; "
        "falling back to the full suite (all tests).",
        file=sys.stderr,
    )
    return _render(suite, env, [])


def write_suite(out_path: Path, suite: str, env: Optional[str],
                test_src: Optional[Path] = None) -> Path:
    out_path.write_text(build_suite(suite, env, test_src), encoding="utf-8", newline="")
    return out_path


def build_suite_from_classes(classes, suite_name: str = "Impact") -> str:
    j = Environment(
        loader=FileSystemLoader(TEMPLATES_DIR),
        autoescape=select_autoescape(["xml"]),
        keep_trailing_newline=True,
    )
    return j.get_template("testng_suite_classes.xml.j2").render(
        suite_name=suite_name, classes=list(classes),
    )


def write_suite_from_classes(out_path: Path, classes, suite_name: str = "Impact") -> Path:
    out_path.write_text(build_suite_from_classes(classes, suite_name), encoding="utf-8", newline="")
    return out_path
