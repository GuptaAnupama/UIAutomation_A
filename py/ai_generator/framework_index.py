"""Lightweight Java scanner that extracts method signatures + ExtentLogger
log strings from page objects and test classes. Regex-only — no full parser.

Outputs a JSON-serialisable MethodIndex consumed by context_pack and
refactor_planner.
"""
from __future__ import annotations

import json
import re
from dataclasses import dataclass, field
from pathlib import Path
from typing import List


METHOD_PATTERN = re.compile(
    r"(?:public|protected|private)\s+(?:static\s+)?[\w\<\>\[\],\s\?]+\s+"
    r"(?P<name>[A-Za-z_]\w*)\s*\(([^)]*)\)\s*(?:throws\s+[\w,\s]+)?\s*\{",
    re.MULTILINE,
)
EXTENT_LOG_PATTERN = re.compile(
    r'ExtentLogger\.pass\s*\(\s*"([^"]+)"',
)
CLASS_NAME_PATTERN = re.compile(r"\bclass\s+(\w+)")


@dataclass
class MethodInfo:
    file: str
    class_name: str
    name: str
    params: str
    body: str
    log_messages: List[str] = field(default_factory=list)

    def to_dict(self) -> dict:
        return {
            "file": self.file,
            "class": self.class_name,
            "name": self.name,
            "params": self.params,
            "body": self.body,
            "log_messages": self.log_messages,
        }


@dataclass
class MethodIndex:
    methods: List[MethodInfo] = field(default_factory=list)

    def to_dict(self) -> dict:
        return {"methods": [m.to_dict() for m in self.methods]}

    def to_json(self) -> str:
        return json.dumps(self.to_dict(), indent=2)


def parse_java_file(path: Path) -> List[MethodInfo]:
    text = path.read_text(encoding="utf-8")
    class_match = CLASS_NAME_PATTERN.search(text)
    class_name = class_match.group(1) if class_match else path.stem

    methods: list[MethodInfo] = []
    for m in METHOD_PATTERN.finditer(text):
        name = m.group("name")
        params = m.group(2).strip()
        # Skip constructors (name equals class name) and well-known noise
        if name == class_name:
            continue
        body = _extract_body(text, m.end() - 1)  # position of opening '{'
        logs = EXTENT_LOG_PATTERN.findall(body)
        methods.append(MethodInfo(
            file=str(path),
            class_name=class_name,
            name=name,
            params=params,
            body=body,
            log_messages=logs,
        ))
    return methods


def _extract_body(text: str, open_brace_idx: int) -> str:
    depth = 0
    for i in range(open_brace_idx, len(text)):
        ch = text[i]
        if ch == "{":
            depth += 1
        elif ch == "}":
            depth -= 1
            if depth == 0:
                return text[open_brace_idx : i + 1]
    return text[open_brace_idx:]  # unmatched — return the rest


def _iter_java(roots) -> "list[Path]":
    out: list[Path] = []
    for r in roots:
        r = Path(r)
        if r.is_dir():
            out.extend(sorted(r.rglob("*.java")))
        elif r.is_file() and r.suffix == ".java":
            out.append(r)
    return out


def build_index(roots) -> MethodIndex:
    index = MethodIndex()
    for java_file in _iter_java(roots):
        try:
            index.methods.extend(parse_java_file(java_file))
        except Exception:
            continue
    return index


import re as _re

TESTGRAPH_PATTERN = _re.compile(r"@TestGraph\s*\((?P<args>.*?)\)\s*(?:public|final|abstract|class|@)",
                                _re.DOTALL)


@dataclass
class TestGraphMeta:
    file: str
    class_name: str
    page_under_test: str = ""
    pages_touched: List[str] = field(default_factory=list)
    depends_on: List[str] = field(default_factory=list)
    produces: List[str] = field(default_factory=list)
    consumes: List[str] = field(default_factory=list)
    requirement_links: List[str] = field(default_factory=list)
    precondition: str = ""
    postcondition: str = ""

    def to_dict(self) -> dict:
        return {
            "file": self.file, "class": self.class_name,
            "pageUnderTest": self.page_under_test, "pagesTouched": self.pages_touched,
            "dependsOn": self.depends_on, "produces": self.produces,
            "consumes": self.consumes, "requirementLinks": self.requirement_links,
            "precondition": self.precondition, "postcondition": self.postcondition,
        }


def _str_arg(args: str, name: str) -> str:
    m = _re.search(name + r'\s*=\s*"([^"]*)"', args)
    return m.group(1) if m else ""


def _arr_arg(args: str, name: str) -> List[str]:
    m = _re.search(name + r'\s*=\s*\{([^}]*)\}', args)
    if not m:
        return []
    return [s.group(1) for s in _re.finditer(r'"([^"]*)"', m.group(1))]


def parse_testgraph_file(path: Path) -> List["TestGraphMeta"]:
    text = path.read_text(encoding="utf-8")
    class_match = CLASS_NAME_PATTERN.search(text)
    class_name = class_match.group(1) if class_match else path.stem
    metas: list[TestGraphMeta] = []
    for m in TESTGRAPH_PATTERN.finditer(text):
        args = m.group("args")
        metas.append(TestGraphMeta(
            file=str(path), class_name=class_name,
            page_under_test=_str_arg(args, "pageUnderTest"),
            pages_touched=_arr_arg(args, "pagesTouched"),
            depends_on=_arr_arg(args, "dependsOn"),
            produces=_arr_arg(args, "produces"),
            consumes=_arr_arg(args, "consumes"),
            requirement_links=_arr_arg(args, "requirementLinks"),
            precondition=_str_arg(args, "precondition"),
            postcondition=_str_arg(args, "postcondition"),
        ))
    return metas


def build_testgraph_index(roots) -> List["TestGraphMeta"]:
    metas: list[TestGraphMeta] = []
    for java_file in _iter_java(roots):
        try:
            metas.extend(parse_testgraph_file(java_file))
        except Exception:
            continue
    return metas
