"""CLI entry point — dispatches `generate`, `suite`, and `impact` subcommands."""
from __future__ import annotations

import argparse
import sys
from pathlib import Path
from typing import List, Optional

from ai_generator import config, jira_client, qmetry_client
from ai_generator import framework_index, refactor_planner, context_pack, suite_builder
from ai_generator import dependency_graph, impact as impact_mod

import re as _re
from ai_generator import scope as scope_mod
from ai_generator import vocab as vocab_mod

_REPO_ROOT = Path(__file__).resolve().parents[2]
TESTCASES_DIR = _REPO_ROOT / "ui-automation/src/test/java/com/ciq/ui/automation/testcases"


def _derive_page_name(touched_class, component, qmetry_cases):
    if touched_class:
        return touched_class[:-4] if touched_class.endswith("Test") else touched_class
    if component:
        return component
    for c in qmetry_cases:
        m = _re.search(r"([A-Z][A-Za-z]+Page)", c.summary or "")
        if m:
            return m.group(1)
    return None


def _requirement_links(jira):
    return [jira] if jira else []


def _parser() -> argparse.ArgumentParser:
    p = argparse.ArgumentParser(prog="ai_generator", description="Generate Playwright Java automation from Jira+QMetry")
    sub = p.add_subparsers(dest="cmd", required=True)

    g = sub.add_parser("generate", help="Generate a context pack")
    g.add_argument("--jira", help="Jira issue key (e.g. CIQ-11316)")
    g.add_argument("--qmetry", help="QMetry test case ID (e.g. TC-1234)")
    g.add_argument("--env", default=None, choices=["DEMO", "QA", "PERF", "PROD"],
                   help="Override env; if omitted, read from config.properties "
                        "(automation_dev_env). Fails loudly if neither is set.")
    g.add_argument("--out", default=".ai-generator", help="Output root directory")
    g.add_argument("--touched-class", help="Page object to refactor-scope to")
    g.add_argument("--login", action="store_true", help="Mark test as login-required")
    g.add_argument("--scope", choices=["full", "framework", "scoped", "manual"], default=None)
    g.add_argument("--scope-path", default=None, help="Path to scan when --scope scoped")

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

    d = sub.add_parser("doctor", help="Pre-flight health check — verify all prerequisites")
    d.add_argument("--offline", action="store_true",
                   help="Skip live Jira/QMetry API probes")
    d.add_argument("--json", action="store_true", dest="as_json",
                   help="Machine-readable output for CI")

    pr = sub.add_parser("parse",
                        help="Extract --jira / --qmetry flags from any reference (URL, key, free text)")
    pr.add_argument("text", help="The reference (URL, key, or free-text)")
    pr.add_argument("--json", action="store_true", dest="as_json",
                    help="Machine-readable JSON output")

    gf = sub.add_parser("generate-folder",
                        help="Generate per-case packs for every case in a QMetry folder")
    gf.add_argument("--folder", required=True, type=int,
                    help="QMetry folder id (e.g. 1500150)")
    gf.add_argument("--project-id", type=int, default=10000)
    gf.add_argument("--env", default=None,
                    choices=["DEMO", "QA", "PERF", "PROD", "demo", "qa", "perf", "prod"],
                    help="Override env; if omitted, read automation_dev_env")
    gf.add_argument("--scope", choices=["full", "framework", "scoped", "manual"], default=None)
    gf.add_argument("--scope-path", default=None)
    gf.add_argument("--login", action="store_true")
    gf.add_argument("--out", default=".ai-generator")

    # End-user config sub-commands (no extra args)
    sub.add_parser("configure", help="Interactive credentials/defaults setup wizard")
    sub.add_parser("show",      help="Display current config with secrets masked")
    sub.add_parser("reset",     help="Delete credential files (with confirmation)")
    sub.add_parser("help",      help="Show the end-user sub-command reference")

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

    if args.cmd == "doctor":
        from ai_generator import doctor
        results = doctor.run_all_checks(offline=args.offline)
        print(doctor.render_json(results) if args.as_json else doctor.render_human(results))
        return doctor.exit_code(results)

    if args.cmd == "configure":
        from ai_generator import configure as cfg
        return cfg.run_configure()

    if args.cmd == "show":
        from ai_generator import configure as cfg
        return cfg.run_show()

    if args.cmd == "reset":
        from ai_generator import configure as cfg
        return cfg.run_reset()

    if args.cmd == "help":
        from ai_generator import configure as cfg
        return cfg.run_help()

    if args.cmd == "parse":
        from ai_generator import parse_ref
        import json as _json
        ref = parse_ref.parse(args.text)
        if ref.is_empty():
            print("error: no parseable Jira/QMetry reference in input", file=sys.stderr)
            return 2
        print(_json.dumps(ref.to_dict()) if args.as_json else ref.to_flags())
        return 0

    if args.cmd == "generate-folder":
        return _generate_folder(args)

    return 1


def _generate_folder(args) -> int:
    env = (args.env or config.read_automation_dev_env())
    if not env:
        print("error: no env configured. Pass --env qa|demo|perf|prod, or set "
              "'automation_dev_env=<env>' in ui-automation/src/test/resources/Config/config.properties",
              file=sys.stderr)
        return 2
    env = env.upper()
    env_url = config.resolve_env_url(env)
    repo_root = Path(__file__).resolve().parents[2]
    if args.scope == "scoped" and not args.scope_path:
        print("error: scoped mode requires --scope-path", file=sys.stderr)
        return 2

    from ai_generator import batch_generator
    creds = config.load_qmetry_credentials()
    summary = batch_generator.batch_generate(
        folder_id=args.folder, project_id=args.project_id, creds=creds,
        env=env, env_url=env_url,
        scope=args.scope, scope_path=args.scope_path,
        requires_login=args.login,
        out_root=Path(args.out), repo_root=repo_root,
    )
    c = summary.counts
    print(f"Folder {args.folder} (project {args.project_id}):")
    print(f"  Generated:                {c['generated']}  ->  {summary.out_dir}")
    print(f"  Skipped (no steps):        {c['no_steps']}  (see SKIPPED.md)")
    print(f"  Skipped (already auto):    {c['already_automated']}")
    print(f"  Errors:                    {c['errors']}")
    print(f"Common pack: {summary.out_dir / '_common.md'} (written once)")
    return 0 if c["generated"] > 0 else 2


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
    # Resolve env: --env wins, else config.properties automation_dev_env, else fail loudly.
    env = args.env or config.read_automation_dev_env()
    if not env:
        print("error: no env configured. Pass --env qa|demo|perf|prod, or set "
              "'automation_dev_env=<env>' in ui-automation/src/test/resources/Config/config.properties",
              file=sys.stderr)
        return 2
    env_url = config.resolve_env_url(env)
    repo_root = Path(__file__).resolve().parents[2]

    # Validate scope args up front (before any credential/network work).
    if args.scope == "scoped" and not args.scope_path:
        print("error: scoped mode requires --scope-path", file=sys.stderr)
        return 2

    jira_story = None
    qmetry_case_ids: list[str] = []
    if args.jira:
        jc = config.load_jira_credentials()
        jira_story = jira_client.fetch_issue(args.jira, jc)
        try:
            qm_creds = config.load_qmetry_credentials()
            qmetry_case_ids = qmetry_client.linked_cases(
                args.jira, qm_creds, requirement_id=jira_story.numeric_id,
            )
            if qmetry_case_ids:
                print(f"Found {len(qmetry_case_ids)} QMetry case(s) linked to {args.jira}",
                      file=sys.stderr)
        except config.MissingCredentialsError:
            qmetry_case_ids = []

    if args.qmetry:
        qmetry_case_ids.append(args.qmetry)

    qm_creds = config.load_qmetry_credentials()
    qmetry_cases = [qmetry_client.fetch_case(cid, qm_creds) for cid in qmetry_case_ids]

    page = _derive_page_name(args.touched_class, getattr(args, "component", None), qmetry_cases)
    try:
        scan_paths = scope_mod.resolve_scan_paths(
            args.scope, page=page, scope_path=args.scope_path, repo_root=repo_root)
    except ValueError as e:
        print(f"error: {e}", file=sys.stderr)
        return 2
    effective_scope = args.scope or ("scoped-to-page:" + page if page else "framework")
    print(f"Scope: {effective_scope} -> {len(scan_paths)} path(s)")
    idx = framework_index.build_index(scan_paths)

    vocab_metas = framework_index.build_testgraph_index([TESTCASES_DIR])
    vocabulary = vocab_mod.derive_vocabulary(vocab_metas)
    prefilled_requirements = _requirement_links(args.jira)

    plan = refactor_planner.plan(
        qmetry_cases[0] if qmetry_cases else qmetry_client.QmetryCase(case_id="?", summary="", steps=[]),
        idx,
        touched_class=args.touched_class,
    )

    key = args.jira or args.qmetry
    out_dir = context_pack.write_pack(
        out_root=Path(args.out),
        key=key, env=env, env_url=env_url,
        jira_story=jira_story,
        qmetry_cases=qmetry_cases,
        index=idx,
        refactor_plan=plan,
        requires_login=args.login,
        scope=(args.scope or "default"),
        prefilled_page=page,
        prefilled_requirements=prefilled_requirements,
        vocab=vocabulary,
    )
    print(f"Wrote {out_dir}")
    return 0
