"""Assembles the AI-tool-agnostic context pack from gathered data."""
from __future__ import annotations

from pathlib import Path
from typing import List, Optional
from jinja2 import Environment, FileSystemLoader, select_autoescape

from ai_generator.jira_client import JiraStory
from ai_generator.qmetry_client import QmetryCase
from ai_generator.framework_index import MethodIndex
from ai_generator.refactor_planner import RefactorPlan


TEMPLATES_DIR = Path(__file__).parent / "templates"


def _env() -> Environment:
    return Environment(
        loader=FileSystemLoader(TEMPLATES_DIR),
        autoescape=select_autoescape([]),  # Markdown, no escaping needed
        keep_trailing_newline=True,
    )


def write_pack(*, out_root: Path, key: str, env: str, env_url: str,
               jira_story: Optional[JiraStory],
               qmetry_cases: List[QmetryCase],
               index: MethodIndex,
               refactor_plan: RefactorPlan,
               requires_login: bool,
               scope: str = "default",
               prefilled_page: Optional[str] = None,
               prefilled_requirements: Optional[List[str]] = None,
               vocab=None) -> Path:
    out_dir = out_root / key
    out_dir.mkdir(parents=True, exist_ok=True)

    from ai_generator.vocab import Vocabulary
    if vocab is None:
        vocab = Vocabulary()
    if prefilled_requirements is None:
        prefilled_requirements = []

    j = _env()
    prompt = j.get_template("prompt.md.j2").render(
        key=key, env=env, env_url=env_url,
        jira_story=jira_story,
        qmetry_cases=qmetry_cases,
        index_methods=[m.to_dict() for m in index.methods],
        refactor_plan=refactor_plan,
        requires_login=requires_login,
        scope=scope,
        prefilled_page=prefilled_page,
        prefilled_requirements=prefilled_requirements,
        vocab=vocab,
    )
    (out_dir / "prompt.md").write_text(prompt, encoding="utf-8", newline="")

    (out_dir / "framework-index.json").write_text(index.to_json(), encoding="utf-8", newline="")
    (out_dir / "qmetry-steps.md").write_text(_qmetry_md(qmetry_cases), encoding="utf-8", newline="")
    if jira_story is not None:
        (out_dir / "jira-story.md").write_text(_jira_md(jira_story), encoding="utf-8", newline="")
    if refactor_plan.refactor_suggestions or refactor_plan.step_matches:
        (out_dir / "refactor-plan.md").write_text(_refactor_md(refactor_plan), encoding="utf-8", newline="")

    return out_dir


def _qmetry_md(cases: List[QmetryCase]) -> str:
    parts: list[str] = []
    for c in cases:
        parts.append(f"# {c.case_id} — {c.summary}\n")
        for s in c.steps:
            parts.append(f"{s.order}. **{s.action}** → _{s.expected_result}_")
            if s.data:
                parts.append(f"   Data: `{s.data}`")
        parts.append("")
    return "\n".join(parts)


def _jira_md(story: JiraStory) -> str:
    parts = [f"# {story.key} — {story.summary}\n", story.description, ""]
    if story.comments:
        parts.append("## Comments\n")
        for c in story.comments:
            parts.append(f"- **{c.author}:** {c.body}")
    return "\n".join(parts)


def _refactor_md(plan: RefactorPlan) -> str:
    parts: list[str] = ["# Refactor Plan\n"]
    if plan.step_matches:
        parts.append("## Step → existing-method matches\n")
        for m in plan.step_matches:
            parts.append(
                f"- Step {m.step_order} `{m.step_action}` → "
                f"`{m.method_class}.{m.method_name}` (score {m.score})"
            )
        parts.append("")
    if plan.refactor_suggestions:
        parts.append("## Refactor suggestions\n")
        for s in plan.refactor_suggestions:
            parts.append(f"- **{s.class_name}**: {s.description}")
    return "\n".join(parts)
