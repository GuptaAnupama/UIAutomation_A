"""Directed dependency graph for impact analysis.

Edge convention: an edge X -> Y means "X depends on / is affected by changes
to Y". Impact analysis therefore reverse-traverses (predecessors) from a seed
to collect everything that transitively depends on it.

Edges are built from ACTION/state metadata only (pagesTouched, dependsOn,
produces, consumes, requirementLinks). Verification (expectedResult) never
produces an edge — so a verification-only change cannot ripple.
"""
from __future__ import annotations

from dataclasses import dataclass, field
from typing import Dict, List, Set

from ai_generator.framework_index import TestGraphMeta


def tc_id(name: str) -> str:   return f"TestCase:{name}"
def page_id(name: str) -> str: return f"Page:{name}"
def data_id(name: str) -> str: return f"DataArtifact:{name}"
def req_id(name: str) -> str:  return f"Requirement:{name}"
def node_kind(node_id: str) -> str: return node_id.split(":", 1)[0]


@dataclass
class Graph:
    nodes: Set[str] = field(default_factory=set)
    edges: Dict[str, Set[str]] = field(default_factory=dict)   # src -> {dst}
    redges: Dict[str, Set[str]] = field(default_factory=dict)  # dst -> {src}

    def add_node(self, n: str) -> None:
        self.nodes.add(n)
        self.edges.setdefault(n, set())
        self.redges.setdefault(n, set())

    def add_edge(self, src: str, dst: str) -> None:
        self.add_node(src)
        self.add_node(dst)
        self.edges[src].add(dst)
        self.redges[dst].add(src)

    def predecessors(self, n: str) -> Set[str]:
        return self.redges.get(n, set())


def build_graph(metas: List[TestGraphMeta]) -> Graph:
    g = Graph()
    for m in metas:
        tc = tc_id(m.class_name)
        g.add_node(tc)
        pages = list(m.pages_touched)
        if m.page_under_test and m.page_under_test not in pages:
            pages.append(m.page_under_test)
        for p in pages:
            g.add_edge(tc, page_id(p))            # tc depends on page
        for d in m.depends_on:
            g.add_edge(tc, tc_id(d))              # tc depends on other test
        for r in m.requirement_links:
            g.add_edge(tc, req_id(r))             # tc depends on requirement
        for c in m.consumes:
            g.add_edge(tc, data_id(c))            # tc depends on data it consumes
        for p in m.produces:
            g.add_edge(data_id(p), tc)            # data depends on its producer
    return g
