"""Emits TestNG suite XML filtered by suite name + environment."""
from __future__ import annotations

from pathlib import Path
from typing import List, Optional
from jinja2 import Environment, FileSystemLoader, select_autoescape

from ai_generator.context_pack import TEMPLATES_DIR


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


def _render(suite: str, env: Optional[str]) -> str:
    j = Environment(
        loader=FileSystemLoader(TEMPLATES_DIR),
        autoescape=select_autoescape(["xml"]),
        keep_trailing_newline=True,
    )
    tmpl = j.get_template("testng_suite.xml.j2")
    return tmpl.render(
        suite_name=_suite_name(suite, env),
        include_groups=_groups(suite, env),
    )


def build_suite(suite: str, env: Optional[str]) -> str:
    return _render(suite, env)


def write_suite(out_path: Path, suite: str, env: Optional[str]) -> Path:
    out_path.write_text(_render(suite, env), encoding="utf-8")
    return out_path
