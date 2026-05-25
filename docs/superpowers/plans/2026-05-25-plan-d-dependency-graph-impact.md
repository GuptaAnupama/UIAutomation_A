# Plan D — Test Dependency Graph & Impact Execution — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build an impact-selection engine that constructs a test dependency graph from `@TestGraph` annotations and emits a runnable TestNG suite of the tests impacted by a changed component/page, Jira issue, or explicit changed-component list.

**Architecture:** A new `@TestGraph` Java annotation carries graph metadata. The Python `ai_generator` package gains: `framework_index` parsing of `@TestGraph`, a pure `dependency_graph` builder (hand-rolled directed graph with reverse adjacency, edge direction = "X depends on Y"), a pure `impact` traversal (reverse-BFS from a seed), an explicit-class mode for `suite_builder`, and an `impact` CLI subcommand. Dependencies are modelled on action/state edges only — never verification.

**Tech Stack:** Java 17 (annotation), Python 3.11 + pytest (engine), Jinja2 (suite XML).

**Spec:** `docs/superpowers/specs/2026-05-25-test-dependency-graph-impact-design.md`

**Branch:** `poc-ai-automation-generator` (already checked out; single POC branch).

**Python env:** `cd py && source .venv/bin/activate` before any `pytest`.

---

## File Structure

**New:**
- `ui-automation/src/main/java/com/ciq/ui/automation/frameworkannotation/TestGraph.java` — annotation type.
- `py/ai_generator/dependency_graph.py` — graph builder + node-id helpers (pure).
- `py/ai_generator/impact.py` — seed resolution + reverse-BFS (pure).
- `py/ai_generator/templates/testng_suite_classes.xml.j2` — explicit-class suite template.
- `py/tests/fixtures/sample_testgraph.java` — fixture for `framework_index` parsing.
- `py/tests/test_testgraph_index.py`, `py/tests/test_dependency_graph.py`, `py/tests/test_impact.py` — unit tests.

**Modified:**
- `py/ai_generator/framework_index.py` — add `@TestGraph` parsing → `TestGraphMeta`.
- `py/ai_generator/suite_builder.py` — add explicit-class mode.
- `py/ai_generator/cli.py` — add `impact` subcommand.
- `py/tests/test_suite_builder.py`, `py/tests/test_cli.py` — extend.
- `py/ai_generator/README.md` — document `impact`.

---

### Task 1: `@TestGraph` Java annotation

**Files:**
- Create: `ui-automation/src/main/java/com/ciq/ui/automation/frameworkannotation/TestGraph.java`

- [ ] **Step 1: Create the annotation**

```java
package com.ciq.ui.automation.frameworkannotation;

import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

/**
 * Dependency-graph metadata for a test (class or method). Mirrored from QMetry
 * custom fields. Edges are built from ACTION/state fields only — verification
 * (expectedResult) never participates in dependencies.
 */
@Retention(RUNTIME)
@Target({ TYPE, METHOD })
@Documented
public @interface TestGraph {
    String pageUnderTest()      default "";
    String[] pagesTouched()     default {};
    String[] dependsOn()        default {};   // other test refs whose ACTION steps must run first
    String[] produces()         default {};   // state/data artifacts created by action steps
    String[] consumes()         default {};   // state/data artifacts required
    String[] requirementLinks() default {};   // Jira keys (CIQ-XXXX)
    String precondition()       default "";
    String postcondition()      default "";
}
```

- [ ] **Step 2: Compile**

Run: `mvn -pl ui-automation -DskipTests compile`
Expected: `BUILD SUCCESS`.

- [ ] **Step 3: Commit**

```bash
git add ui-automation/src/main/java/com/ciq/ui/automation/frameworkannotation/TestGraph.java
git commit -m "feat(framework): add @TestGraph annotation for dependency-graph metadata"
```

---

### Task 2: Parse `@TestGraph` in `framework_index`

**Files:**
- Create: `py/tests/fixtures/sample_testgraph.java`
- Create: `py/tests/test_testgraph_index.py`
- Modify: `py/ai_generator/framework_index.py`

- [ ] **Step 1: Create the fixture**

`py/tests/fixtures/sample_testgraph.java`:
```java
package com.ciq.ui.automation.testcases;

@TestGraph(
    pageUnderTest = "SubmittalsPage",
    pagesTouched = {"SubmittalsPage", "DashboardPage"},
    dependsOn = {"ProjectPageTest"},
    produces = {"submittalId"},
    consumes = {"projectId"},
    requirementLinks = {"CIQ-11316"},
    precondition = "User logged in and a project exists",
    postcondition = "A submittal exists in Draft"
)
public final class SubmittalsPageTest extends AuthenticatedBaseTest {
    public void createSubmittal() {}
}
```

- [ ] **Step 2: Write the failing test**

`py/tests/test_testgraph_index.py`:
```python
from ai_generator import framework_index


def test_parse_testgraph_extracts_all_fields(tmp_path, fixture_text):
    f = tmp_path / "SubmittalsPageTest.java"
    f.write_text(fixture_text("sample_testgraph.java"))

    metas = framework_index.parse_testgraph_file(f)

    assert len(metas) == 1
    m = metas[0]
    assert m.class_name == "SubmittalsPageTest"
    assert m.page_under_test == "SubmittalsPage"
    assert m.pages_touched == ["SubmittalsPage", "DashboardPage"]
    assert m.depends_on == ["ProjectPageTest"]
    assert m.produces == ["submittalId"]
    assert m.consumes == ["projectId"]
    assert m.requirement_links == ["CIQ-11316"]
    assert "logged in" in m.precondition
    assert "Draft" in m.postcondition


def test_build_testgraph_index_walks_directory(tmp_path, fixture_text):
    (tmp_path / "SubmittalsPageTest.java").write_text(fixture_text("sample_testgraph.java"))
    metas = framework_index.build_testgraph_index(tmp_path)
    assert any(m.class_name == "SubmittalsPageTest" for m in metas)


def test_parse_testgraph_file_without_annotation_returns_empty(tmp_path):
    f = tmp_path / "Plain.java"
    f.write_text("package x;\npublic class Plain { void a() {} }\n")
    assert framework_index.parse_testgraph_file(f) == []
```

- [ ] **Step 3: Run — expect failure**

Run: `pytest tests/test_testgraph_index.py -v`
Expected: AttributeError / no `parse_testgraph_file`.

- [ ] **Step 4: Add the parser to `framework_index.py`**

Append to `py/ai_generator/framework_index.py`:
```python
import re as _re

TESTGRAPH_PATTERN = _re.compile(r"@TestGraph\s*\((?P<args>.*?)\)\s*(?:public|final|abstract|class|@)",
                                _re.DOTALL)


@dataclass
class TestGraphMeta:
    file: str
    class_name: str
    page_under_test: str = ""
    pages_touched: List[str] = field(default_factory=list)
    depends_on: List[str] = field(default_factory=list)
    produces: List[str] = field(default_factory=list)
    consumes: List[str] = field(default_factory=list)
    requirement_links: List[str] = field(default_factory=list)
    precondition: str = ""
    postcondition: str = ""

    def to_dict(self) -> dict:
        return {
            "file": self.file, "class": self.class_name,
            "pageUnderTest": self.page_under_test, "pagesTouched": self.pages_touched,
            "dependsOn": self.depends_on, "produces": self.produces,
            "consumes": self.consumes, "requirementLinks": self.requirement_links,
            "precondition": self.precondition, "postcondition": self.postcondition,
        }


def _str_arg(args: str, name: str) -> str:
    m = _re.search(name + r'\s*=\s*"([^"]*)"', args)
    return m.group(1) if m else ""


def _arr_arg(args: str, name: str) -> List[str]:
    m = _re.search(name + r'\s*=\s*\{([^}]*)\}', args)
    if not m:
        return []
    return [s.group(1) for s in _re.finditer(r'"([^"]*)"', m.group(1))]


def parse_testgraph_file(path: Path) -> List["TestGraphMeta"]:
    text = path.read_text(encoding="utf-8")
    class_match = CLASS_NAME_PATTERN.search(text)
    class_name = class_match.group(1) if class_match else path.stem
    metas: list[TestGraphMeta] = []
    for m in TESTGRAPH_PATTERN.finditer(text):
        args = m.group("args")
        metas.append(TestGraphMeta(
            file=str(path), class_name=class_name,
            page_under_test=_str_arg(args, "pageUnderTest"),
            pages_touched=_arr_arg(args, "pagesTouched"),
            depends_on=_arr_arg(args, "dependsOn"),
            produces=_arr_arg(args, "produces"),
            consumes=_arr_arg(args, "consumes"),
            requirement_links=_arr_arg(args, "requirementLinks"),
            precondition=_str_arg(args, "precondition"),
            postcondition=_str_arg(args, "postcondition"),
        ))
    return metas


def build_testgraph_index(root: Path) -> List["TestGraphMeta"]:
    metas: list[TestGraphMeta] = []
    for java_file in sorted(root.rglob("*.java")):
        try:
            metas.extend(parse_testgraph_file(java_file))
        except Exception:
            continue
    return metas
```

(Note: `CLASS_NAME_PATTERN`, `Path`, `dataclass`, `field`, `List` are already imported/defined at the top of `framework_index.py` from Plan B.)

- [ ] **Step 5: Run — expect pass**

Run: `pytest tests/test_testgraph_index.py -v`
Expected: 3 passed.

- [ ] **Step 6: Commit**

```bash
git add py/ai_generator/framework_index.py py/tests/test_testgraph_index.py py/tests/fixtures/sample_testgraph.java
git commit -m "feat(ai-generator): parse @TestGraph annotations into TestGraphMeta"
```

---

### Task 3: `dependency_graph.py`

**Files:**
- Create: `py/ai_generator/dependency_graph.py`
- Create: `py/tests/test_dependency_graph.py`

- [ ] **Step 1: Write the failing tests**

`py/tests/test_dependency_graph.py`:
```python
from ai_generator.framework_index import TestGraphMeta
from ai_generator import dependency_graph as dg


def _metas():
    return [
        TestGraphMeta(file="P.java", class_name="ProjectPageTest",
                      page_under_test="ProjectPage", pages_touched=["ProjectPage"],
                      produces=["projectId"]),
        TestGraphMeta(file="S.java", class_name="SubmittalsPageTest",
                      page_under_test="SubmittalsPage", pages_touched=["SubmittalsPage"],
                      depends_on=["ProjectPageTest"], consumes=["projectId"],
                      requirement_links=["CIQ-11316"]),
    ]


def test_node_id_helpers():
    assert dg.tc_id("X") == "TestCase:X"
    assert dg.page_id("LoginPage") == "Page:LoginPage"
    assert dg.req_id("CIQ-1") == "Requirement:CIQ-1"
    assert dg.node_kind("Page:LoginPage") == "Page"


def test_build_graph_creates_touches_edges():
    g = dg.build_graph(_metas())
    # ProjectPageTest depends on (touches) ProjectPage
    assert dg.page_id("ProjectPage") in g.edges[dg.tc_id("ProjectPageTest")]
    # reverse: ProjectPage's predecessors include ProjectPageTest
    assert dg.tc_id("ProjectPageTest") in g.predecessors(dg.page_id("ProjectPage"))


def test_build_graph_creates_dependson_and_data_edges():
    g = dg.build_graph(_metas())
    # SubmittalsPageTest dependsOn ProjectPageTest  (X->Y means X depends on Y)
    assert dg.tc_id("ProjectPageTest") in g.edges[dg.tc_id("SubmittalsPageTest")]
    # consumes: SubmittalsPageTest -> DataArtifact:projectId
    assert dg.data_id("projectId") in g.edges[dg.tc_id("SubmittalsPageTest")]
    # produces: DataArtifact:projectId -> ProjectPageTest (data depends on producer)
    assert dg.tc_id("ProjectPageTest") in g.edges[dg.data_id("projectId")]
    # covers: SubmittalsPageTest -> Requirement:CIQ-11316
    assert dg.req_id("CIQ-11316") in g.edges[dg.tc_id("SubmittalsPageTest")]


def test_build_graph_is_cycle_safe():
    metas = [
        TestGraphMeta(file="A.java", class_name="A", depends_on=["B"]),
        TestGraphMeta(file="B.java", class_name="B", depends_on=["A"]),
    ]
    g = dg.build_graph(metas)  # must not raise
    assert dg.tc_id("B") in g.edges[dg.tc_id("A")]
    assert dg.tc_id("A") in g.edges[dg.tc_id("B")]
```

- [ ] **Step 2: Run — expect failure**

Run: `pytest tests/test_dependency_graph.py -v`
Expected: ModuleNotFoundError.

- [ ] **Step 3: Implement `dependency_graph.py`**

```python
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
```

- [ ] **Step 4: Run — expect pass**

Run: `pytest tests/test_dependency_graph.py -v`
Expected: 4 passed.

- [ ] **Step 5: Commit**

```bash
git add py/ai_generator/dependency_graph.py py/tests/test_dependency_graph.py
git commit -m "feat(ai-generator): dependency graph builder (action/state edges, reverse adjacency)"
```

---

### Task 4: `impact.py` — seed resolution + reverse-BFS

**Files:**
- Create: `py/ai_generator/impact.py`
- Create: `py/tests/test_impact.py`

- [ ] **Step 1: Write the failing tests**

`py/tests/test_impact.py`:
```python
from ai_generator.framework_index import TestGraphMeta
from ai_generator import dependency_graph as dg
from ai_generator import impact


def _graph():
    metas = [
        TestGraphMeta(file="L.java", class_name="LoginPageTest",
                      page_under_test="LoginPage", pages_touched=["LoginPage"]),
        TestGraphMeta(file="P.java", class_name="ProjectPageTest",
                      page_under_test="ProjectPage", pages_touched=["ProjectPage"],
                      produces=["projectId"]),
        TestGraphMeta(file="S.java", class_name="SubmittalsPageTest",
                      page_under_test="SubmittalsPage", pages_touched=["SubmittalsPage"],
                      depends_on=["ProjectPageTest"], consumes=["projectId"],
                      requirement_links=["CIQ-11316"]),
    ]
    return dg.build_graph(metas)


def test_component_seed_returns_touching_tests():
    g = _graph()
    seeds = impact.resolve_seeds(g, component="LoginPage")
    assert seeds == [dg.page_id("LoginPage")]
    assert impact.impacted_tests(g, seeds) == ["LoginPageTest"]


def test_change_to_project_ripples_to_dependent_and_consumer():
    g = _graph()
    seeds = impact.resolve_seeds(g, component="ProjectPage")
    tests = impact.impacted_tests(g, seeds)
    # ProjectPageTest touches it; SubmittalsPageTest dependsOn + consumes projectId
    assert tests == ["ProjectPageTest", "SubmittalsPageTest"]


def test_jira_seed_returns_covering_tests():
    g = _graph()
    seeds = impact.resolve_seeds(g, jira="CIQ-11316")
    assert impact.impacted_tests(g, seeds) == ["SubmittalsPageTest"]


def test_changed_components_list_unions_results():
    g = _graph()
    seeds = impact.resolve_seeds(g, changed=["LoginPage", "SubmittalsPage"])
    assert impact.impacted_tests(g, seeds) == ["LoginPageTest", "SubmittalsPageTest"]


def test_unknown_component_resolves_to_no_seeds():
    g = _graph()
    assert impact.resolve_seeds(g, component="NoSuchPage") == []


def test_fuzzy_fallback_matches_page_without_page_suffix():
    g = _graph()
    # "Login" should still resolve to Page:LoginPage via normalization
    seeds = impact.resolve_seeds(g, component="Login")
    assert impact.impacted_tests(g, seeds) == ["LoginPageTest"]
```

- [ ] **Step 2: Run — expect failure**

Run: `pytest tests/test_impact.py -v`
Expected: ModuleNotFoundError.

- [ ] **Step 3: Implement `impact.py`**

```python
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
```

- [ ] **Step 4: Run — expect pass**

Run: `pytest tests/test_impact.py -v`
Expected: 6 passed.

- [ ] **Step 5: Commit**

```bash
git add py/ai_generator/impact.py py/tests/test_impact.py
git commit -m "feat(ai-generator): impact selection via reverse-BFS seed traversal"
```

---

### Task 5: `suite_builder` explicit-class mode

**Files:**
- Create: `py/ai_generator/templates/testng_suite_classes.xml.j2`
- Modify: `py/ai_generator/suite_builder.py`
- Modify: `py/tests/test_suite_builder.py`

- [ ] **Step 1: Create the template**

`py/ai_generator/templates/testng_suite_classes.xml.j2`:
```jinja
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE suite SYSTEM "https://testng.org/testng-1.0.dtd">
<suite name="{{ suite_name }}" parallel="classes" thread-count="3">
    <listeners>
        <listener class-name="com.ciq.ui.automation.listeners.ListenersClass"/>
        <listener class-name="com.ciq.ui.automation.listeners.MethodInterceptor"/>
        <listener class-name="com.ciq.ui.automation.listeners.AnnotationTransformer"/>
    </listeners>
    <test name="{{ suite_name }}">
        <classes>
            {% for c in classes -%}
            <class name="com.ciq.ui.automation.testcases.{{ c }}"/>
            {% endfor -%}
        </classes>
    </test>
</suite>
```

- [ ] **Step 2: Write the failing test**

Append to `py/tests/test_suite_builder.py`:
```python
def test_build_suite_from_classes_lists_each_class():
    xml = suite_builder.build_suite_from_classes(["LoginPageTest", "ProjectPageTest"],
                                                 suite_name="Impact")
    assert 'name="Impact"' in xml
    assert "com.ciq.ui.automation.testcases.LoginPageTest" in xml
    assert "com.ciq.ui.automation.testcases.ProjectPageTest" in xml


def test_write_suite_from_classes(tmp_path):
    path = suite_builder.write_suite_from_classes(tmp_path / "testng-impact.xml",
                                                  ["LoginPageTest"], suite_name="Impact")
    text = path.read_text(encoding="utf-8")
    assert path.exists()
    assert text.startswith("<?xml")
    assert "LoginPageTest" in text
```

- [ ] **Step 3: Run — expect failure**

Run: `pytest tests/test_suite_builder.py -v`
Expected: AttributeError (`build_suite_from_classes` missing).

- [ ] **Step 4: Add the functions to `suite_builder.py`**

Append to `py/ai_generator/suite_builder.py`:
```python
def build_suite_from_classes(classes, suite_name: str = "Impact") -> str:
    j = Environment(
        loader=FileSystemLoader(TEMPLATES_DIR),
        autoescape=select_autoescape(["xml"]),
        keep_trailing_newline=True,
    )
    return j.get_template("testng_suite_classes.xml.j2").render(
        suite_name=suite_name, classes=list(classes),
    )


def write_suite_from_classes(out_path: Path, classes, suite_name: str = "Impact") -> Path:
    out_path.write_text(build_suite_from_classes(classes, suite_name), encoding="utf-8")
    return out_path
```

(`Environment`, `FileSystemLoader`, `select_autoescape`, `TEMPLATES_DIR`, `Path` are already imported in `suite_builder.py` from Plan B.)

- [ ] **Step 5: Run — expect pass**

Run: `pytest tests/test_suite_builder.py -v`
Expected: all suite_builder tests pass (existing + 2 new).

- [ ] **Step 6: Commit**

```bash
git add py/ai_generator/templates/testng_suite_classes.xml.j2 py/ai_generator/suite_builder.py py/tests/test_suite_builder.py
git commit -m "feat(ai-generator): suite_builder explicit-class mode for impact suites"
```

---

### Task 6: `impact` CLI subcommand

**Files:**
- Modify: `py/ai_generator/cli.py`
- Modify: `py/tests/test_cli.py`

- [ ] **Step 1: Write the failing tests**

Append to `py/tests/test_cli.py`:
```python
import os
from pathlib import Path


def _write_fixture_tree(tmp_path):
    d = tmp_path / "po"
    d.mkdir()
    (d / "LoginPageTest.java").write_text(
        '@TestGraph(pageUnderTest = "LoginPage", pagesTouched = {"LoginPage"})\n'
        'public final class LoginPageTest extends BaseTest { void a() {} }\n'
    )
    return d


def test_impact_writes_suite(tmp_path, monkeypatch):
    src = _write_fixture_tree(tmp_path)
    out = tmp_path / "testng-impact.xml"
    monkeypatch.setattr(cli, "TESTCASES_DIR", src, raising=False)
    rc = cli.main(["impact", "--component", "LoginPage",
                   "--scan-dir", str(src), "--out", str(out)])
    assert rc == 0
    assert out.exists()
    assert "LoginPageTest" in out.read_text(encoding="utf-8")


def test_impact_unknown_component_exits_nonzero(tmp_path):
    src = _write_fixture_tree(tmp_path)
    rc = cli.main(["impact", "--component", "NoSuchPage",
                   "--scan-dir", str(src), "--print"])
    assert rc != 0


def test_impact_print_lists_tests(tmp_path, capsys):
    src = _write_fixture_tree(tmp_path)
    rc = cli.main(["impact", "--component", "LoginPage",
                   "--scan-dir", str(src), "--print"])
    assert rc == 0
    assert "LoginPageTest" in capsys.readouterr().out
```

- [ ] **Step 2: Run — expect failure**

Run: `pytest tests/test_cli.py -v`
Expected: failures (`impact` subcommand unknown / `--scan-dir` unknown).

- [ ] **Step 3: Add the `impact` subcommand to `cli.py`**

In `_parser()`, after the `suite` subparser block, add:
```python
    imp = sub.add_parser("impact", help="Select tests impacted by a change and emit a suite")
    imp.add_argument("--component", help="Changed component/page name")
    imp.add_argument("--jira", help="Changed Jira issue key (CIQ-XXXX)")
    imp.add_argument("--changed-components", help="Comma-separated component list")
    imp.add_argument("--scan-dir", default=None,
                     help="Dir to scan for @TestGraph (default: ui-automation testcases)")
    imp.add_argument("--out", help="Output suite XML path")
    imp.add_argument("--print", action="store_true", dest="print_only",
                     help="List impacted tests instead of writing a suite")
```

Add a module-level default near the top of `cli.py` (after imports):
```python
from ai_generator import dependency_graph, impact as impact_mod, suite_builder, framework_index

_REPO_ROOT = Path(__file__).resolve().parents[2]
TESTCASES_DIR = _REPO_ROOT / "ui-automation/src/test/java/com/ciq/ui/automation/testcases"
```

In `main()`, before the final `return 1`, add a branch:
```python
    if args.cmd == "impact":
        return _impact(args)
```

Add the handler function:
```python
def _impact(args) -> int:
    scan_dir = Path(args.scan_dir) if args.scan_dir else TESTCASES_DIR
    metas = framework_index.build_testgraph_index(scan_dir)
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
```

- [ ] **Step 4: Run — expect pass**

Run: `pytest tests/test_cli.py -v`
Expected: all cli tests pass (existing + 3 new).

- [ ] **Step 5: Full suite**

Run: `pytest -q`
Expected: all green.

- [ ] **Step 6: Commit**

```bash
git add py/ai_generator/cli.py py/tests/test_cli.py
git commit -m "feat(ai-generator): add 'impact' CLI subcommand (component/jira/changed-list -> suite)"
```

---

### Task 7: README + worked example

**Files:**
- Modify: `py/ai_generator/README.md`

- [ ] **Step 1: Append an Impact section**

Append to `py/ai_generator/README.md`:
```markdown
## Impact selection (Plan D)

Given a change, emit a TestNG suite of the tests it impacts. The engine reads
`@TestGraph` annotations from the test classes — no product-repo access; you
tell it what changed.

```bash
# A changed page/component:
python -m ai_generator impact --component LoginPage --out ui-automation/testng-impact.xml

# A Jira issue (tests that cover it + their dependents):
python -m ai_generator impact --jira CIQ-11316 --out ui-automation/testng-impact.xml

# An explicit changed-component list (e.g. from the product repo's CI):
python -m ai_generator impact --changed-components LoginPage,DashboardPage --out ui-automation/testng-impact.xml

# Just list what's impacted (no XML):
python -m ai_generator impact --component ProjectPage --print
```

Run the emitted suite:
```bash
mvn -pl ui-automation test -DsuiteXmlFile=testng-impact.xml -Denv=QA
```

Dependencies ripple along **action/state** edges (`dependsOn`, `produces`/`consumes`)
— a change to a test's verification only does not pull its dependents. Exit code
is non-zero if the change resolves to no known node (CI can flag "unknown component").
```

- [ ] **Step 2: Commit**

```bash
git add py/ai_generator/README.md
git commit -m "docs(ai-generator): document impact selection (Plan D)"
```

---

## Self-Review

- **Spec coverage:**
  - `@TestGraph` annotation → Task 1. ✓
  - `framework_index` parsing → Task 2. ✓
  - graph model (nodes/edges, action/state only, reverse adjacency, cycle-safe) → Task 3. ✓
  - impact algorithm (3 entry points, reverse-BFS, fuzzy fallback) → Task 4. ✓
  - `suite_builder` explicit-class mode → Task 5. ✓
  - `impact` CLI (component/jira/changed-list, `--print`, non-zero on no seed) → Task 6. ✓
  - README/worked example → Task 7. ✓
  - Action-vs-verification: enforced by construction — edges built only from action/state fields (Task 3); no verification field feeds an edge. Documented in Task 3 docstring + Task 7 README.
- **Type consistency:** `TestGraphMeta` fields (Task 2) are consumed exactly by `build_graph` (Task 3); node-id helpers `tc_id/page_id/data_id/req_id/node_kind` used consistently in Tasks 3, 4; `resolve_seeds`/`impacted_tests` signatures match between Task 4 def and Task 6 caller; `build_suite_from_classes`/`write_suite_from_classes` match between Task 5 def and Task 6 caller.
- **No placeholders:** every step has real code or exact commands.
- **Edge-direction invariant** ("X→Y means X depends on Y"; impact = reverse-BFS) is stated in Task 3 and relied on identically in Task 4.
