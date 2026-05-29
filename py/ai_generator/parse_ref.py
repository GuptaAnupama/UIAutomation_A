"""Parse a QMetry / Jira reference (URL, key, or free text) into the
deterministic --jira / --qmetry flags accepted by `ai_generator generate`.

Lets the AI tool stop guessing — paste the URL through `parse`, splice the
flags into the next call.
"""
from __future__ import annotations

import re
from dataclasses import asdict, dataclass
from typing import Optional

# URL forms
_TESTCASE_DETAIL = re.compile(r"TestCaseDetail/([A-Za-z0-9]+)")
_JIRA_BROWSE     = re.compile(r"/browse/(CIQ-\d+)")
# Key forms (word-boundary anchored so 'CIQ-TC-3370' never partially matches as Jira)
_QMETRY_KEY      = re.compile(r"\b(CIQ-TC-\d+)\b")
_QMETRY_SHORT    = re.compile(r"\b(TC-?\d+)\b")
_JIRA_KEY        = re.compile(r"\b(CIQ-\d+)\b")
_FOLDER_URL      = re.compile(r"folderId=(\d+)")


@dataclass
class ParsedRef:
    jira: Optional[str] = None
    qmetry: Optional[str] = None
    folder: Optional[str] = None

    def is_empty(self) -> bool:
        return not self.jira and not self.qmetry and not self.folder

    def to_flags(self) -> str:
        parts = []
        if self.jira:
            parts.append(f"--jira {self.jira}")
        if self.qmetry:
            parts.append(f"--qmetry {self.qmetry}")
        if self.folder:
            parts.append(f"--folder {self.folder}")
        return " ".join(parts)

    def to_dict(self) -> dict:
        return asdict(self)


def parse(text: str) -> ParsedRef:
    """Extract a Jira key and/or QMetry id from a URL, key, or free text."""
    ref = ParsedRef()

    # QMetry: encoded id from URL wins; then full CIQ-TC-XXXX key; then short TC-XXXX.
    m = _TESTCASE_DETAIL.search(text)
    if m:
        ref.qmetry = m.group(1)
    else:
        m = _QMETRY_KEY.search(text)
        if m:
            ref.qmetry = m.group(1)
        else:
            m = _QMETRY_SHORT.search(text)
            if m:
                ref.qmetry = m.group(1)

    # Jira: /browse/ URL wins, then bare CIQ-NNN. CIQ-TC-NNN is NOT matched as Jira
    # because '\b(CIQ-\d+)\b' requires digits immediately after the dash.
    m = _JIRA_BROWSE.search(text)
    if m:
        ref.jira = m.group(1)
    else:
        m = _JIRA_KEY.search(text)
        if m:
            ref.jira = m.group(1)

    m = _FOLDER_URL.search(text)
    if m:
        ref.folder = m.group(1)

    return ref
