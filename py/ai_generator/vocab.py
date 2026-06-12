"""Derive a suggestion vocabulary from existing @TestGraph annotations.

Pure: operates on TestGraphMeta objects (from framework_index). The set of
values already in use across the suite IS the vocabulary — no separate file.
"""
from __future__ import annotations

from dataclasses import dataclass, field
from typing import List

from ai_generator.framework_index import TestGraphMeta


@dataclass
class Vocabulary:
    pages: List[str] = field(default_factory=list)
    produces: List[str] = field(default_factory=list)
    consumes: List[str] = field(default_factory=list)
    depends_on: List[str] = field(default_factory=list)

    def to_dict(self) -> dict:
        return {
            "pages": self.pages, "produces": self.produces,
            "consumes": self.consumes, "depends_on": self.depends_on,
        }


def derive_vocabulary(metas: List[TestGraphMeta]) -> Vocabulary:
    pages, produces, consumes, depends = set(), set(), set(), set()
    for m in metas:
        if m.page_under_test:
            pages.add(m.page_under_test)
        pages.update(m.pages_touched)
        produces.update(m.produces)
        consumes.update(m.consumes)
        depends.update(m.depends_on)
    return Vocabulary(
        pages=sorted(pages), produces=sorted(produces),
        consumes=sorted(consumes), depends_on=sorted(depends),
    )
