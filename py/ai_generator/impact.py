"""Impact selection: resolve a change to seed node(s), reverse-traverse the
dependency graph, and return the impacted test classes."""
from __future__ import annotations

from typing import List, Optional, Set

from ai_generator.dependency_graph import Graph, page_id, req_id, node_kind


def _norm(name: str) -> str:
    n = name.strip().lower()
    if n.endswith("page"):
        n = n[:-4]
    return n


def _fuzzy_pages(graph: Graph, name: str) -> List[str]:
    target = _norm(name)
    out: list[str] = []
    for n in graph.nodes:
        if node_kind(n) == "Page" and _norm(n.split(":", 1)[1]) == target:
            out.append(n)
    return out


def resolve_seeds(graph: Graph, component: Optional[str] = None,
                  jira: Optional[str] = None,
                  changed: Optional[List[str]] = None) -> List[str]:
    seeds: list[str] = []
    names: list[str] = []
    if component:
        names.append(component)
    if changed:
        names.extend(changed)
    for name in names:
        pid = page_id(name)
        if pid in graph.nodes:
            seeds.append(pid)
        else:
            seeds.extend(_fuzzy_pages(graph, name))
    if jira:
        rid = req_id(jira)
        if rid in graph.nodes:
            seeds.append(rid)
    # dedupe, preserve order
    return list(dict.fromkeys(seeds))


def impacted_tests(graph: Graph, seeds: List[str]) -> List[str]:
    visited: Set[str] = set()
    queue = list(seeds)
    while queue:
        n = queue.pop(0)
        for pred in graph.predecessors(n):
            if pred not in visited:
                visited.add(pred)
                queue.append(pred)
    names = [n.split(":", 1)[1] for n in visited if node_kind(n) == "TestCase"]
    return sorted(names)
