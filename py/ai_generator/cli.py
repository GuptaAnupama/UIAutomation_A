"""CLI entry point — dispatches `generate`, `suite`, and `impact` subcommands."""
from __future__ import annotations

import argparse
import sys
from pathlib import Path
from typing import List, Optional

from ai_generator import config, jira_client, qmetry_client
from ai_generator import framework_index, refactor_planner, context_pack, suite_builder
from ai_generator import dependency_graph, impact as impact_mod

_REPO_ROOT = Path(__file__).resolve().parents[2]
TESTCASES_DIR = _REPO_ROOT / "ui-automation/src/test/java/com/ciq/ui/automation/testcases"


def _parser() -> argparse.ArgumentParser:
    p = argparse.ArgumentParser(prog="ai_generator", description="Generate Playwright Java automation from Jira+QMetry")
    sub = p.add_subparsers(dest="cmd", required=True)

    g = sub.add_parser("generate", help="Generate a context pack")
    g.add_argument("--jira", help="Jira issue key (e.g. CIQ-11316)")
    g.add_argument("--qmetry", help="QMetry test case ID (e.g. TC-1234)")
    g.add_argument("--env", default="QA", choices=["DEMO", "QA", "PERF", "PROD"])
    g.add_argument("--out", default=".ai-generator", help="Output root directory")
    g.add_argument("--touched-class", help="Page object to refactor-scope to")
    g.add_argument("--login", action="store_true", help="Mark test as login-required")

    s = sub.add_parser("suite", help="Emit a TestNG suite XML")
    s.add_argument("--suite", required=True, choices=["SMOKE", "SANITY", "REGRESSION"])
    s.add_argument("--env", default=None, choices=["DEMO", "QA", "PERF", "PROD"])
    s.add_argument("--out", required=True, help="Output XML path")

    imp = sub.add_parser("impact", help="Select tests impacted by a change and emit a suite")
    imp.add_argument("--component", help="Changed component/page name")
    imp.add_argument("--jira", help="Changed Jira issue key (CIQ-XXXX)")
    imp.add_argument("--changed-components", help="Comma-separated component list")
    imp.add_argument("--scan-dir", default=None,
                     help="Dir to scan for @TestGraph (default: ui-automation testcases)")
    imp.add_argument("--out", help="Output suite XML path")
    imp.add_argument("--print", action="store_true", dest="print_only",
                     help="List impacted tests instead of writing a suite")

    return p


def main(argv: Optional[List[str]] = None) -> int:
    args = _parser().parse_args(argv if argv is not None else sys.argv[1:])

    if args.cmd == "suite":
        suite_builder.write_suite(Path(args.out), args.suite, args.env)
        print(f"Wrote {args.out}")
        return 0

    if args.cmd == "generate":
        if not args.jira and not args.qmetry:
            print("error: at least one of --jira or --qmetry is required", file=sys.stderr)
            raise SystemExit(2)
        return _generate(args)

    if args.cmd == "impact":
        return _impact(args)

    return 1


def _impact(args) -> int:
    scan_dir = Path(args.scan_dir) if args.scan_dir else TESTCASES_DIR
    metas = framework_index.build_testgraph_index([scan_dir])
    graph = dependency_graph.build_graph(metas)
    changed = [c.strip() for c in args.changed_components.split(",")] if args.changed_components else None
    seeds = impact_mod.resolve_seeds(graph, component=args.component,
                                     jira=args.jira, changed=changed)
    if not seeds:
        print("error: change did not resolve to any known graph node", file=sys.stderr)
        return 2
    tests = impact_mod.impacted_tests(graph, seeds)
    if not tests:
        print("error: no impacted tests found for the given change", file=sys.stderr)
        return 2
    if args.print_only or not args.out:
        print("Impacted tests:")
        for t in tests:
            print(f"  - {t}")
        return 0
    suite_builder.write_suite_from_classes(Path(args.out), tests, suite_name="Impact")
    print(f"Wrote {args.out} with {len(tests)} impacted test(s)")
    return 0


def _generate(args) -> int:
    env_url = config.resolve_env_url(args.env)
    repo_root = Path(__file__).resolve().parents[2]

    jira_story = None
    qmetry_case_ids: list[str] = []
    if args.jira:
        jc = config.load_jira_credentials()
        jira_story = jira_client.fetch_issue(args.jira, jc)
        try:
            qm_creds = config.load_qmetry_credentials()
            qmetry_case_ids = qmetry_client.linked_cases(args.jira, qm_creds)
        except config.MissingCredentialsError:
            qmetry_case_ids = []

    if args.qmetry:
        qmetry_case_ids.append(args.qmetry)

    qm_creds = config.load_qmetry_credentials()
    qmetry_cases = [qmetry_client.fetch_case(cid, qm_creds) for cid in qmetry_case_ids]

    idx = framework_index.build_index(
        repo_root / "ui-automation/src/main/java/com/ciq/ui/automation/pageobjects"
    )

    plan = refactor_planner.plan(
        qmetry_cases[0] if qmetry_cases else qmetry_client.QmetryCase(case_id="?", summary="", steps=[]),
        idx,
        touched_class=args.touched_class,
    )

    key = args.jira or args.qmetry
    out_dir = context_pack.write_pack(
        out_root=Path(args.out),
        key=key, env=args.env, env_url=env_url,
        jira_story=jira_story,
        qmetry_cases=qmetry_cases,
        index=idx,
        refactor_plan=plan,
        requires_login=args.login,
    )
    print(f"Wrote {out_dir}")
    return 0
