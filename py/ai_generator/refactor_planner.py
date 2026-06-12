"""Matches QMetry steps to existing framework methods (reuse) and proposes
page-object-wide refactors when a touched file has clear duplication.

Matching strategy is intentionally simple: bag-of-words overlap between the
QMetry step action and the method's log_messages + name. Good enough for
the AI tool to pick reuse over recreation; the pack also includes full
method bodies so the AI can disambiguate.
"""
from __future__ import annotations

import re
from collections import Counter
from dataclasses import dataclass, field
from typing import List, Optional

from ai_generator.framework_index import MethodIndex, MethodInfo
from ai_generator.qmetry_client import QmetryCase


@dataclass
class StepMatch:
    step_order: int
    step_action: str
    method_name: str
    method_class: str
    score: float


@dataclass
class RefactorSuggestion:
    class_name: str
    description: str


@dataclass
class RefactorPlan:
    step_matches: List[StepMatch] = field(default_factory=list)
    refactor_suggestions: List[RefactorSuggestion] = field(default_factory=list)


_STOPWORDS = {
    "the", "a", "an", "to", "on", "in", "of", "and", "or", "for", "is", "are",
    "be", "with", "this", "that", "click", "enter", "should",
}
_WORD = re.compile(r"[a-zA-Z]+")
_PREFIX_WEIGHT = 0.75  # morphological/prefix match counts below an exact match


def _bag(text: str) -> Counter:
    return Counter(
        w for w in (m.group(0).lower() for m in _WORD.finditer(text or ""))
        if w not in _STOPWORDS and len(w) > 2
    )


def _prefix_related(a: str, b: str) -> bool:
    """True when one token is a prefix of the other (>=3 chars), e.g.
    'log'/'logged' or 'user'/'username'. Catches morphological variants the
    exact bag-of-words overlap misses."""
    short, long = (a, b) if len(a) <= len(b) else (b, a)
    return len(short) >= 3 and long.startswith(short)


def _score(step_action: str, method: MethodInfo) -> float:
    step_bag = _bag(step_action)
    if not step_bag:
        return 0.0
    method_bag = _bag(" ".join(method.log_messages) + " " + method.name)
    if not method_bag:
        return 0.0
    method_words = set(method_bag)
    weighted = 0.0
    for word, count in step_bag.items():
        if word in method_words:
            weighted += count  # exact match dominates
        elif any(_prefix_related(word, mw) for mw in method_words):
            weighted += _PREFIX_WEIGHT * count
    return weighted / max(1, sum(step_bag.values()))


def plan(case: QmetryCase, index: MethodIndex, touched_class: Optional[str] = None) -> RefactorPlan:
    rp = RefactorPlan()
    for step in case.steps:
        best_score = 0.0
        best: Optional[MethodInfo] = None
        for m in index.methods:
            s = _score(step.action, m)
            if s > best_score:
                best_score = s
                best = m
        if best and best_score >= 0.3:
            rp.step_matches.append(StepMatch(
                step_order=step.order, step_action=step.action,
                method_name=best.name, method_class=best.class_name,
                score=round(best_score, 3),
            ))

    if touched_class:
        rp.refactor_suggestions.extend(_propose_dedup(index, touched_class))
    return rp


def _propose_dedup(index: MethodIndex, touched_class: str) -> List[RefactorSuggestion]:
    """Find ≥2 near-duplicate consecutive statements across methods of the touched class."""
    methods_in_class = [m for m in index.methods if m.class_name == touched_class]
    if not methods_in_class:
        return []
    # Naive heuristic: count repeated non-empty statements across method bodies.
    # Split on both newlines and ';' so multiple statements packed onto one
    # physical line are still compared individually.
    line_counts: Counter[str] = Counter()
    for m in methods_in_class:
        fragments = re.split(r"[;\n]", m.body)
        for raw in fragments:
            stmt = raw.strip().strip("{}").strip()
            if len(stmt) > 15 and "{" not in stmt and "}" not in stmt:
                line_counts[stmt] += 1
    duplicates = [line for line, count in line_counts.items() if count >= 2]
    suggestions: list[RefactorSuggestion] = []
    if duplicates:
        suggestions.append(RefactorSuggestion(
            class_name=touched_class,
            description=(
                f"Found {len(duplicates)} repeated code lines across methods in {touched_class}. "
                f"Consider extracting a private helper for: "
                + "; ".join(duplicates[:3]) + ("..." if len(duplicates) > 3 else "")
            ),
        ))
    return suggestions
