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


def build_index(root: Path) -> MethodIndex:
    index = MethodIndex()
    for java_file in sorted(root.rglob("*.java")):
        try:
            index.methods.extend(parse_java_file(java_file))
        except Exception:
            # Skip unparseable file; framework will note this in the pack
            continue
    return index
