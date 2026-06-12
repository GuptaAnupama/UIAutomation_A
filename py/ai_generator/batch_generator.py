"""Folder-level orchestrator: enumerate a QMetry folder, write one shared
`_common.md` and per-case `prompt.md` packs. Skip rules + summary per spec.
"""
from __future__ import annotations

import json
import re
from dataclasses import dataclass, field
from pathlib import Path
from typing import Optional

from jinja2 import Environment, FileSystemLoader, select_autoescape

from ai_generator import framework_index, refactor_planner, scope as scope_mod, vocab
from ai_generator import qmetry_client
from ai_generator.context_pack import TEMPLATES_DIR
from ai_generator.qmetry_client import QmetryCredentials


@dataclass
class BatchSummary:
    counts: dict = field(default_factory=lambda: {
        "generated": 0, "no_steps": 0, "already_automated": 0, "errors": 0,
    })
    out_dir: Path = Path(".")


_PAGE_RE = re.compile(r"([A-Z][A-Za-z]+Page)")


def _derive_page(summary: str) -> Optional[str]:
    m = _PAGE_RE.search(summary or "")
    return m.group(1) if m else None


def _env() -> Environment:
    return Environment(
        loader=FileSystemLoader(TEMPLATES_DIR),
        autoescape=select_autoescape([]),
        keep_trailing_newline=True,
    )


def _testcases_dir(repo_root: Path) -> Path:
    return repo_root / "ui-automation/src/test/java/com/ciq/ui/automation/testcases"


def batch_generate(*, folder_id: int, project_id: int, creds: QmetryCredentials,
                   env: str, env_url: str,
                   scope: Optional[str], scope_path: Optional[str],
                   requires_login: bool,
                   out_root: Path, repo_root: Path) -> BatchSummary:
    out_root = Path(out_root)
    repo_root = Path(repo_root)
    folder_out = out_root / f"folder-{folder_id}"
    folder_out.mkdir(parents=True, exist_ok=True)

    # Shared work — ONCE per batch.
    paths = scope_mod.resolve_scan_paths(scope, page=None, scope_path=scope_path,
                                         repo_root=repo_root)
    index = framework_index.build_index(paths)
    metas = framework_index.build_testgraph_index([_testcases_dir(repo_root)])
    vocabulary = vocab.derive_vocabulary(metas)

    jenv = _env()
    common = jenv.get_template("prompt_batch_common.md.j2").render(
        folder_id=folder_id, env=env, env_url=env_url,
        scope=(scope or "default"),
        index_methods=[m.to_dict() for m in index.methods],
    )
    (folder_out / "_common.md").write_text(common, encoding="utf-8", newline="")
    (folder_out / "framework-index.json").write_text(index.to_json(), encoding="utf-8", newline="")

    summary = BatchSummary(out_dir=folder_out)
    skipped: list[tuple[dict, str]] = []
    rows = qmetry_client.list_folder_cases(folder_id, project_id, creds)

    case_tmpl = jenv.get_template("prompt_batch_case.md.j2")
    for row in rows:
        if row.get("is_automated"):
            skipped.append((row, "already automated"))
            summary.counts["already_automated"] += 1
            continue
        try:
            case = qmetry_client.fetch_case(row["id"], creds)
            if not case.steps:
                skipped.append((row, "no steps"))
                summary.counts["no_steps"] += 1
                continue
            plan = refactor_planner.plan(case, index, touched_class=None)
            case_key = row.get("key") or case.case_id
            case_dir = folder_out / case_key
            case_dir.mkdir(parents=True, exist_ok=True)
            page = _derive_page(row.get("summary") or case.summary)
            rendered = case_tmpl.render(
                case=case, refactor_plan=plan,
                env=env, env_url=env_url, scope=(scope or "default"),
                requires_login=requires_login,
                vocab=vocabulary,
                prefilled_page=page,
                prefilled_requirements=[],
            )
            (case_dir / "prompt.md").write_text(rendered, encoding="utf-8", newline="")
            # Tiny QMetry-steps sidecar (mirrors single-case generate).
            steps_md = [f"# {case.case_id} — {case.summary}\n"]
            for s in case.steps:
                steps_md.append(f"{s.order}. **{s.action}** → _{s.expected_result}_")
            (case_dir / "qmetry-steps.md").write_text("\n".join(steps_md), encoding="utf-8", newline="")
            summary.counts["generated"] += 1
        except Exception as e:  # one bad case must not abort the loop
            skipped.append((row, f"error: {e.__class__.__name__}: {e}"))
            summary.counts["errors"] += 1

    # SKIPPED.md
    lines = ["# Skipped cases", ""]
    for row, reason in skipped:
        lines.append(f"- {row.get('key', '?')} — {reason}")
    (folder_out / "SKIPPED.md").write_text("\n".join(lines) + "\n", encoding="utf-8", newline="")

    # summary.json
    (folder_out / "summary.json").write_text(json.dumps({
        "folder_id": folder_id, "project_id": project_id,
        "counts": summary.counts,
        "skipped": [{"key": r.get("key"), "reason": reason} for r, reason in skipped],
    }, indent=2), encoding="utf-8", newline="")

    return summary
